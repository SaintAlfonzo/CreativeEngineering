// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

/**
 * Headless checks of the phase 5 rules (plan_cold_sweat.md 2.9 to 2.11, 3.9 CSD-2; rows temperature #10 to #16, #36)
 * against the shipped defaults. Run by tools/test_temperature.sh. Test ids: CSW-H08 water by biome and season, H09
 * sources (falloff, walls, under water, skips, caps), H10 fluids and lava, H11 wetness and drying, H12 waterskins and
 * cauldrons, H13 soul fire, H14 keg steps and speed.
 */
public final class HeatRulesTest {

	private static int fails, oks;
	private static final TempParams P = TempParams.DEFAULTS;
	private static final HeatParams H = HeatParams.DEFAULTS;

	public static void main(String[] args) {
		water();
		sources();
		fluids();
		wetness();
		skins();
		soul();
		kegs();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	// CSW-H08: the 2.10 table
	static void water() {
		near("arid/desert (hot) -> warm", 67.5, HeatRules.water(P.arid, false, P, H));
		near("tropical dry season (warm) -> comfortable", 50, HeatRules.water(P.tropical[0], false, P, H));
		near("tropical wet season (hot) -> warm", 67.5, HeatRules.water(P.tropical[3], false, P, H));
		near("temperate spring (comfortable) -> chilly", 32.5, HeatRules.water(P.temperate[0], false, P, H));
		near("temperate summer (warm) -> comfortable", 50, HeatRules.water(P.temperate[3], false, P, H));
		near("temperate winter (chilly) -> cold", 17.5, HeatRules.water(P.temperate[9], false, P, H));
		near("cold biome (chilly) -> cold", 17.5, HeatRules.water(P.cold[1], false, P, H));
		near("frozen (cold) -> freezing", 5, HeatRules.water(P.frozen, false, P, H));
		near("extreme cold stays freezing", 5, HeatRules.water(P.extremeCold, false, P, H));
		near("warm ocean in temperate spring -> warm", 67.5, HeatRules.water(P.temperate[0], true, P, H));
		near("Nether water capped at warm", 67.5, HeatRules.water(P.nether, false, P, H));
		near("lava kelvin -> burning", 100, HeatRules.fromKelvin(1300, P));
		near("0 C -> 25", 25, HeatRules.fromKelvin(273, P) + 0.15 * 100 / 80);
	}

	// CSW-H09
	static void sources() {
		near("falloff beside", 1, HeatRules.falloff(0, H));
		near("falloff at reach+1 is 0", 0, HeatRules.falloff(6, H));
		near("one wall halves", HeatRules.falloff(2, H) * 0.5, HeatRules.weight(2, 1, false, H));
		near("under water: 3x, walls ignored", HeatRules.falloff(3, H) * 3, HeatRules.weight(3, 2, true, H));
		double[] t = {82.5}, w = {HeatRules.weight(1, 0, false, H)};
		double up = HeatRules.applySources(32.5, t, w, 1, false, false, P, H);
		near("campfire 1 block away in chilly", 32.5 + 50 * (5.0 / 6) * 0.5, up);
		near("nothing in the End", 32.5, HeatRules.applySources(32.5, t, w, 1, false, true, P, H));
		near("no heat in the Nether", 82.5, HeatRules.applySources(82.5, new double[] {100}, new double[] {1}, 1, true, false, P, H));
		near("cold source in a cold place skipped", 17.5, HeatRules.applySources(17.5, new double[] {5}, new double[] {1}, 1, false, false, P, H));
		near("packed ice never warms a freezing peak (temperature #47)", 0, HeatRules.applySources(0, new double[] {17.5}, new double[] {1}, 1, false, false, P, H));
		near("ice still cools a warm room past it", 25, HeatRules.applySources(67.5, new double[] {25}, new double[] {2}, 1, false, false, P, H));
		double[] many = new double[20], ws = new double[20];
		java.util.Arrays.fill(many, 100);
		java.util.Arrays.fill(ws, 1);
		near("heat never past the warmest source", 100, HeatRules.applySources(50, many, ws, 20, false, false, P, H));
		near("two fires capped at 90", 90, HeatRules.applySources(50, new double[] {90, 90}, new double[] {1, 1}, 2, false, false, P, H));
		near("ice cools a warm room", 67.5 - (67.5 - 25) * 0.5, HeatRules.applySources(67.5, new double[] {25}, new double[] {1}, 1, false, false, P, H));
		near("soul in the Nether cools to warm at most", 82.5 - 15 * 0.5, HeatRules.applySources(82.5, new double[] {67.5}, new double[] {1}, 1, true, false, P, H));
		eq("End never scanned", false, HeatRules.worthScanning(50, false, true, 100, 0, P, H));
		eq("overworld scanned", true, HeatRules.worthScanning(50, false, false, 100, 0, P, H));
	}

	// CSW-H10
	static void fluids() {
		near("half in water: halfway", 41.25, HeatRules.inFluid(50, 32.5, 0.5));
		near("under water: water", 32.5, HeatRules.inFluid(50, 32.5, 1));
		near("lava at once: hot", 75, HeatRules.lavaBody(50, 1, P, H));
		near("lava after 1 s: burning", 90, HeatRules.lavaBody(50, 20, P, H));
		near("lava never cools", 95, HeatRules.lavaBody(95, 20, P, H));
	}

	// CSW-H11
	static void wetness() {
		near("dry player unchanged", 50, HeatRules.wet(50, 0, 17.5, H));
		near("soaked: half way to the water", 50 - 32.5 * 0.5, HeatRules.wet(50, 1, 17.5, H));
		near("End never dries", 0, HeatRules.dryPerSecond(50, false, true, H));
		near("comfortable: 180 s", 1.0 / 180, HeatRules.dryPerSecond(50, false, false, H));
		near("Nether twice as fast", 2.0 / 180, HeatRules.dryPerSecond(50, true, false, H));
		eq("hotter dries faster", true, HeatRules.dryPerSecond(90, false, false, H) > HeatRules.dryPerSecond(20, false, false, H));
		near("rain soaks a step", 0.05, HeatRules.rain(0, H));
		near("rain caps at rainMax", 0.5, HeatRules.rain(0.48, H));
		near("rain never dries a soaked player", 1, HeatRules.rain(1, H));
		near("mixed water by amount", 25, HeatRules.mixWater(0.5, 20, 0.5, 30));
	}

	// CSW-H12
	static void skins() {
		near("neutral skin is chilly", 32.5, HeatRules.skinWater(0, false, H));
		near("marked 50 stays comfortable", 50, HeatRules.skinWater(0, true, H));
		near("hot skin", 90, HeatRules.skinWater(40, true, H));
		near("round trip", 17.5, HeatRules.skinWater(HeatRules.skinColdSweat(17.5), true, H));
		near("drink cold water: at most 20 down", 30, HeatRules.drink(50, 5, false, P, H));
		near("drink close water: to it", 45, HeatRules.drink(50, 45, false, P, H));
		near("Nether: a cold drink stops at hot", 75, HeatRules.drink(85, 5, true, P, H));
		near("Nether: no help when already below hot", 70, HeatRules.drink(70, 5, true, P, H));
		near("Nether: a warm drink does nothing", 85, HeatRules.drink(85, 100, true, P, H));
		near("held skin pulls", 50 + (10 - 50) * 0.1, HeatRules.held(50, new double[] {10}, 1, H));
		near("held skins capped", 50 + (10 - 50) * 0.2, HeatRules.held(50, new double[] {10, 10, 10}, 3, H));
		near("cauldron: bucket into 1 level", (60 + 30 * 2) / 3.0, HeatRules.mix(60, 1, 30, 2));
		near("cauldron: into empty", 30, HeatRules.mix(99, 0, 30, 1));
	}

	// CSW-H13
	static void soul() {
		near("soul fire cools burning by a step", 80, HeatRules.soulCool(95, 15, H));
		near("soul fire stops at warm", 67.5, HeatRules.soulCool(70, 15, H));
		near("soul fire never cools below warm", 50, HeatRules.soulCool(50, 15, H));
	}

	// CSW-H14
	static void kegs() {
		eq("freezing -> 1", 1, HeatRules.kegStep(5, P));
		eq("cold -> 1", 1, HeatRules.kegStep(20, P));
		eq("chilly -> 2", 2, HeatRules.kegStep(30, P));
		eq("comfortable -> 3", 3, HeatRules.kegStep(50, P));
		eq("warm -> 4", 4, HeatRules.kegStep(65, P));
		eq("hot -> 5", 5, HeatRules.kegStep(80, P));
		eq("burning -> 5", 5, HeatRules.kegStep(99, P));
		near("speed at comfortable's middle", 1.0, HeatRules.kegSpeed(50, P, H));
		near("speed at comfortable's cold edge", 0.75, HeatRules.kegSpeed(40, P, H));
		eq("warmer in a step is faster", true, HeatRules.kegSpeed(74, P, H) > HeatRules.kegSpeed(61, P, H));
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
