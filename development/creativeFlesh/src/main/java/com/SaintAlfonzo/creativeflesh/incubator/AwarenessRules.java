// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import java.util.List;
import java.util.Set;

/**
 * The plain rules of {@link Awareness}, without Minecraft classes ({@code tools/test_incubators.sh}): who notices, when a
 * spot is a new one, when touched flesh adds up, how much of the tank extra spawns may use.
 */
public final class AwarenessRules {

	/** A main incubator in question. */
	public record Main<T>(T id, boolean big, double distanceSqr, boolean claims) {}

	private AwarenessRules() {}

	/**
	 * Who notices something at a place (R13, R43): a big main in range (the claimer first, then the nearest), else the small main
	 * claiming the chunk, else the nearest small one in range; null for nobody. A claimer is always in range.
	 */
	public static <T> T noticer(List<Main<T>> mains, double smallRange, double bigRange) {
		Main<T> best = null;
		for (Main<T> m : mains) {
			double range = m.big() ? bigRange : smallRange;
			if (!m.claims() && m.distanceSqr() > range * range) continue;
			if (best == null || before(m, best)) best = m;
		}
		return best == null ? null : best.id();
	}

	private static <T> boolean before(Main<T> a, Main<T> b) {
		if (a.big() != b.big()) return a.big();
		if (a.claims() != b.claims()) return a.claims();
		return a.distanceSqr() < b.distanceSqr();
	}

	/** Cubes of 32 blocks: two places in the same one are one spot. */
	public static boolean sameCube(int x, int y, int z, int x2, int y2, int z2) {
		return x >> 5 == x2 >> 5 && y >> 5 == y2 >> 5 && z >> 5 == z2 >> 5;
	}

	/** Adds a touched flesh block; true (and the count starts over) when it is the {@code needed}th different one. */
	public static boolean touch(Set<Long> touched, long block, int needed) {
		if (!touched.add(block) || touched.size() < needed) return false;
		touched.clear();
		return true;
	}

	/** Tank an extra spawn leaves untouched: it uses at most {@code share} of the capacity (D81). */
	public static double keep(double capacity, double share) {
		return capacity * (1.0 - share);
	}

	/** Index of the candidate nearest to a spot, -1 without any. {@code points}: x, y, z each. */
	public static int nearest(List<double[]> points, double x, double y, double z) {
		int best = -1;
		double least = Double.MAX_VALUE;
		for (int i = 0; i < points.size(); i++) {
			double[] p = points.get(i);
			double d = (p[0] - x) * (p[0] - x) + (p[1] - y) * (p[1] - y) + (p[2] - z) * (p[2] - z);
			if (d < least) {
				least = d;
				best = i;
			}
		}
		return best;
	}
}
