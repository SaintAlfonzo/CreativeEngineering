// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.farm;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

/** How a cow's milk comes back (Creative Delight farm/CowMilk; plan_1.4.0_build.md B136), run by tools/test_cow_milk.sh. */
public final class CowMilkTest {
	private static int fails, checks;

	private static void eq(int got, int want, String what) {
		checks++;
		if (got == want) return;
		fails++;
		System.out.println("FAIL " + what + ": " + got + ", expected " + want);
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		eq(CowMilk.filled(0, 20, 4, 1500), 4, "4 mB in a second");
		eq(CowMilk.filled(0, 5, 4, 1500), 1, "part of a second counts");
		eq(CowMilk.filled(0, 4980, 4, 1500), 996, "no bucket after 249 s");
		eq(CowMilk.filled(0, 5000, 4, 1500), 1000, "a bucket after 250 s");
		eq(CowMilk.filled(500, 5000, 4, 1500), 1500, "full after a bucket was taken 250 s ago");
		eq(CowMilk.filled(500, 24000L * 365 * 100, 4, 1500), 1500, "a hundred years in an unloaded chunk: full, no overflow");
		eq(CowMilk.filled(700, -50, 4, 1500), 700, "the clock set back takes nothing");
		eq(CowMilk.filled(1500, 0, 4, 1200), 1200, "a smaller capacity in the config");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
