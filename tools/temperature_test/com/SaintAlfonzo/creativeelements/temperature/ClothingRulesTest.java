// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import com.SaintAlfonzo.creativeelements.surface.SnowPileMath;
import com.SaintAlfonzo.creativeelements.temperature.ClothingRules.Kind;
import com.SaintAlfonzo.creativeelements.temperature.EffectRules.Feature;
import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;

/**
 * Headless checks of the phase 4 rules (plan_cold_sweat.md 2.7, 2.13, EX-11, EX-13, CS-59, SN-7 to SN-9; rows
 * temperature #8, #18, #19, blockrunner #29) against the shipped defaults. Run by tools/test_temperature.sh.
 * Test ids: CSW-H01 clothing table, H02 insulation, H03 Hearth, H04 acclimation, H05 food, H06 spicy, H07 deep
 * snow frost pieces.
 */
public final class ClothingRulesTest {

	private static int fails, oks;
	private static final TempParams P = TempParams.DEFAULTS;
	private static final EffectParams E = EffectParams.DEFAULTS;

	public static void main(String[] args) {
		clothing();
		insulation();
		thermal();
		acclimation();
		food();
		spicy();
		snowFrost();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static Kind[] all(Kind k) {
		return new Kind[] {k, k, k, k};
	}

	static double t(double world, Kind[] slots) {
		return ClothingRules.target(world, slots, 0, 0, false, P);
	}

	// CSW-H01
	static void clothing() {
		Kind[] none = all(Kind.NONE);
		near("nothing worn, hot", 82.5, t(82.5, none));
		near("plain armor changes nothing", 17.5, t(17.5, all(Kind.PLAIN)));
		near("metal in heat: 1 level cooler", 67.5, t(82.5, all(Kind.METAL)));
		near("metal in fire: no cooling", 82.5, ClothingRules.target(82.5, all(Kind.METAL), 0, 0, true, P));
		near("metal in cold: 1.5 levels colder", 10, t(32.5, all(Kind.METAL)));
		near("metal in cold: not past the freezing edge", 10, t(17.5, all(Kind.METAL)));
		near("metal already freezing: no change", 5, t(5, all(Kind.METAL)));
		near("netherite in heat: 2 levels, capped at the middle", 52.5, t(82.5, all(Kind.HARD)));
		near("netherite in heat: never past the middle", 50, t(67.5, all(Kind.HARD)));
		near("netherite in cold: 2 levels warmer", 47.5, t(17.5, all(Kind.HARD)));
		near("netherite in cold: never past the middle", 50, t(32.5, all(Kind.HARD)));
		near("leather in cold: 1 level warmer", 32.5, t(17.5, all(Kind.WARM)));
		near("leather in heat: nothing", 82.5, t(82.5, all(Kind.WARM)));
		near("half a leather set: half a level", 25, t(17.5, new Kind[] {Kind.WARM, Kind.WARM, Kind.NONE, Kind.NONE}));
		near("felsic set in burning heat: immune", 50, t(95, all(Kind.FELSIC)));
		near("felsic set in cold: as netherite", 47.5, t(17.5, all(Kind.FELSIC)));
		near("three felsic pieces in heat: as netherite only", 95 - 22.5, t(95, new Kind[] {Kind.FELSIC, Kind.FELSIC, Kind.FELSIC, Kind.NONE}));
		near("dragon set: immune both ways (hot)", 50, t(95, all(Kind.DRAGON)));
		near("dragon set: immune both ways (cold)", 50, t(5, all(Kind.DRAGON)));
		near("comfortable middle: no change", 50, t(50, all(Kind.METAL)));
		eq("cool kinds", true, Kind.METAL.cool() && Kind.HARD.cool() && Kind.FELSIC.cool() && Kind.DRAGON.cool());
		eq("warm and plain are not cool", false, Kind.WARM.cool() || Kind.PLAIN.cool());
	}

	// CSW-H02
	static void insulation() {
		near("insulation: 0.04 levels a point", 0.6, ClothingRules.insulation(1, P));
		near("insulation capped at 2 levels", 30, ClothingRules.insulation(500, P));
		near("goat fur sewn (38 cold) in cold", 17.5 + 38 * 0.04 * 15, ClothingRules.target(17.5, all(Kind.NONE), 38, 0, false, P));
		near("insulation never past the middle", 50, ClothingRules.target(40, all(Kind.NONE), 100, 0, false, P));
		near("heat insulation in heat", 82.5 - 20 * 0.6, ClothingRules.target(82.5, all(Kind.NONE), 0, 20, false, P));
		near("cold insulation does nothing in heat", 82.5, ClothingRules.target(82.5, all(Kind.NONE), 40, 0, false, P));
		near("on top of leather in cold", 32.5 + 10 * 0.6, ClothingRules.target(17.5, all(Kind.WARM), 10, 0, false, P));
	}

	// CSW-H03 (row temperature #18: Hearth, Boiler, Icebox through Cold Sweat's Warmth and Frigidness)
	static void thermal() {
		near("no source", 17.5, ClothingRules.thermal(17.5, 0, 0, P));
		near("hearth strength 5: half way", 33.75, ClothingRules.thermal(17.5, 5, 0, P));
		near("hearth strength 10: all the way", 50, ClothingRules.thermal(17.5, 10, 0, P));
		near("warmth does nothing in heat", 82.5, ClothingRules.thermal(82.5, 10, 0, P));
		near("icebox cools heat", 66.25, ClothingRules.thermal(82.5, 0, 5, P));
		near("frigidness does nothing in cold", 17.5, ClothingRules.thermal(17.5, 0, 10, P));
	}

	// CSW-H04 (CS-59)
	static void acclimation() {
		near("desert target capped at max", 10, ClothingRules.acclimationTarget(82.5, P.acclimationMax, P));
		near("snowy target capped at -max", -10, ClothingRules.acclimationTarget(17.5, P.acclimationMax, P));
		near("warm biome: half the distance", 8.75, ClothingRules.acclimationTarget(67.5, P.acclimationMax, P));
		near("comfortable: none", 0, ClothingRules.acclimationTarget(50, P.acclimationMax, P));
		near("per-entity cap", 25, ClothingRules.acclimationTarget(100, 25, P));
		double rate = P.acclimationMax / (P.acclimationDays * 1200.0);
		near("one second step", rate, ClothingRules.acclimationStep(0, 10, 1, P.acclimationMax, P));
		double a = 0;
		for (int i = 0; i < 3 * 1200; i++) a = ClothingRules.acclimationStep(a, 10, 1, P.acclimationMax, P);
		near("full in 3 in-game days", 10, a);
		near("no overshoot", 10, ClothingRules.acclimationStep(9.9999, 10, 1, P.acclimationMax, P));
		// used to heat: a hot 82.5 feels warm with the full +10 shift (edges 70, 85)
		eq("acclimated to heat: hot feels warm", Level.WARM, TempScale.levelOf(ClothingRules.felt(82.5, 10), P));
		eq("acclimated to heat: chilly sooner", Level.CHILLY, TempScale.levelOf(ClothingRules.felt(45, 10), P));
		eq("acclimated to cold: 17.5 feels chilly", Level.CHILLY, TempScale.levelOf(ClothingRules.felt(17.5, -10), P));
	}

	// CSW-H05
	static void food() {
		near("warm food in the cold: 1 level", 15, ClothingRules.foodOffset(17.5, true, false, false, P));
		near("warm food never past comfortable's top", 59.99 - 50, ClothingRules.foodOffset(50, true, false, false, P));
		near("warm food when already warm: nothing", 0, ClothingRules.foodOffset(67.5, true, false, false, P));
		near("cold food in the heat: 1 level", -15, ClothingRules.foodOffset(82.5, false, true, false, P));
		near("cold food never past comfortable's bottom", -10, ClothingRules.foodOffset(50, false, true, false, P));
		near("cold food when chilly: nothing", 0, ClothingRules.foodOffset(32.5, false, true, false, P));
		near("spicy: 2 levels, no cap", 30, ClothingRules.foodOffset(67.5, false, false, true, P));
		near("spicy clamps at 100", 5, ClothingRules.foodOffset(95, false, false, true, P));
		near("Cold Sweat body units", -10, ClothingRules.fromColdSweatBody(-20, P));
	}

	// CSW-H06
	static void spicy() {
		eq("spicy cancels hot slowness", false, EffectRules.slowness(Level.HOT, true));
		eq("hot slowness without spicy", true, EffectRules.slowness(Level.HOT, false));
		eq("spicy cancels burning no-sprint", false, EffectRules.noSprint(Level.BURNING, true));
		eq("spicy keeps freezing no-sprint (cold side)", true, EffectRules.noSprint(Level.FREEZING, true));
		eq("spicy cancels warm hunger", false, EffectRules.hungry(Level.WARM, true));
		eq("spicy keeps chilly hunger", true, EffectRules.hungry(Level.CHILLY, true));
		eq("spicy cancels mining fatigue hot", false, EffectRules.miningFatigue(Level.HOT, true));
		eq("spicy keeps heat damage", true, EffectRules.active(Level.BURNING, Feature.HEAT_DAMAGE, true));
		eq("spicy keeps burning hearts", true, EffectRules.active(Level.BURNING, Feature.BURNING_HEARTS, true));
		eq("spicy keeps the speed trade-off", true, EffectRules.active(Level.HOT, Feature.SPEED, true));
		eq("spicy cancels view sway", false, EffectRules.active(Level.HOT, Feature.VIEW_SWAY, true));
		eq("spicy cancels heat blur", false, EffectRules.active(Level.BURNING, Feature.HEAT_BLUR, true));
		eq("damage interval plain", 60, EffectRules.damageInterval(Level.BURNING, false, E, P));
		eq("damage interval spicy burning: 3x", 20, EffectRules.damageInterval(Level.BURNING, true, E, P));
		eq("damage interval spicy freezing: plain", 60, EffectRules.damageInterval(Level.FREEZING, true, E, P));
		eq("heat damage blocked in fire", true, EffectRules.heatDamageBlocked(true, false, false));
		eq("spicy heat damage stacks with fire", false, EffectRules.heatDamageBlocked(true, true, false));
		eq("fire resistance or felsic blocks", true, EffectRules.heatDamageBlocked(false, true, true));
	}

	// CSW-H07 (blockrunner #29)
	static void snowFrost() {
		eq("8 layers (depth 4): boots", 1, SnowPileMath.frostPieces(SnowPileMath.depth(8)));
		eq("16 layers (depth 8): boots, leggings", 2, SnowPileMath.frostPieces(SnowPileMath.depth(16)));
		eq("24 layers (depth 12): + chestplate", 3, SnowPileMath.frostPieces(SnowPileMath.depth(24)));
		eq("32 layers (depth 16): all four", 4, SnowPileMath.frostPieces(SnowPileMath.depth(32)));
		eq("48 layers: all four", 4, SnowPileMath.frostPieces(SnowPileMath.depth(48)));
		eq("depth 11: two", 2, SnowPileMath.frostPieces(11));
		eq("powder 1 block: boots and leggings", 2, SnowPileMath.powderPieces(1));
		eq("powder 2 blocks: all four", 4, SnowPileMath.powderPieces(2));
		eq("no powder: none", 0, SnowPileMath.powderPieces(0));
		eq("boots only, 1 needed", true, SnowPileMath.frostProtected(new boolean[] {true, false, false, false}, 1));
		eq("boots only, 2 needed", false, SnowPileMath.frostProtected(new boolean[] {true, false, false, false}, 2));
		eq("helmet only, 1 needed (counts from the feet)", false, SnowPileMath.frostProtected(new boolean[] {false, false, false, true}, 1));
		eq("full set, 4 needed", true, SnowPileMath.frostProtected(new boolean[] {true, true, true, true}, 4));
	}

	static void eq(String what, Object want, Object got) {
		if (want.equals(got)) oks++;
		else fail(what + ": expected " + want + ", got " + got);
	}

	static void near(String what, double want, double got) {
		if (Math.abs(want - got) < 1e-6) oks++;
		else fail(what + ": expected " + want + ", got " + got);
	}

	static void fail(String msg) {
		fails++;
		System.out.println("FAIL " + msg);
	}
}
