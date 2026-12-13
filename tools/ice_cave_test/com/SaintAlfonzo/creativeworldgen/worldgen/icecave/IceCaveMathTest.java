// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.icecave;

/**
 * Headless check of the ice cave layout rules (CWG-H01; CS-172, row temperature #105): tools/test_ice_cave_lining.sh.
 */
public final class IceCaveMathTest {
	static int fails = 0, oks = 0;

	static void check(boolean ok, String what) {
		if (ok) oks++;
		else { fails++; System.out.println("FAIL " + what); }
	}

	public static void main(String[] args) {
		// lining by distance: packed ice 1..2, permafrost 3..4, keep beyond and in the air
		check(IceCaveMath.lining(0, 0) == IceCaveMath.KEEP, "air stays");
		check(IceCaveMath.lining(1, 0) == IceCaveMath.PACKED_ICE, "d1 packed ice");
		check(IceCaveMath.lining(2, 0) == IceCaveMath.PACKED_ICE, "d2 packed ice");
		check(IceCaveMath.lining(3, 0) == IceCaveMath.PERMAFROST, "d3 permafrost shell");
		check(IceCaveMath.lining(4, 0) == IceCaveMath.PERMAFROST, "d4 permafrost shell");
		check(IceCaveMath.lining(5, 0) == IceCaveMath.KEEP, "d5 stone");
		// exposed: permafrost reaches the air
		check(IceCaveMath.lining(1, 0.9) == IceCaveMath.PERMAFROST, "exposed d1 permafrost");
		check(IceCaveMath.lining(5, 0.9) == IceCaveMath.KEEP, "exposed d5 stone");

		// cover depth 1..3 or none
		boolean[] seen = new boolean[4];
		for (int h = 0; h < 30; h++) {
			int c = IceCaveMath.coverDepth(0.5, h);
			check(c >= 1 && c <= 3, "cover 1..3, got " + c);
			seen[c] = true;
		}
		check(seen[1] && seen[2] && seen[3], "every cover depth occurs");
		check(IceCaveMath.coverDepth(-0.9, 7) == 0, "bare floor");
		check(IceCaveMath.coverKind(0.5) == IceCaveMath.SNOW && IceCaveMath.coverKind(-0.5) == IceCaveMath.ICE, "cover kinds");

		// cryosol only on raised floors
		check(IceCaveMath.cryosol(2, 0.5), "raised floor cryosol");
		check(!IceCaveMath.cryosol(1, 0.5), "flat floor no cryosol");
		check(!IceCaveMath.cryosol(4, -0.5), "patch noise off");

		// distances: a 9x9x9 box, air only at the center
		int s = 9;
		boolean[] air = new boolean[s * s * s];
		air[(4 * s + 4) * s + 4] = true;
		byte[] d = IceCaveMath.distances(air, s, s, s, 4);
		check(d[(4 * s + 4) * s + 4] == 0, "air 0");
		check(d[(4 * s + 4) * s + 5] == 1, "side 1");
		check(d[(5 * s + 5) * s + 5] == 3, "corner diagonal 3");
		check(d[(4 * s + 4) * s + 8] == 4, "4 away");
		check(d[(0 * s + 0) * s + 0] == 5, "far is max + 1");
		// no air at all
		byte[] none = IceCaveMath.distances(new boolean[27], 3, 3, 3, 4);
		check(none[13] == 5, "no air -> max + 1");

		// hash spreads
		int same = 0;
		for (int i = 0; i < 100; i++) if (IceCaveMath.hash(1L, i, 0, 0) % 3 == IceCaveMath.hash(1L, i + 1, 0, 0) % 3) same++;
		check(same < 60, "hash spreads (" + same + " same)");

		System.out.println("IceCaveMathTest: " + oks + " OK, " + fails + " FAIL");
		if (fails > 0) System.exit(1);
	}
}
