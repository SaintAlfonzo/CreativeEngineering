// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.dune;

/** The dune wave field, free of game classes (tools/test_sand_dunes.sh). Heights in sand layers, 8 to a block. */
public final class DuneMath {

	private DuneMath() {}

	public static final int MIN = 4, MAX = 16;
	/** Blocks between two ridges, and along a ridge. */
	private static final double ACROSS = 34.0, ALONG = 70.0;
	/** Field values below this are bare hollows. */
	private static final double HOLLOW = 0.30;

	/** Dune height at a column, 0 in a hollow, else rising from nothing at the edge through 4 to 16. */
	public static double height(long seed, int x, int z) {
		// ridges lie across one wind direction per world; a slow warp bends them
		double wind = (seed & 1023L) / 1024.0 * Math.PI;
		double wx = x + 14.0 * (noise(seed + 11, x / 60.0, z / 60.0) - 0.5), wz = z + 14.0 * (noise(seed + 12, x / 60.0, z / 60.0) - 0.5);
		double u = (wx * Math.cos(wind) + wz * Math.sin(wind)) / ACROSS, v = (wz * Math.cos(wind) - wx * Math.sin(wind)) / ALONG;
		double f = 0.75 * noise(seed, u, v) + 0.25 * noise(seed + 1, u * 2.3, v * 2.3);
		if (f <= HOLLOW) return 0.0;
		double h = Math.min(1.0, (f - HOLLOW) / 0.42);
		return MAX * h * h * (3.0 - 2.0 * h);
	}

	/**
	 * Layers to lay on one column: the dune on the smoothed ground. {@code smooth} is the mean ground around the column
	 * less its own, in blocks; it fades in with the dune so that an edge meets the bare sand at its own height.
	 */
	public static int layers(double dune, double smooth) {
		if (dune < 0.5) return 0;
		double part = Math.min(1.0, dune / MIN);
		return (int) Math.round(Math.max(0.0, Math.min(MAX + 4.0, dune + 8.0 * smooth * part)));
	}

	/** Smooth value noise, 0 to 1. */
	static double noise(long seed, double x, double z) {
		int ix = (int) Math.floor(x), iz = (int) Math.floor(z);
		double fx = x - ix, fz = z - iz;
		fx = fx * fx * fx * (fx * (fx * 6 - 15) + 10);
		fz = fz * fz * fz * (fz * (fz * 6 - 15) + 10);
		double a = hash(seed, ix, iz), b = hash(seed, ix + 1, iz), c = hash(seed, ix, iz + 1), d = hash(seed, ix + 1, iz + 1);
		return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
	}

	private static double hash(long seed, int x, int z) {
		long h = seed * 0x9E3779B97F4A7C15L + x * 0xC2B2AE3D27D4EB4FL + z * 0x165667B19E3779F9L;
		h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
		h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
		return ((h ^ (h >>> 31)) >>> 11) / (double) (1L << 53);
	}
}
