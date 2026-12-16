// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.dune;

/** Pure checks of the dune wave field (tools/test_sand_dunes.sh): heights, slopes, share of bare ground. */
public class DuneMathTest {
	public static void main(String[] a) {
		int bad = 0;
		for (long seed : new long[]{1, 42, -7319, 9876543210L}) {
			int n = 0, bare = 0, top = 0, steep = 0;
			double max = 0;
			for (int x = -600; x < 600; x += 2) {
				for (int z = -600; z < 600; z += 2) {
					double h = DuneMath.height(seed, x, z), e = DuneMath.height(seed, x + 1, z), s = DuneMath.height(seed, x, z + 1);
					n++;
					max = Math.max(max, h);
					if (DuneMath.layers(h, 0) == 0) bare++;
					if (h >= 12) top++;
					if (Math.abs(h - e) > 3 || Math.abs(h - s) > 3) steep++;
				}
			}
			String r = String.format("seed %d: bare %.2f, 12 layers or more %.2f, steep %.4f, highest %.1f", seed, bare / (double) n, top / (double) n, steep / (double) n, max);
			boolean ok = max > 15 && max <= 16.001 && bare > 0.05 * n && bare < 0.45 * n && top > 0.1 * n && steep < 0.002 * n;
			System.out.println((ok ? "ok " : "FAIL ") + r);
			if (!ok) bad++;
		}
		if (DuneMath.layers(16, 1) != 20 || DuneMath.layers(0.2, 2) != 0 || DuneMath.layers(4, -1) != 0) { bad++; System.out.println("FAIL layers()"); }
		System.out.println(bad == 0 ? "ALL OK" : bad + " FAILED");
		if (bad > 0) System.exit(1);
	}
}
