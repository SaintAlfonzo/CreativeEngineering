// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.seasons;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The neighbor biome search: which land a river or beach column belongs to. Rings of 8 directions at 8, 16, 24, 32, 48,
 * 64, ... blocks; the first ring with any land decides by majority, ties to the first found. Used by the weather
 * ({@link SeasonTypes#resolve}) and by Creative Delight's jungle river plants (crops/BiomeNearby).
 */
public final class NeighborBiomes {
	private static final int[] RING_STEPS = {8, 16, 24, 32, 48, 64, 96, 128, 192, 256};
	private static final int[][] DIRECTIONS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}, {1, 1}, {-1, 1}, {-1, -1}, {1, -1}};

	/** The land biome of a column, null when it has none (river, beach, ocean, or not readable). */
	public interface LandAt<T> {
		@Nullable
		T land(int x, int z);
	}

	private NeighborBiomes() {}

	/** The land nearest to a column, looking at most {@code radius} blocks away; null when there is none. */
	@Nullable
	public static <T> T nearest(int x, int z, int radius, LandAt<T> at) {
		for (int step : RING_STEPS) {
			if (step > radius) return null;
			Map<T, Integer> votes = new LinkedHashMap<>();
			for (int[] d : DIRECTIONS) {
				int dist = d[0] != 0 && d[1] != 0 ? Math.round(step * 0.7071F) : step;
				T land = at.land(x + d[0] * dist, z + d[1] * dist);
				if (land != null) votes.merge(land, 1, Integer::sum);
			}
			T found = null;
			int best = 0;
			for (Map.Entry<T, Integer> e : votes.entrySet()) {
				if (e.getValue() > best) {
					best = e.getValue();
					found = e.getKey();
				}
			}
			if (found != null) return found;
		}
		return null;
	}
}
