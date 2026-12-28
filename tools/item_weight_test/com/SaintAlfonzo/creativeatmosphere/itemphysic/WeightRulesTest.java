// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativeatmosphere.itemphysic.WeightRules.Entry;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.WeightRules.Weight;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Pure checks of WeightRules and the weight table (tools/test_item_weights.sh). Args: table, family names. */
public class WeightRulesTest {
	static int ok, bad;

	static void check(String what, boolean b) {
		if (b) ok++; else { bad++; System.out.println("FAIL " + what); }
	}

	static Entry e(Weight w) { return new Entry(w, false, 1.0); }

	public static void main(String[] a) throws Exception {
		check("sticky never bounces", WeightRules.bounce(new Entry(Weight.LIGHT, true, 1.0), -1) == 0);
		check("sticky stops", WeightRules.slide(new Entry(Weight.LIGHT, true, 1.0)) == 0);
		check("very light stays", WeightRules.bounce(e(Weight.VERY_LIGHT), -1) == 0);
		check("heavier bounces less", WeightRules.bounce(e(Weight.LIGHT), -1) > WeightRules.bounce(e(Weight.MEDIUM), -1)
				&& WeightRules.bounce(e(Weight.MEDIUM), -1) > WeightRules.bounce(e(Weight.HEAVY), -1)
				&& WeightRules.bounce(e(Weight.VERY_HEAVY), -1) == 0);
		check("heavier slides less", WeightRules.slide(e(Weight.MEDIUM)) > WeightRules.slide(e(Weight.HEAVY))
				&& WeightRules.slide(e(Weight.HEAVY)) > WeightRules.slide(e(Weight.VERY_HEAVY)));
		check("a soft landing stays down", WeightRules.bounce(e(Weight.LIGHT), -0.1) == 0);
		for (Weight w : Weight.values()) {          // a bounce chain dies out: each landing is slower than the last
			double v = -1.5;
			int n = 0;
			while (WeightRules.bounce(e(w), v) > 0 && n < 50) { v = -WeightRules.bounce(e(w), v); n++; }
			check(w + " bounces end (" + n + ")", n <= 3);
		}
		double y = 10, v = 0;                        // a drifting item from 10 blocks: slow, never still
		int t = 0;
		while (y > 0 && t < 2000) { v = WeightRules.driftFall(v - 0.04); y += v; v *= 0.98; t++; }
		check("10 blocks take 8 to 10 seconds (" + t / 20.0 + ")", t > 160 && t < 200);
		double f = -1.5;
		for (int i = 0; i < 12; i++) f = WeightRules.driftFall(f);
		check("thrown down slows in half a second", f >= -0.0601);
		for (int id : new int[]{1, 7, 999}) {
			double x = 0, vx = 0, max = 0;
			for (int i = 0; i < 400; i++) { vx = (vx + WeightRules.sway(id, i)) * 0.98; x += vx; max = Math.max(max, Math.abs(x)); }
			check("sway stays near the fall line (" + max + ")", max < 2.0);
			double last = WeightRules.tilt(id, 0);
			for (double i = 0.5; i < 400; i += 0.5) {
				double d = Math.abs(WeightRules.tilt(id, i) - last) % 360;
				check("tilt has no jump at " + i, Math.min(d, 360 - d) < 18);
				last = WeightRules.tilt(id, i);
			}
		}
		Set<String> keys = new HashSet<>(), families = new HashSet<>();
		int n = 0;
		for (String line : Files.readAllLines(Path.of(a[0]))) {
			if (n++ == 0 || line.isBlank()) continue;
			String[] c = line.split(",", -1);
			check("row " + n + " columns", c.length >= 5);
			check("row " + n + " twice " + c[0], keys.add(c[0]));
			if (c[0].startsWith("family:")) families.add(c[0].substring(7));
			try { Weight.valueOf(c[1].toUpperCase(Locale.ROOT)); ok++; } catch (Exception x) { check("row " + n + " weight " + c[1], false); }
			check("row " + n + " sticky", c[2].isEmpty() || c[2].equals("yes"));
		}
		for (int i = 1; i < a.length; i++) check("family without a weight: " + a[i], families.contains(a[i]));
		System.out.println(bad == 0 ? "ALL " + ok + " OK" : bad + " FAILED");
		if (bad > 0) System.exit(1);
	}
}
