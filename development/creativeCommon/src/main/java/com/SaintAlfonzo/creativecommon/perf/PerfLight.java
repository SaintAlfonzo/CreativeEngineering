// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.LightCause;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.LightStats;
import net.minecraft.core.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * Lighting hooks of row T3 (perf.md 3.10). A server level's light engine ({@link ThreadedLevelLightEngine}) queues tasks
 * from any thread and runs them in batches on its own mailbox (a worker thread): {@code runUpdate} runs the queued
 * "pre" tasks, the block and sky engines' update pass ({@code LayerLightEngine.runUpdates}), then the "post" tasks.
 * Normal level: per dimension, batches, tasks queued, time in batches with the block and sky passes apart, the longest
 * batch and the longest queue at a batch start. Deep level: which blocks placed by {@code Level.setBlock} queued a light
 * check. Totals are thread-safe and written by {@link PerfGen#flush}.
 */
public final class PerfLight {
	private PerfLight() {}

	static final class Acc {
		final String dim;
		final LongAdder batches = new LongAdder(), tasks = new LongAdder(), time = new LongAdder(), block = new LongAdder(),
				sky = new LongAdder();
		final AtomicLong longest = new AtomicLong(), queueMax = new AtomicLong();

		Acc(String dim) {
			this.dim = dim;
		}
	}

	private static final ConcurrentHashMap<Object, Acc> BY_ENGINE = new ConcurrentHashMap<>();
	private static final Field LIGHT_TASKS = field(ThreadedLevelLightEngine.class, "f_9298_", "lightTasks");
	private static final Field LEVEL = field(LevelLightEngine.class, "f_164445_", "levelHeightAccessor");

	static final PerfGenStat.Table CAUSES = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			return new String[] {PerfGen.dim(scope), String.valueOf(Registry.BLOCK.getKey((Block) key))};
		}
	};

	/** The SRG name in the game, the Mojang name in the headless test. */
	static Field field(Class<?> c, String srg, String mojang) {
		for (String n : new String[] {srg, mojang}) {
			try {
				Field f = c.getDeclaredField(n);
				f.setAccessible(true);
				return f;
			} catch (Throwable t) {
				// try the other name
			}
		}
		return null;
	}

	private static Acc acc(Object engine) {
		Acc a = BY_ENGINE.get(engine);
		if (a != null) return a;
		String dim = "?";
		try {
			if (LEVEL != null && LEVEL.get(engine) instanceof Level l) dim = PerfGen.dim(l);
		} catch (Throwable t) {
			// unnamed
		}
		String d = dim;
		return BY_ENGINE.computeIfAbsent(engine, k -> new Acc(d));
	}

	/** Light tasks waiting in a server light engine (0 when the list is not reachable). */
	public static int queued(Object engine) {
		try {
			return LIGHT_TASKS == null ? 0 : ((List<?>) LIGHT_TASKS.get(engine)).size();
		} catch (Throwable t) {
			return 0;
		}
	}

	/** Names the engines of every loaded level (once a second, server thread). */
	static void levels(MinecraftServer server) {
		for (ServerLevel level : server.getAllLevels()) {
			Object engine = level.getChunkSource().getLightEngine();
			if (!BY_ENGINE.containsKey(engine)) BY_ENGINE.putIfAbsent(engine, new Acc(PerfGen.dim(level)));
		}
	}

	static void clear() {
		BY_ENGINE.clear();
		CAUSES.clear();
	}

	// ── hooks ──

	public static void batchStart(Object engine) {
		PerfGen.seen(PerfGen.HOOK_LIGHT_BATCH);
		if (!PerfGen.light) return;
		PerfGenTimer t = PerfGenTimer.outer();
		Acc a = acc(engine);
		long q = queued(engine);
		long m = a.queueMax.get();
		while (q > m && !a.queueMax.compareAndSet(m, q)) m = a.queueMax.get();
		t.lightAcc = a;
		t.lightBlock = 0;
		t.lightSky = 0;
		t.push(engine);
	}

	public static void batchEnd(Object engine) {
		if (!PerfGen.light) return;
		PerfGenTimer t = PerfGenTimer.outer();
		Acc a = (Acc) t.lightAcc;
		t.lightAcc = null;
		long dt = t.pop(engine);
		if (a == null || dt < 0) return;
		a.batches.increment();
		a.time.add(dt);
		a.block.add(t.lightBlock);
		a.sky.add(t.lightSky);
		long l = a.longest.get();
		while (dt > l && !a.longest.compareAndSet(l, dt)) l = a.longest.get();
	}

	/** LayerLightEngine.runUpdates, inside a batch only (the client's own light engine is left out). */
	public static void layerStart(Object layer) {
		PerfGen.seen(PerfGen.HOOK_LIGHT_LAYER);
		if (!PerfGen.light) return;
		PerfGenTimer t = PerfGenTimer.outer();
		if (t.lightAcc != null) t.push(layer);
	}

	public static void layerEnd(Object layer, boolean sky) {
		if (!PerfGen.light) return;
		PerfGenTimer t = PerfGenTimer.outer();
		if (t.lightAcc == null) return;
		long dt = t.pop(layer);
		if (dt < 0) return;
		if (sky) t.lightSky += dt;
		else t.lightBlock += dt;
	}

	public static void task(Object engine) {
		PerfGen.seen(PerfGen.HOOK_LIGHT_TASK);
		if (!PerfGen.light) return;
		acc(engine).tasks.increment();
	}

	/** Deep: Level.setBlock queued a light check for the block it placed. */
	public static void cause(Level level, BlockState placed) {
		PerfGen.seen(PerfGen.HOOK_LIGHT_CAUSE);
		if (!PerfGen.deepLight || level.isClientSide) return;
		CAUSES.get(level, placed.getBlock(), null).count();
	}

	static void flush() {
		for (Acc a : BY_ENGINE.values()) {
			long batches = a.batches.sumThenReset(), tasks = a.tasks.sumThenReset(), time = a.time.sumThenReset(),
					block = a.block.sumThenReset(), sky = a.sky.sumThenReset(), longest = a.longest.getAndSet(0),
					queueMax = a.queueMax.getAndSet(0);
			if (batches == 0 && tasks == 0) continue;
			LightStats e = new LightStats();
			if (!e.isEnabled()) continue;
			e.dimension = a.dim;
			e.batches = batches;
			e.tasks = tasks;
			e.time = time;
			e.blockTime = block;
			e.skyTime = sky;
			e.longest = longest;
			e.queueMax = queueMax;
			e.commit();
		}
		CAUSES.flush((s, t) -> {
			LightCause e = new LightCause();
			if (!e.isEnabled()) return;
			e.dimension = s.a;
			e.block = s.b;
			e.calls = t.calls;
			e.commit();
		});
	}
}
