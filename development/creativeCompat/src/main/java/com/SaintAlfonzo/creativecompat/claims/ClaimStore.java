// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.claims;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.ToIntFunction;

/**
 * Who holds which chunk, as the client was told, by dimension, region of 32 by 32 chunks and chunk. Written on the client
 * thread, read by Xaero's map threads. No game types: tools/pets_test runs it.
 *
 * @param <D> a dimension's key
 */
public final class ClaimStore<D> {


	private final Map<D, Map<Long, Map<Long, UUID>>> dimensions = new ConcurrentHashMap<>();

	private static long key(int x, int z) {
		return (long) z << 32 | x & 0xFFFFFFFFL;
	}

	/** @param team null: nobody's any more */
	public void put(D dimension, int x, int z, UUID team) {
		Map<Long, Map<Long, UUID>> regions = dimensions.computeIfAbsent(dimension, d -> new ConcurrentHashMap<>());
		long region = key(x >> 5, z >> 5);
		if (team != null) {
			regions.computeIfAbsent(region, r -> new ConcurrentHashMap<>()).put(key(x, z), team);
			return;
		}
		Map<Long, UUID> chunks = regions.get(region);
		if (chunks == null) return;
		chunks.remove(key(x, z));
		if (chunks.isEmpty()) regions.remove(region);
	}

	public UUID get(D dimension, int x, int z) {
		Map<Long, Map<Long, UUID>> regions = dimensions.get(dimension);
		Map<Long, UUID> chunks = regions == null ? null : regions.get(key(x >> 5, z >> 5));
		return chunks == null ? null : chunks.get(key(x, z));
	}

	public boolean hasRegion(D dimension, int regionX, int regionZ) {
		Map<Long, Map<Long, UUID>> regions = dimensions.get(dimension);
		return regions != null && regions.containsKey(key(regionX, regionZ));
	}

	public void clear() {
		dimensions.clear();
	}

	/** Which sides of a chunk of {@code team} border on a chunk that is not: north, east, south, west. */
	public boolean[] borders(D dimension, int x, int z, UUID team) {
		return new boolean[] {
				!team.equals(get(dimension, x, z - 1)), !team.equals(get(dimension, x + 1, z)),
				!team.equals(get(dimension, x, z + 1)), !team.equals(get(dimension, x - 1, z))};
	}

	/** Changes with every claim in the region and along its outside edge, and with the teams' colors; 0 without claims. */
	public int hash(D dimension, int regionX, int regionZ, ToIntFunction<UUID> color) {
		if (!hasRegion(dimension, regionX, regionZ)) return 0;
		int startX = regionX << 5, startZ = regionZ << 5;
		int hash = 1;
		for (int x = -1; x <= 32; x++) {
			for (int z = -1; z <= 32; z++) {
				UUID team = get(dimension, startX + x, startZ + z);
				hash = hash * 31 + (team == null ? 0 : team.hashCode() * 31 + color.applyAsInt(team));
			}
		}
		return hash == 0 ? 1 : hash;
	}
}
