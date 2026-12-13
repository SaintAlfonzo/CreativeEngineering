// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.icecave;

import java.util.Arrays;

/**
 * The ice cave layout rules of {@link IceCaveLiningFeature} (CS-172, row {@code temperature #105}), free of Minecraft
 * classes so {@code tools/test_ice_cave_lining.sh} checks them headless. Distances are block steps (6 sides) from the
 * nearest cave air.
 * <ul>
 * <li>Rock 1 to 3 or 4 steps from the air is packed ice (the inside; 3 where the exposure noise is over 0, else
 * {@link #ICE_DEPTH}), the next {@link #SHELL_THICKNESS} steps (to 5 or 6, at most {@link #SHELL_DEPTH}) are
 * permafrost (the outer shell; CS-190); where the exposure noise is over {@link #EXPOSE} the packed ice is missing and the
 * permafrost shows (about one wall in five: the inside is mostly packed ice).</li>
 * <li>A packed ice floor (air above) under cover noise over {@link #COVER} (common) carries 1 to 3 blocks of ice or snow
 * block in place of its top lining blocks (packed ice, then the permafrost under it).</li>
 * <li>A permafrost floor that stands raised (2 or more of its 4 sides open to air) turns to cryosol where the patch
 * noise is over {@link #CRYOSOL_PATCH} (semi-common).</li>
 * </ul>
 */
public final class IceCaveMath {
	private IceCaveMath() {}

	public static final int KEEP = 0, PACKED_ICE = 1, PERMAFROST = 2, ICE = 3, SNOW = 4, CRYOSOL = 5;
	public static final int ICE_DEPTH = 4, ICE_DEPTH_THIN = 3, SHELL_THICKNESS = 2, SHELL_DEPTH = ICE_DEPTH + SHELL_THICKNESS;
	/** Noise thresholds; noise values are simplex noise in -1..1. */
	public static final double EXPOSE = 0.35, COVER = -0.25, CRYOSOL_PATCH = 0.0;
	/** Noise scales (per block). */
	public static final double EXPOSE_SCALE = 0.09, COVER_SCALE = 0.06, KIND_SCALE = 0.04, CRYOSOL_SCALE = 0.12;

	/** Packed ice, permafrost or keep, for rock {@code dist} steps from cave air. */
	public static int lining(int dist, double exposeNoise) {
		int ice = exposeNoise > 0.0 ? ICE_DEPTH_THIN : ICE_DEPTH;
		if (dist < 1 || dist > ice + SHELL_THICKNESS) return KEEP;
		if (exposeNoise > EXPOSE) return PERMAFROST;
		return dist <= ice ? PACKED_ICE : PERMAFROST;
	}

	/** Blocks of ice or snow on a packed ice floor: 0 (bare) or 1 to 3. */
	public static int coverDepth(double coverNoise, int hash) {
		return coverNoise > COVER ? 1 + Math.floorMod(hash, 3) : 0;
	}

	/** The floor cover's block: snow block or ice, in broad patches. */
	public static int coverKind(double kindNoise) {
		return kindNoise > 0.0 ? SNOW : ICE;
	}

	/** Cryosol on an exposed permafrost floor with {@code openSides} of its 4 sides open to air. */
	public static boolean cryosol(int openSides, double patchNoise) {
		return openSides >= 2 && patchNoise > CRYOSOL_PATCH;
	}

	/** A hash of a block position for the cover depth roll. */
	public static int hash(long seed, int x, int y, int z) {
		long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (y * 0xC2B2AE3D27D4EB4FL) ^ (z * 0x165667B19E3779F9L);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (int) (h & 0x7FFFFFFF);
	}

	/**
	 * Steps from the nearest air cell in a box of {@code sx} x {@code sy} x {@code sz} cells (index
	 * {@code (y * sz + z) * sx + x}), 6-neighbor, up to {@code max}; air is 0, anything farther {@code max + 1}.
	 */
	public static byte[] distances(boolean[] air, int sx, int sy, int sz, int max) {
		int n = sx * sy * sz;
		byte[] d = new byte[n];
		Arrays.fill(d, (byte) (max + 1));
		int[] queue = new int[n];
		int head = 0, tail = 0;
		for (int i = 0; i < n; i++) if (air[i]) { d[i] = 0; queue[tail++] = i; }
		int layer = sx * sz;
		while (head < tail) {
			int i = queue[head++];
			int di = d[i];
			if (di >= max) continue;
			int x = i % sx, z = (i / sx) % sz, y = i / layer;
			if (x > 0) tail = step(d, queue, tail, i - 1, di);
			if (x < sx - 1) tail = step(d, queue, tail, i + 1, di);
			if (z > 0) tail = step(d, queue, tail, i - sx, di);
			if (z < sz - 1) tail = step(d, queue, tail, i + sx, di);
			if (y > 0) tail = step(d, queue, tail, i - layer, di);
			if (y < sy - 1) tail = step(d, queue, tail, i + layer, di);
		}
		return d;
	}

	private static int step(byte[] d, int[] queue, int tail, int j, int di) {
		if (d[j] > di + 1) {
			d[j] = (byte) (di + 1);
			queue[tail++] = j;
		}
		return tail;
	}
}
