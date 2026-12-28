// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.test;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.Ticket;
import net.minecraft.util.SortedArraySet;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.Collection;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;

/**
 * {@code tickets [max=6]} (SQ-STRS-01M): what keeps the level's chunks in memory. First line: the chunk holders by ticket
 * level (ticking and full up to 33, partly generated up to 44, above it waiting to unload), how many of the last still
 * have an unfinished chunk future, and the unload queues. Then one {@code part=type} line per ticket type with its count,
 * its levels and up to {@code max} chunk positions.
 */
final class TestTickets {

	/** ChunkMap.MAX_CHUNK_DISTANCE (33 + ChunkStatus.maxDistance()): a holder above it has no use left. */
	private static final int MAX_LOADED = 44;

	private TestTickets() {
	}

	static final class Verbs {
		static void register() {
			TestCommand.add("tickets", TestTickets::tickets);
		}
	}

	private static final class Tally {
		int n;
		final TreeMap<Integer, Integer> levels = new TreeMap<>();
		final StringBuilder at = new StringBuilder();
	}

	private static int size(ChunkMap map, String field) {
		Object o = ObfuscationReflectionHelper.getPrivateValue(ChunkMap.class, map, field);
		if (o instanceof Map<?, ?> m) return m.size();
		if (o instanceof Queue<?> q) return q.size();
		return o instanceof Collection<?> c ? c.size() : -1;
	}

	private static void tickets(TestCtx c) {
		ServerLevel level = c.level();
		c.args.end();
		c.args.checkOpts("dim", "max");
		int max = c.args.optInt("max", 6, 0, 200);
		ChunkMap map = level.getChunkSource().chunkMap;
		Long2ObjectMap<ChunkHolder> holders = ObfuscationReflectionHelper.getPrivateValue(ChunkMap.class, map, "f_140130_"); // visibleChunkMap
		int full = 0, part = 0, out = 0, stuck = 0;
		for (ChunkHolder h : holders.values()) {
			int l = h.getTicketLevel();
			if (l <= 33) full++;
			else if (l <= MAX_LOADED) part++;
			else {
				out++;
				if (!h.getChunkToSave().isDone()) stuck++;
			}
		}
		c.emit(c.line().kv("holders", holders.size()).kv("full", full).kv("partial", part).kv("unloading", out).kv("unfinished", stuck)
				.kv("to_drop", size(map, "f_140139_")).kv("pending_unloads", size(map, "f_140131_")).kv("unload_queue", size(map, "f_140125_"))
				.kv("forced", level.getForcedChunks().size()));
		DistanceManager distances = map.getDistanceManager();
		Long2ObjectMap<SortedArraySet<Ticket<?>>> tickets = ObfuscationReflectionHelper.getPrivateValue(DistanceManager.class, distances, "f_140761_"); // tickets
		Map<String, Tally> byType = new TreeMap<>();
		for (Long2ObjectMap.Entry<SortedArraySet<Ticket<?>>> e : tickets.long2ObjectEntrySet()) {
			for (Ticket<?> t : e.getValue()) {
				Tally y = byType.computeIfAbsent(t.getType().toString(), k -> new Tally());
				if (y.n++ < max) y.at.append(y.at.length() == 0 ? "" : ";").append(ChunkPos.getX(e.getLongKey())).append(',').append(ChunkPos.getZ(e.getLongKey()));
				y.levels.merge(t.getTicketLevel(), 1, Integer::sum);
			}
		}
		byType.forEach((type, y) -> c.emit(c.line().kv("part", "type").kv("type", type).kv("n", y.n)
				.kv("levels", y.levels.toString().replace(" ", "")).kv("chunks", y.at.length() == 0 ? "-" : y.at.toString())));
	}
}
