// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

/** Offline checks of RestRule: how long an item reuses its last check, and that the checks of a pile spread out. */
public final class RestRuleTest {

	private static int run, failed;

	private static void check(String what, boolean ok) {
		run++;
		if (!ok) {
			failed++;
			System.out.println("FAIL " + what);
		}
	}

	public static void main(String[] args) {
		for (int wait : new int[] { 1, 2, 4, 10, 20 }) {
			for (int id = 0; id < 50; id++) {
				int at = Integer.MIN_VALUE / 2, checks = 0, longest = 0, first = -1;
				for (int now = 1; now <= 200; now++) {
					if (RestRule.stillFree(true, false, at, now, id, wait)) continue;
					if (first < 0) first = now;
					else longest = Math.max(longest, now - at);
					at = now;
					checks++;
				}
				check("a new item checks on its first tick, wait " + wait, first == 1);
				check("never waits longer than " + wait + ", waited " + longest, longest <= wait);
				check("about one check per " + wait + " ticks: " + checks, checks >= 200 / wait && checks <= 200 / wait + 1);
			}
			int[] perTick = new int[wait];
			for (int id = 0; id < 1000; id++) for (int t = 0; t < wait; t++) if (!RestRule.fresh(99, 100 + t, id, wait) && t < wait - 1) perTick[t]++;
			for (int t = 0; t < wait - 1; t++) check("spread over ticks, wait " + wait, Math.abs(perTick[t] - 1000 / wait) <= 1);
		}
		check("a moved item checks at once", !RestRule.stillFree(true, true, 100, 101, 0, 4));
		check("a stuck item checks every tick", !RestRule.stillFree(false, false, 100, 101, 0, 4));
		check("a free resting item waits", RestRule.stillFree(true, false, 100, 101, 0, 4));
		check("a check from the future does not count", !RestRule.fresh(200, 101, 0, 4));
		check("wait 1 checks every tick", !RestRule.fresh(100, 100, 0, 1));
		System.out.println("RestRule: " + run + " checks, " + failed + " failed");
		if (failed > 0) System.exit(1);
	}
}
