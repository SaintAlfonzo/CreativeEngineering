// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.drift;

/**
 * The numbers of a snow drift column, kept free of Minecraft classes so the headless harness can check them
 * ({@code tools/test_snow_drifts.sh}). Heights are in snow layers: 8 to a block, absolute ({@code y * 8}).
 * Rules: plan_cold_sweat.md 6.6.3 and 6.6.4.
 */
public final class DriftMath {
	public static final int LPB = 8;

	private DriftMath() {}

	/** How a shape's columns stand on the ground. */
	public enum Kind {
		/** Snowfields and forest patches: the surface rises at most 1 block; deeper columns replace whole ground blocks. */
		FLAT,
		/** Buried balls and mounds: the surface stays level with the spot (hollows filled, at most {@code maxFill}),
		 * the depth is dug out of the ground below, a remainder under 1 block lies on top. */
		TRAP
	}

	public static int ceilDiv(int a, int b) {
		return a <= 0 ? 0 : (a + b - 1) / b;
	}

	/** Flat shapes' rim: full depth inside half the radius, a smooth step down to nothing at the rim. */
	public static double flatFalloff(double dn) {
		if (dn <= 0.5) return 1.0;
		if (dn >= 1.0) return 0.0;
		double t = (dn - 0.5) / 0.5;
		return 1.0 - t * t * (3.0 - 2.0 * t);
	}

	/** Traps: a bowl (half a sphere) from the center depth to nothing at the rim. */
	public static double bowl(double dn) {
		return dn >= 1.0 ? 0.0 : Math.sqrt(1.0 - dn * dn);
	}

	/** Layers of a column inside the shape (at least 1, the thin rim), 0 outside it. */
	public static int layers(double center, double falloff) {
		if (falloff <= 0.0) return 0;
		return Math.max(1, (int) Math.round(center * falloff));
	}

	/**
	 * One column: {@code {floor, surface}} in absolute layers, where {@code floor} is the bottom of the snow (the top of
	 * the support block) and {@code surface} its top.
	 *
	 * @param groundTop the top of the column's ground block ({@code (y + 1) * 8})
	 * @param targetTop traps: the level the snow surface keeps (the spot's ground top, raised for a mound)
	 * @param maxFill   traps: most layers a hollow is filled above its own ground
	 * @param layers    the column's wanted pile
	 * @param diggable  ground blocks that may become snow under the column (0 when it does not see the sky)
	 */
	public static int[] column(Kind kind, int groundTop, int targetTop, int maxFill, int layers, int diggable) {
		if (layers <= 0) return new int[] {groundTop, groundTop};
		if (kind == Kind.FLAT) {
			int dig = Math.min(diggable, ceilDiv(layers - LPB, LPB));
			int rise = Math.min(LPB, layers - dig * LPB);
			return new int[] {groundTop - dig * LPB, groundTop + rise};
		}
		int fill = Math.max(0, Math.min(maxFill, targetTop - groundTop));
		int remaining = layers - fill;
		if (remaining <= 0) return new int[] {groundTop, groundTop + layers};
		int dig = Math.min(diggable, remaining / LPB);
		int rise = Math.min(LPB - 1, remaining - dig * LPB);
		return new int[] {groundTop - dig * LPB, groundTop + fill + rise};
	}

	/**
	 * Caps each surface at one block above its lowest neighbor, so no snow wall is taller than a block (no open faces).
	 * {@code surface} is a {@code w * w} grid (row major); {@code inside} marks the shape's columns; outside columns keep
	 * their value (their ground top) and only bound their neighbors. Lowers in place; returns the columns changed.
	 */
	public static int smooth(int[] surface, boolean[] inside, int w, int passes) {
		int changed = 0;
		for (int p = 0; p < passes; p++) {
			boolean any = false;
			for (int z = 0; z < w; z++) {
				for (int x = 0; x < w; x++) {
					int i = z * w + x;
					if (!inside[i]) continue;
					int low = Integer.MAX_VALUE;
					if (x > 0) low = Math.min(low, surface[i - 1]);
					if (x < w - 1) low = Math.min(low, surface[i + 1]);
					if (z > 0) low = Math.min(low, surface[i - w]);
					if (z < w - 1) low = Math.min(low, surface[i + w]);
					if (low != Integer.MAX_VALUE && surface[i] > low + LPB) {
						surface[i] = low + LPB;
						changed++;
						any = true;
					}
				}
			}
			if (!any) break;
		}
		return changed;
	}

	/** Most layers a column holding a small plant keeps (CS-99: fewer than 4). */
	public static final int PLANT_MAX = 3;

	/**
	 * Varies the top of each shape column by {@code jitter} layers (CS-98: near the edges and on top the layer counts
	 * vary like generated snow), keeping at least one layer over the floor and at most {@code cap} (the column's highest
	 * allowed surface: one block over its own ground for all but mounds, CS-112). Run {@link #smooth} after.
	 */
	public static void vary(int[] surface, int[] floor, int[] cap, boolean[] inside, int[] jitter) {
		for (int i = 0; i < surface.length; i++) {
			if (!inside[i] || surface[i] <= floor[i]) continue;
			surface[i] = Math.max(floor[i] + 1, Math.min(cap[i], surface[i] + jitter[i]));
		}
	}

	/** Cryosol up to 16 layers of pile, permafrost over 16 (WD-H6). */
	public static boolean permafrost(int pile) {
		return pile > 2 * LPB;
	}

	/**
	 * Normalized distance of a column from the center (1 = the rim), with the rim wobbled by two harmonics
	 * ({@code phase1}, {@code phase2}) and the shape stretched along an axis at {@code angle} by {@code aspect} (1 = round).
	 */
	public static double dn(double dx, double dz, double radius, double aspect, double angle, double phase1, double phase2) {
		double c = Math.cos(angle), s = Math.sin(angle);
		double u = dx * c + dz * s, v = (-dx * s + dz * c) / aspect;
		double d = Math.sqrt(u * u + v * v);
		if (d == 0.0) return 0.0;
		double theta = Math.atan2(v, u);
		double r = radius * (1.0 + 0.12 * Math.sin(2.0 * theta + phase1) + 0.08 * Math.sin(3.0 * theta + phase2));
		return d / r;
	}
}
