// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import java.util.EnumSet;
import java.util.Set;

/** Headless checks of the click order of a cat (mod-integration #6, D9 and D10), run by tools/test_pets.sh. */
public class ClickModesTest {

	private static int fails, checks;

	private static void check(String what, Object expected, Object got) {
		checks++;
		boolean ok = expected.equals(got);
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what + (ok ? "" : ": expected " + expected + ", got " + got));
	}

	/** The modes of four clicks from {@code from} on a cat that takes only {@code allowed}. */
	private static String clicks(ClickModes from, Set<ClickModes> allowed) {
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < 4; i++) {
			from = ClickModes.next(from, allowed::contains);
			out.append(i == 0 ? "" : " ").append(from);
		}
		return out.toString();
	}

	public static void main(String[] args) {
		Set<ClickModes> all = EnumSet.allOf(ClickModes.class);
		Set<ClickModes> noBed = EnumSet.of(ClickModes.SIT, ClickModes.FOLLOW);
		check("with a bed", "FOLLOW WANDER GUARD SIT", clicks(ClickModes.SIT, all));
		check("without a bed", "FOLLOW SIT FOLLOW SIT", clicks(ClickModes.SIT, noBed));
		check("bed lost while wandering", "SIT FOLLOW SIT FOLLOW", clicks(ClickModes.WANDER, noBed));
		check("bed lost while guarding", "SIT FOLLOW SIT FOLLOW", clicks(ClickModes.GUARD, noBed));
		check("one mode refused", "FOLLOW GUARD SIT FOLLOW",
				clicks(ClickModes.SIT, EnumSet.of(ClickModes.SIT, ClickModes.FOLLOW, ClickModes.GUARD)));
		check("everything refused still ends", "FOLLOW SIT FOLLOW SIT", clicks(ClickModes.SIT, EnumSet.noneOf(ClickModes.class)));
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
