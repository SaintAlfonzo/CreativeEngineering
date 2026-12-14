// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.drift;

import com.SaintAlfonzo.creativeworldgen.worldgen.drift.DriftMath.Kind;

/** Headless checks of {@link DriftMath} (tools/test_snow_drifts.sh). */
public final class DriftMathTest {
	static int fails, checks;

	static void eq(String what, long want, long got) {
		checks++;
		if (want != got) {
			fails++;
			System.out.println("FAIL " + what + ": want " + want + ", got " + got);
		}
	}

	static void ok(String what, boolean b) {
		checks++;
		if (!b) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	public static void main(String[] args) {
		int gt = 70 * 8; // ground top of a block at y 69

		// 6.6.3: the snowfield cross-section; layers per column, whole blocks dug, never more than 1 block above ground
		int[] layers = {1, 2, 4, 4, 8, 8, 8, 12, 12, 16, 16, 16, 24, 24};
		int[] dug = {0, 0, 0, 0, 0, 0, 0, 1, 1, 1, 1, 1, 2, 2};
		for (int i = 0; i < layers.length; i++) {
			int[] c = DriftMath.column(Kind.FLAT, gt, 0, 0, layers[i], 4);
			eq("flat " + layers[i] + " dug blocks", dug[i], (gt - c[0]) / 8);
			eq("flat " + layers[i] + " pile", layers[i], c[1] - c[0]);
			ok("flat " + layers[i] + " rises at most a block", c[1] - gt <= 8 && c[1] > gt);
			eq("flat " + layers[i] + " floor on a block edge", 0, Math.floorMod(c[0], 8));
		}
		// dig limited by the ground that may turn into snow: the pile is shallower, still at most a block above ground
		int[] c = DriftMath.column(Kind.FLAT, gt, 0, 0, 24, 1);
		eq("flat 24 with 1 diggable: pile", 16, c[1] - c[0]);
		c = DriftMath.column(Kind.FLAT, gt, 0, 0, 24, 0);
		eq("flat 24 under trees (no dig): pile", 8, c[1] - c[0]);

		// traps: flush with the spot, depth dug out, a remainder under a block on top
		c = DriftMath.column(Kind.TRAP, gt, gt, 8, 40, 8);
		eq("trap 40 flush: surface", gt, c[1]);
		eq("trap 40 flush: pile", 40, c[1] - c[0]);
		c = DriftMath.column(Kind.TRAP, gt, gt, 8, 45, 8);
		eq("trap 45: rise", 5, c[1] - gt);
		eq("trap 45: pile", 45, c[1] - c[0]);
		c = DriftMath.column(Kind.TRAP, gt, gt, 8, 1, 8);
		eq("trap rim 1: on the ground", gt, c[0]);
		eq("trap rim 1: pile", 1, c[1] - c[0]);
		c = DriftMath.column(Kind.TRAP, gt - 8, gt, 8, 40, 8);
		eq("trap in a hollow: surface at the level", gt, c[1]);
		eq("trap in a hollow: pile", 40, c[1] - c[0]);
		c = DriftMath.column(Kind.TRAP, gt, gt, 8, 40, 2);
		eq("trap 40, 2 diggable: pile", 23, c[1] - c[0]);
		ok("trap 40, 2 diggable: below a block above ground", c[1] - gt < 8);
		c = DriftMath.column(Kind.TRAP, gt, gt + 16, 16, 48, 8);
		eq("mound 2 blocks: surface", gt + 16, c[1]);
		eq("mound 2 blocks: pile", 48, c[1] - c[0]);
		c = DriftMath.column(Kind.TRAP, gt, gt, 8, 0, 8);
		eq("no layers: nothing", 0, c[1] - c[0]);

		// wall cap: a column 5 blocks above its neighbors comes down to one block above the lowest
		int w = 3;
		int[] s = {gt, gt, gt, gt, gt + 40, gt, gt, gt, gt};
		boolean[] in = {false, false, false, false, true, false, false, false, false};
		DriftMath.smooth(s, in, w, 4);
		eq("smooth center", gt + 8, s[4]);
		// a 5x5 grid: a 3x3 block 30 layers above the ground around it steps down a block at a time
		int[] g = new int[25];
		boolean[] gin = new boolean[25];
		for (int i = 0; i < 25; i++) {
			int x = i % 5, z = i / 5;
			boolean mid = x > 0 && x < 4 && z > 0 && z < 4;
			g[i] = mid ? gt + 30 : gt;
			gin[i] = mid;
		}
		DriftMath.smooth(g, gin, 5, 8);
		for (int i = 1; i < 5; i++) ok("smooth step " + i, Math.abs(g[10 + i] - g[10 + i - 1]) <= 8);
		eq("smooth middle", gt + 16, g[12]);

		// a cap passed back along a row (low end at the far right) needs a pass per step: 4 passes left walls
		// (biomes #23, run r1206cs5 CWG-13); the feature now smooths until nothing changes
		int rw = 12;
		int[] row = new int[rw * rw];
		boolean[] rin = new boolean[rw * rw];
		for (int i = 0; i < row.length; i++) {
			int x = i % rw, z = i / rw;
			boolean mid = z == 1 && x < rw - 1;
			row[i] = mid ? gt + 80 : (z == 1 ? gt : gt + 80);
			rin[i] = mid;
		}
		DriftMath.smooth(row, rin, rw, rw * rw);
		boolean walls = false;
		for (int x = 1; x < rw; x++) walls |= Math.abs(row[rw + x] - row[rw + x - 1]) > 8;
		ok("smooth to the end: no wall along the row", !walls);

		// settle (biomes #23, r1212L CWG-13 walls of 9 and 10 layers): snow already standing, which the writer keeps,
		// sets a floor. A 1x5 inside row between bare ground (x 0) and an outside column of old snow 3 blocks up (x 6)
		{
			int sw = 7, sn = sw * sw;
			int[] st = new int[sn], snow = new int[sn], base = new int[sn];
			java.util.Arrays.fill(base, gt);
			boolean[] sin = new boolean[sn];
			java.util.Arrays.fill(snow, Integer.MIN_VALUE);
			for (int i = 0; i < sn; i++) st[i] = gt;
			for (int x = 1; x <= 5; x++) { sin[sw + x] = true; st[sw + x] = gt + 4; }
			st[sw + 6] = snow[sw + 6] = gt + 24;            // old snow outside, 3 blocks over the ground
			DriftMath.settle(st, snow, base, sin, sw, sn);
			eq("settle: next to the old snow, one block under it", gt + 16, st[sw + 5]);
			eq("settle: staircase", gt + 8, st[sw + 4]);
			eq("settle: plan kept where no snow holds it", gt + 4, st[sw + 3]);
			// old snow on an inside column (a neighbor chunk's layer): its neighbors come within a block of it
			int[] s2 = new int[sn], snow2 = new int[sn];
			java.util.Arrays.fill(snow2, Integer.MIN_VALUE);
			for (int i = 0; i < sn; i++) s2[i] = gt;
			for (int x = 1; x <= 5; x++) { s2[sw + x] = gt + 8; }
			s2[sw + 3] = gt + 8;
			snow2[sw + 3] = gt + 17;                          // 2 blocks and a layer of old snow
			DriftMath.settle(s2, snow2, base, sin, sw, sn);
			eq("settle: inside old snow kept", gt + 17, s2[sw + 3]);
			ok("settle: neighbors of the old snow within a block", s2[sw + 2] >= gt + 9 && s2[sw + 4] >= gt + 9);
			boolean w2 = false;
			for (int x = 2; x <= 5; x++) w2 |= s2[sw + x] - s2[sw + x - 1] > 8 || s2[sw + x - 1] - s2[sw + x] > 8;
			ok("settle: no snow wall inside the row", !w2);
			// without old snow it is the plain smooth
			int[] s3 = new int[sn], s4 = new int[sn], none = new int[sn];
			java.util.Arrays.fill(none, Integer.MIN_VALUE);
			for (int i = 0; i < sn; i++) s3[i] = s4[i] = (sin[i] ? gt + 40 : gt);
			DriftMath.settle(s3, none, base, sin, sw, sn);
			DriftMath.smooth(s4, sin, sw, sn);
			ok("settle without old snow = smooth", java.util.Arrays.equals(s3, s4));
			// r1213b1 CWG-13: the 1-layer snow of higher ground outside (3 blocks up) is no face: it raises nothing
			int[] s5 = new int[sn], snow5 = new int[sn], base5 = new int[sn];
			java.util.Arrays.fill(snow5, Integer.MIN_VALUE);
			java.util.Arrays.fill(base5, gt);
			for (int i = 0; i < sn; i++) s5[i] = gt;
			for (int x = 1; x <= 5; x++) s5[sw + x] = gt + 4;
			base5[sw + 6] = gt + 24;
			s5[sw + 6] = snow5[sw + 6] = gt + 25;
			DriftMath.settle(s5, snow5, base5, sin, sw, sn);
			eq("settle: snow cover of higher ground raises nothing", gt + 4, s5[sw + 5]);
			eq("settle: snow cover of higher ground, row kept", gt + 4, s5[sw + 1]);
			// an inside column raised by a real face passes the floor on only while its snow is over a block deep
			int[] s6 = new int[sn], snow6 = new int[sn], base6 = new int[sn];
			java.util.Arrays.fill(snow6, Integer.MIN_VALUE);
			for (int i = 0; i < sn; i++) { base6[i] = gt + 8 * Math.max(0, 6 - (i % sw)); s6[i] = base6[i]; }
			for (int x = 1; x <= 5; x++) s6[sw + x] = base6[sw + x] + 4;
			s6[sw + 6] = snow6[sw + 6] = base6[sw + 6] + 24; // 3 blocks of snow on the last column
			DriftMath.settle(s6, snow6, base6, sin, sw, sn);
			ok("settle: staircase stops where the ground meets it", s6[sw + 4] - base6[sw + 4] <= 8 && s6[sw + 3] - base6[sw + 3] <= 8);
		}

		// keepFaces (r1213b0/r1213b1 CWG-13): a dug column above a natural 2-block step keeps its ground
		{
			int kw = 3, kn = 9;
			int[] fl = new int[kn], su = new int[kn], ba = new int[kn];
			boolean[] kin = new boolean[kn];
			for (int i = 0; i < kn; i++) { ba[i] = su[i] = fl[i] = gt; }
			kin[4] = true; fl[4] = gt - 16; su[4] = gt + 4;       // dug 2 blocks, 4 layers on top
			su[3] = ba[3] = fl[3] = gt - 16;                      // the west neighbor 2 blocks lower
			eq("keepFaces: one column", 1, DriftMath.keepFaces(fl, su, ba, kin, kw));
			eq("keepFaces: no dig above the step", gt, fl[4]);
			su[3] = ba[3] = fl[3] = gt - 8;                       // a 1-block step: face of 1.5 blocks if dug 2
			fl[4] = gt - 16;
			DriftMath.keepFaces(fl, su, ba, kin, kw);
			ok("keepFaces: face at most a block", su[4] - Math.max(fl[4], su[3]) <= 8);
			su[3] = ba[3] = fl[3] = gt;                           // level ground: the dig stays
			fl[4] = gt - 16;
			eq("keepFaces: level ground keeps the dig", 0, DriftMath.keepFaces(fl, su, ba, kin, kw));
		}

		// cryosol up to 16 layers, permafrost over 16 (WD-H6)
		ok("16 layers: cryosol", !DriftMath.permafrost(16));
		ok("17 layers: permafrost", DriftMath.permafrost(17));

		// profiles
		eq("bowl center", 1000, Math.round(DriftMath.bowl(0) * 1000));
		eq("flat falloff inside half", 1000, Math.round(DriftMath.flatFalloff(0.4) * 1000));
		eq("rim: nothing outside", 0, DriftMath.layers(40, DriftMath.bowl(1.0)));
		eq("rim: at least one layer inside", 1, DriftMath.layers(40, DriftMath.bowl(0.9999)));
		double prev = 2;
		for (double d = 0; d < 1; d += 0.05) {
			double f = DriftMath.flatFalloff(d);
			ok("flat falloff falls at " + d, f <= prev + 1e-9);
			prev = f;
		}
		// wobble keeps the rim within 20% of the radius
		for (double a = 0; a < Math.PI * 2; a += 0.3) {
			double dn = DriftMath.dn(Math.cos(a) * 10, Math.sin(a) * 10, 10, 1, 0, 1.3, 4.1);
			ok("wobble at " + a, dn > 1 / 1.21 && dn < 1 / 0.79);
		}
		eq("center dn", 0, Math.round(DriftMath.dn(0, 0, 10, 0.7, 1, 0, 0) * 1000));

		// vary (CS-98): the top moves by the jitter, never under one layer over the floor, never over the cap (CS-112
		// 1-block rise, CS-99 plant columns at 3 layers)
		{
			int[] sf = {gt + 4, gt + 1, gt + 8, gt + 2, gt};
			int[] fl = {gt, gt, gt - 8, gt, gt};
			int[] cp = {gt + 8, gt + 8, gt + 8, gt + DriftMath.PLANT_MAX, gt + 8};
			boolean[] ins = {true, true, true, true, false};
			int[] j = {2, -2, 2, 2, 2};
			DriftMath.vary(sf, fl, cp, ins, j);
			eq("vary: raised", gt + 6, sf[0]);
			eq("vary: rim keeps 1 layer", gt + 1, sf[1]);
			eq("vary: capped at a block over its ground", gt + 8, sf[2]);
			eq("vary: plant column under 4 layers", gt + 3, sf[3]);
			eq("vary: outside untouched", gt, sf[4]);
		}

		System.out.println("DriftMathTest: " + (checks - fails) + "/" + checks + " passed");
		if (fails > 0) System.exit(1);
	}
}
