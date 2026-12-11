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
		// Parched (creative-split #7): 26.4's numbers
		check(FrostbittenRules.PARCHED_MAX_HEALTH == 16.0, "parched has 16 health");
		check(FrostbittenRules.parchedAttackInterval(true) == 50 && FrostbittenRules.parchedAttackInterval(false) == 70,
				"parched shoots every 50 ticks on hard, 70 otherwise");
		check(FrostbittenRules.PARCHED_WEAKNESS_TICKS == 600, "parched arrows give 30 s of Weakness");

		// Part B (FBB-H02): icicle base share, WTHIT stages, segment kinds, clusters, crevasse thick spots
		int shown = 0, n = 30000;
		for (int k = 0; k < n; k++) if (FrostbittenRules.baseShown(4, 4, 0.6667, k * 7919L + 13)) shown++;
		check(Math.abs(shown / (double) n - 0.6667) < 0.02, "base on about 2/3 of length 4 columns (" + shown + ")");
		check(!FrostbittenRules.baseShown(3, 4, 1.0, 5L), "no base below length 4");
		check(FrostbittenRules.baseShown(1, 1, 1.0, 5L), "26.4 settings: every column");
		check(!FrostbittenRules.baseShown(9, 4, 0.0, 5L), "share 0: never");
		check(FrostbittenRules.baseShown(4, 4, 0.5, 42L) == FrostbittenRules.baseShown(7, 4, 0.5, 42L), "a column keeps its answer as it grows");
		check(FrostbittenRules.icicleStageName(1, true).equals("icicle") && FrostbittenRules.icicleStageName(2, false).equals("icicle"),
				"stage 1-2: icicle");
		check(FrostbittenRules.icicleStageName(3, true).equals("thin") && FrostbittenRules.icicleStageName(5, false).equals("thick"),
				"stage 3+: thin or thick");
		check(FrostbittenRules.segmentFromTip(0, 1) == 0, "length 1: tip");
		check(FrostbittenRules.segmentFromTip(1, 2) == 1, "length 2: frustum over the tip");
		check(FrostbittenRules.segmentFromTip(2, 3) == 3, "length 3: base at the support");
		check(FrostbittenRules.segmentFromTip(2, 5) == 2 && FrostbittenRules.segmentFromTip(4, 5) == 3, "length 5: middles, then base");
		check(FrostbittenRules.clusterLength(5, 0, 6, 0, 10) == 5, "cluster center: full height");
		check(FrostbittenRules.clusterLength(5, 6, 6, -1, 10) == 1, "cluster rim: at least 1");
		check(FrostbittenRules.clusterLength(5, 0, 6, 1, 3) == 3, "never longer than the room");
		check(Math.abs(FrostbittenRules.clusterChance(0.5, 0, 6, 3, 0.1) - 0.5) < 1e-9, "inside: full density");
		check(Math.abs(FrostbittenRules.clusterChance(0.5, 6, 6, 3, 0.1) - 0.05) < 1e-9, "rim: 0.1 x density");
		check(FrostbittenRules.thickSpotLayers(true, 40, 30, 0.4, 0.1, 2) == 2, "large crevasse edge: thick");
		check(FrostbittenRules.thickSpotLayers(false, 40, 30, 0.4, 0.1, 2) == 0, "inner column: single lid");
		check(FrostbittenRules.thickSpotLayers(true, 20, 30, 0.4, 0.1, 2) == 0, "small crevasse: single lid");
		check(FrostbittenRules.thickSpotLayers(true, 40, 30, 0.4, 0.5, 2) == 0, "roll over the chance: single lid");
		// CS-92 (FBB-H02): crevasse air gap, flat water 0 to 3 under the lids
		check(FrostbittenRules.crevasseGapFill(60, 60, 0, 3) == 59, "gap 0: water right under the lid");
		check(FrostbittenRules.crevasseGapFill(60, 60, 3, 3) == 56, "gap 3: three blocks of air");
		check(FrostbittenRules.crevasseGapFill(60, 62, 3, 3) == 58, "lids 2 apart: gap shrunk to 1, highest lid 3 above air");
		check(FrostbittenRules.crevasseGapFill(60, 65, 2, 3) == 59, "lids 5 apart: gap 0, never water over the lowest lid");
		check(FrostbittenRules.ICICLE_MAX_GROWTH == 4 && FrostbittenRules.BRITTLE_ICE_DELAY == 24, "26.4 growth cap 4, brittle ice 24 ticks");
		// creative-split #8 (FBB-H03): large icicle profile and ice cave bands, 26.4-rc-1 values
		check((int) FrostbittenRules.speleothemHeight(8, 8, 1.0, 0.5) == 0, "large icicle: nothing at the rim");
		check((int) FrostbittenRules.speleothemHeight(0, 8, 1.0, 0.5) == 24, "large icicle: radius 8, scale 1 -> 24 at the axis");
		check((int) FrostbittenRules.speleothemHeight(4, 8, 1.0, 0.5) == 6, "large icicle: half way out -> 6");
		check((int) FrostbittenRules.speleothemHeight(0, 8, 2.0, 0.5) == 48, "large icicle: scale doubles the height");
		check(FrostbittenRules.speleothemHeight(0, 8, 1.0, 0.5) == FrostbittenRules.speleothemHeight(0.4, 8, 1.0, 0.5),
				"large icicle: flat top inside the bluntness");
		check(FrostbittenRules.iceBand(-0.55) == 1 && FrostbittenRules.iceBand(0.0) == 2 && FrostbittenRules.iceBand(0.25) == 1,
				"bands: calcite, packed ice, calcite");
		check(FrostbittenRules.iceBand(0.4) == 2 && FrostbittenRules.iceBand(0.6) == 1, "bands: packed ice, calcite");
		check(FrostbittenRules.iceBand(-0.7) == 0 && FrostbittenRules.iceBand(0.8) == 0, "outside -0.6 to 0.7: stone stays");
		check(FrostbittenRules.iceBand(-0.5) == 1 && FrostbittenRules.iceBand(0.5) == 2, "edges: first band wins");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}
}
