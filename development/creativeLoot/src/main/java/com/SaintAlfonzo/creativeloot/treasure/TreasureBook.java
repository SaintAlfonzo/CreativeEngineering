// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Who has opened which buried treasure, and which treasures a player has a map to, by chunk (one treasure per chunk).
 * The rules of {@code lootr #3} (STP-203, STP-221): a map goes to a treasure nobody has opened, else to one only others
 * have opened, never to one this player has opened or already has a map to. No Minecraft types, so it is tested without
 * the game (tools/test_treasure_maps.sh).
 */
public final class TreasureBook {

	/** A chest emptied without a player (a hopper on a chest Lootr didn't convert). */
	public static final UUID NOBODY = new UUID(0L, 0L);

	private final Map<Long, Set<UUID>> opened = new TreeMap<>();
	private final Map<UUID, Set<Long>> mapped = new TreeMap<>();

	/** Chunk key, the layout of ChunkPos.asLong. */
	public static long key(int x, int z) { return x & 0xFFFFFFFFL | (z & 0xFFFFFFFFL) << 32; }
	public static int x(long key) { return (int) key; }
	public static int z(long key) { return (int) (key >>> 32); }

	/** True when this is new. */
	public boolean open(long chunk, UUID player) { return opened.computeIfAbsent(chunk, k -> new HashSet<>()).add(player); }
	public boolean map(UUID player, long chunk) { return mapped.computeIfAbsent(player, k -> new HashSet<>()).add(chunk); }

	public Map<Long, Set<UUID>> opened() { return Collections.unmodifiableMap(opened); }
	public Map<UUID, Set<Long>> mapped() { return Collections.unmodifiableMap(mapped); }

	/** This player must not be sent there. */
	public boolean barred(UUID player, long chunk) {
		return opened.getOrDefault(chunk, Set.of()).contains(player) || mapped.getOrDefault(player, Set.of()).contains(chunk);
	}

	/** The chunks the first search passes over: opened by anyone, or already on a map of this player. A copy. */
	public Set<Long> passedOver(UUID player) {
		Set<Long> out = new HashSet<>(opened.keySet());
		out.addAll(mapped.getOrDefault(player, Set.of()));
		return out;
	}

	/** A treasure nobody has opened was passed over within {@code blocks} because this player has a map to it. */
	public boolean passedOwnMap(UUID player, int blockX, int blockZ, int blocks) {
		for (long chunk : mapped.getOrDefault(player, Set.of()))
			if (!opened.containsKey(chunk) && distanceSq(chunk, blockX, blockZ) <= (long) blocks * blocks) return true;
		return false;
	}

	/** The nearest treasure only others have opened, within {@code blocks} of the point, or null. */
	public Long nearestOpenedByOthers(UUID player, int blockX, int blockZ, int blocks) {
		Long best = null;
		long bestDistance = (long) blocks * blocks;
		for (long chunk : opened.keySet()) {
			if (barred(player, chunk)) continue;
			long d = distanceSq(chunk, blockX, blockZ);
			if (d > bestDistance || best != null && d == bestDistance) continue;
			best = chunk;
			bestDistance = d;
		}
		return best;
	}

	/** Squared blocks from the point to the chest column (9, 9) of the chunk. */
	public static long distanceSq(long chunk, int blockX, int blockZ) {
		long dx = x(chunk) * 16L + 9 - blockX, dz = z(chunk) * 16L + 9 - blockZ;
		return dx * dx + dz * dz;
	}
}
