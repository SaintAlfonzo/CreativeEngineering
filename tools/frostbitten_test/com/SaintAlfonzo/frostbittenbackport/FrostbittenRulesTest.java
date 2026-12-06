// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

/**
 * Headless checks of Frostbitten Backport's pure rules ({@link FrostbittenRules}; rows temperature #20, #29, #30;
 * values from Minecraft 26.4-rc-1). Run by tools/test_frostbitten.sh.
 */
public final class FrostbittenRulesTest {
	private static int fails, checks;

	private static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	public static void main(String[] args) {
		// ice ball damage: speed x 1.3 rounded up
		check(FrostbittenRules.iceBallDamage(1.5) == 2, "player throw (1.5) deals 2");
		check(FrostbittenRules.iceBallDamage(1.6) == 3, "Frostbitten throw (1.6) deals 3");
		check(FrostbittenRules.iceBallDamage(0.0) == 0, "a resting ball deals 0");
		check(FrostbittenRules.iceBallDamage(0.1) == 1, "a slow ball still deals 1");

		// throw intervals by difficulty (ticks)
		check(FrostbittenRules.throwIntervalMin(1) == 60 && FrostbittenRules.throwIntervalMax(1) == 60, "easy 3 s");
		check(FrostbittenRules.throwIntervalMin(2) == 20 && FrostbittenRules.throwIntervalMax(2) == 40, "normal 1-2 s");
		check(FrostbittenRules.throwIntervalMin(3) == 15 && FrostbittenRules.throwIntervalMax(3) == 30, "hard 0.75-1.5 s");
		check(FrostbittenRules.throwIntervalMin(0) == 20 && FrostbittenRules.throwIntervalMax(0) == 40, "peaceful as normal");
		check(FrostbittenRules.throwSpread(3) == 2.0F && FrostbittenRules.throwSpread(1) == 10.0F, "spread 14 - 4 x difficulty");
		check(FrostbittenRules.nextThrowDelay(16.0, 20, 40) == 40 && FrostbittenRules.nextThrowDelay(0.0, 20, 40) == 20,
				"far throws wait longest");

		// throw or melee
		check(!FrostbittenRules.throwMode(false, true, 100, false, false, false), "no ice ball: melee");
		check(!FrostbittenRules.throwMode(true, false, 100, false, false, false), "no target: nothing");
		check(!FrostbittenRules.throwMode(true, true, 16.5 * 16.5, false, false, false), "past 16 blocks: no throw");
		check(FrostbittenRules.throwMode(true, true, 6 * 6, false, false, false), "6 blocks: throws");
		check(!FrostbittenRules.throwMode(true, true, 4 * 4, false, false, false), "4 blocks, not yet throwing: walks in");
		check(FrostbittenRules.throwMode(true, true, 4 * 4, true, false, false), "4 blocks while throwing: keeps throwing");
		check(!FrostbittenRules.throwMode(true, true, 2 * 2, true, true, true), "in melee reach: hits");
		check(FrostbittenRules.throwMode(true, true, 2 * 2, false, false, true), "close but cannot reach: throws");

		// powder snow conversion timer: 140 ticks, then 300
		FrostbittenRules.FreezeTimer t = new FrostbittenRules.FreezeTimer();
		int started = -1, converted = -1;
		for (int tick = 1; tick <= 600 && converted < 0; tick++) {
			FrostbittenRules.FreezeTimer.Step s = t.tick(true);
			if (s == FrostbittenRules.FreezeTimer.Step.STARTED) started = tick;
			if (s == FrostbittenRules.FreezeTimer.Step.CONVERT) converted = tick;
		}
		check(started == 140, "conversion starts after 140 ticks (" + started + ")");
		check(converted == 441, "converts 301 ticks later (" + converted + ")");
		FrostbittenRules.FreezeTimer u = new FrostbittenRules.FreezeTimer();
		for (int k = 0; k < 200; k++) u.tick(true);
		check(u.converting(), "converting after 200 ticks in snow");
		check(u.tick(false) == FrostbittenRules.FreezeTimer.Step.STOPPED && !u.converting(), "leaving the snow stops it");
		int again = -1;
		for (int k = 1; k <= 200 && again < 0; k++) if (u.tick(true) == FrostbittenRules.FreezeTimer.Step.STARTED) again = k;
		check(again == 141, "the count restarts from scratch (" + again + ")");

		// Freezing effect hold: net +1 a tick up to fully frozen, never thaws
		int frozen = 0, req = 140;
		for (int k = 0; k < 100; k++) frozen = Math.max(0, FrostbittenRules.freezingHold(frozen, req, false) - 2);
		check(frozen == 100, "out of snow: +1 a tick (" + frozen + ")");
		for (int k = 0; k < 100; k++) frozen = Math.max(0, FrostbittenRules.freezingHold(frozen, req, false) - 2);
		check(frozen == req, "holds at fully frozen (" + frozen + ")");
		int snow = 0;
		for (int k = 0; k < 10; k++) snow = Math.min(req, FrostbittenRules.freezingHold(snow, req, true) + 1);
		check(snow == 20, "in powder snow: +2 a tick (" + snow + ")");

		check(FrostbittenRules.POTION_TICKS == 900 && FrostbittenRules.LONG_POTION_TICKS == 1800, "potions 45 s and 90 s");
		check(FrostbittenRules.ICICLE_DURABILITY == 4, "icicle has 4 uses");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
