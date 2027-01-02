// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates every chunk inside the outline of one world after another, 32 x 32 chunks at a time from the middle outward.
 * How far it got is kept in the save, so a stopped run goes on where it was.
 */
public final class Pregen {
	private static final TicketType<ChunkPos> TICKET = TicketType.create("creativepreview_pregen", Comparator.comparingLong(ChunkPos::toLong));
	private static final int AT_ONCE = 96, BLOCK = 32;
	private static final Queue<String> WAITING = new ArrayDeque<>();
	private static volatile Run now;

	private Pregen() {
	}

	static synchronized String start(MinecraftServer server, String name) {
		if (now != null && now.world.name.equals(name) || WAITING.contains(name)) return name + " is already on the list";
		WAITING.add(name);
		next(server);
		return now != null && now.world.name.equals(name) ? "Generating " + name + ", " + now.world.chunks + " chunks" : name + " comes after " + now.world.name;
	}

	static synchronized String stop() {
		WAITING.clear();
		Run r = now;
		if (r == null) return "Nothing is being generated";
		r.stop = true;
		return "Stopping " + r.world.name + ": " + r.text();
	}

	static String status() {
		Run r = now;
		return r == null ? "Nothing is being generated" : r.world.name + ": " + r.text();
	}

	private static Path file(MinecraftServer server, PreviewWorld world) {
		return server.getWorldPath(LevelResource.ROOT).resolve("creativepreview_" + world.name + ".txt");
	}

	static boolean finished(MinecraftServer server, PreviewWorld world) {
		try {
			return Files.exists(file(server, world)) && Integer.parseInt(Files.readString(file(server, world)).trim()) >= world.chunks;
		} catch (IOException | NumberFormatException e) {
			return false;
		}
	}

	private static synchronized void next(MinecraftServer server) {
		if (now != null) return;
		String n = WAITING.poll();
		if (n == null) return;
		now = new Run(server, PreviewWorlds.get(n));
		now.start();
	}

	private static final class Run extends Thread {
		final MinecraftServer server;
		final PreviewWorld world;
		final ServerLevel level;
		final Path file;
		final AtomicInteger done = new AtomicInteger(), failed = new AtomicInteger();
		volatile boolean stop;
		volatile long began;
		volatile int first;

		Run(MinecraftServer server, PreviewWorld world) {
			super("Creative Preview pregeneration");
			setDaemon(true);
			this.server = server;
			this.world = world;
			this.level = server.getLevel(PreviewWorlds.key(world.name));
			this.file = file(server, world);
		}

		String text() {
			int d = done.get();
			double s = Math.max(1, (System.currentTimeMillis() - began) / 1000.), rate = (d - first) / s;
			int left = rate > 0 ? (int) ((world.chunks - d) / rate) : 0;
			return String.format(java.util.Locale.ROOT, "%d of %d chunks (%.1f %%), %.1f a second, %d:%02d left", d, world.chunks, 100. * d / world.chunks, rate, left / 60, left % 60);
		}

		List<ChunkPos> order() {
			List<int[]> blocks = new ArrayList<>();
			for (int z = world.minZ >> 5; z <= world.minZ + world.sizeZ >> 5; z++) for (int x = world.minX >> 5; x <= world.minX + world.sizeX >> 5; x++) blocks.add(new int[]{x, z});
			double mx = world.lookX / 512. - .5, mz = world.lookZ / 512. - .5;
			blocks.sort(Comparator.comparingDouble(b -> Math.hypot(b[0] - mx, b[1] - mz)));
			List<ChunkPos> out = new ArrayList<>(world.chunks);
			for (int[] b : blocks)
				for (int i = 0; i < BLOCK * BLOCK; i++) {
					int z = i / BLOCK, x = (z & 1) == 0 ? i % BLOCK : BLOCK - 1 - i % BLOCK;
					if (world.inside(b[0] * BLOCK + x, b[1] * BLOCK + z)) out.add(new ChunkPos(b[0] * BLOCK + x, b[1] * BLOCK + z));
				}
			return out;
		}

		@Override
		public void run() {
			ServerChunkCache source = level.getChunkSource();
			try {
				if (Files.exists(file)) first = Integer.parseInt(Files.readString(file).trim());
			} catch (IOException | NumberFormatException e) {
				CreativePreview.LOG.warn("cannot read {}, starting over", file.getFileName());
			}
			done.set(first);
			began = System.currentTimeMillis();
			List<ChunkPos> order = order();
			Semaphore free = new Semaphore(AT_ONCE);
			long told = began;
			int n = first;
			try {
				for (; n < order.size() && !stop && server.isRunning(); n++) {
					free.acquire();
					while (source.chunkMap.size() > 6000 && !stop && server.isRunning()) Thread.sleep(200);      // let it save and unload
					ChunkPos p = order.get(n);
					server.execute(() -> source.addRegionTicket(TICKET, p, 0, p));
					source.getChunkFuture(p.x, p.z, ChunkStatus.FULL, true).whenComplete((r, e) -> {
						if (e != null || r.right().isPresent()) failed.incrementAndGet();
						done.incrementAndGet();
						server.execute(() -> source.removeRegionTicket(TICKET, p, 0, p));
						free.release();
					});
					if (System.currentTimeMillis() - told > 15000) {
						told = System.currentTimeMillis();
						tell(world.name + ": " + text());
						Files.writeString(file, Integer.toString(Math.max(first, n - AT_ONCE)));
					}
				}
				if (server.isRunning()) free.tryAcquire(AT_ONCE, 60, java.util.concurrent.TimeUnit.SECONDS);
				Files.writeString(file, Integer.toString(stop || !server.isRunning() ? Math.max(first, n - AT_ONCE) : order.size()));
			} catch (InterruptedException | IOException e) {
				CreativePreview.LOG.error("pregeneration of {} stopped", world.name, e);
			}
			long s = (System.currentTimeMillis() - began) / 1000;
			tell(String.format(java.util.Locale.ROOT, "%s %s: %d chunks in %d:%02d, %.1f a second, %d failed", world.name, n >= order.size() ? "finished" : "stopped", done.get() - first, s / 60, s % 60, (done.get() - first) / Math.max(1., s), failed.get()));
			synchronized (Pregen.class) {
				now = null;
			}
			if (server.isRunning()) server.execute(() -> next(server));
		}

		void tell(String text) {
			CreativePreview.LOG.info("pregen {}", text);
			server.execute(() -> server.getPlayerList().getPlayers().forEach(p -> p.displayClientMessage(Component.literal(text), false)));
		}
	}
}
