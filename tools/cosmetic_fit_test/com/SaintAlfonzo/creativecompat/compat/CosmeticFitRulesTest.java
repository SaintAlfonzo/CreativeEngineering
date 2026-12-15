// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;

/** Offline checks of CosmeticFitRules; run by tools/test_cosmetic_fit.sh. */
public final class CosmeticFitRulesTest {

	private static int run, failed;

	private static void check(String what, Object got, Object want) {
		run++;
		boolean ok = got.equals(want);
		if (!ok) failed++;
		System.out.println((ok ? "ok   " : "FAIL ") + what + (ok ? "" : ": got " + got + ", want " + want));
	}

	/** Places the types fit, top first: H C L F. */
	private static String places(String... types) {
		StringBuilder s = new StringBuilder();
		for (int i = 3; i >= 0; i--) if (CosmeticFitRules.fits(List.of(types), i)) s.append("FLCH".charAt(i));
		return s.toString();
	}

	private static int place(String taken, String... types) {
		boolean[] t = new boolean[4];
		for (int i = 0; i < 4; i++) t[i] = taken.indexOf("FLCH".charAt(i)) >= 0;
		return CosmeticFitRules.place(List.of(types), t);
	}

	public static void main(String[] args) {
		check("a hat", places("head"), "H");
		check("a mask", places("eyes"), "H");
		check("a pipe", places("mouth"), "H");
		check("a scarf, head and necklace", places("head", "necklace"), "HC");
		check("a lantern on a stick", places("body"), "C");
		check("a belt item", places("belt"), "L");
		check("a feet item", places("feet"), "F");
		check("Botania's any-slot cosmetics", places("curio"), "HC");
		check("a mask that fits any slot", places("curio", "eyes"), "HC");
		check("a ring", places("ring"), "");
		check("a charm", places("charm"), "");
		check("no Curios type", places(), "");
		check("stand: scarf, empty stand", place("", "head", "necklace"), 3);
		check("stand: scarf under a helmet", place("H", "head", "necklace"), 2);
		check("stand: scarf, both taken, swaps the head", place("HC", "head", "necklace"), 3);
		check("stand: hat over a helmet swaps it", place("H", "head"), 3);
		check("stand: lantern, empty stand", place("", "body"), 2);
		check("stand: a ring has no place", place("", "ring"), -1);
		System.out.println(failed == 0 ? "ALL " + run + " OK" : failed + " FAILED");
	}
}
