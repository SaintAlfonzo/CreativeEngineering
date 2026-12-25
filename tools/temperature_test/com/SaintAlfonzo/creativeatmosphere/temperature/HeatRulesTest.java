// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * Headless checks of the phase 5 rules (plan_cold_sweat.md 2.9 to 2.11, 3.9 CSD-2; rows temperature #10 to #16, #36)
 * against the shipped defaults. Run by tools/test_temperature.sh. Test ids: CSW-H08 water by biome and season, H09
 * sources (falloff, walls, under water, skips, caps), H10 fluids and lava, H11 wetness and drying, H12 waterskins and
 * cauldrons, H13 soul fire, H14 keg steps and speed,
 * H65 one source beside a keg or wine rack.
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
		magma();
		blast();
		skins();
		soul();
		kegs();
		kegBeside();
		walledDrying();
		machines();
		heatedWater();
		supercooled();
		projectiles();
		gauge();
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
		near("soaked: keeps the water's whole pull (temperature #142)", 17.5, HeatRules.wet(50, 1, 17.5, H));
		near("half wet: half of it", 50 - 32.5 * 0.5, HeatRules.wet(50, 0.5, 17.5, H));
		near("End never dries", 0, HeatRules.dryPerSecond(50, false, true, H));
		near("comfortable: 180 s", 1.0 / 180, HeatRules.dryPerSecond(50, false, false, H));
		near("Nether twice as fast", 2.0 / 180, HeatRules.dryPerSecond(50, true, false, H));
		eq("hotter dries faster", true, HeatRules.dryPerSecond(90, false, false, H) > HeatRules.dryPerSecond(20, false, false, H));
		near("rain: a quarter first (CA-5)", 0.25, HeatRules.rain(0, H));
		double rained = HeatRules.rain(0, H);
		for (int i = 0; i < 90; i++) rained = HeatRules.rain(rained, H);
		near("rain: half way to a half after 90 s", 0.375, rained);
		for (int i = 0; i < 91; i++) rained = HeatRules.rain(rained, H);
		near("rain: a half after 180 s, no more", 0.5, rained);
		near("ankle deep", 0.25, HeatRules.depth(0.2, false, H));
		near("one block deep", 0.5, HeatRules.depth(0.889, false, H));
		near("deep, eyes above", 0.5, HeatRules.depth(1.5, false, H));
		near("eyes under", 1, HeatRules.depth(1.7, true, H));
		near("no water", 0, HeatRules.depth(0, false, H));
		near("rain caps at rainMax", 0.5, HeatRules.rain(0.4999, H));
		near("rain never dries a soaked player", 1, HeatRules.rain(1, H));
		near("mixed water by amount", 25, HeatRules.mixWater(0.5, 20, 0.5, 30));
	}

	// CSW-H61: magma air, contact, heated floors (CA-2; rows temperature #120, #134, #146, #158)
	static void magma() {
		near("beside magma: hot", 82.5, HeatRules.magmaAir(1, P, H));
		eq("one further: still warm, at its hot edge", true, HeatRules.magmaAir(2, P, H) < 75 && HeatRules.magmaAir(2, P, H) > 74.9);
		eq("third and fourth fall", true, HeatRules.magmaAir(3, P, H) > HeatRules.magmaAir(4, P, H));
		near("fifth: warm's low edge", 60, HeatRules.magmaAir(5, P, H));
		eq("sixth: nothing", true, Double.isNaN(HeatRules.magmaAir(6, P, H)));
		near("touching: burning", 95, HeatRules.magmaTouch(false, P));
		near("sneaking: hot", 82.5, HeatRules.magmaTouch(true, P));
		// magma at 0,0,0; a wall plane at x = 2
		HeatRules.WaterGrid open = grid(false), walled = grid(true);
		eq("on it: 1", 1, HeatRules.magmaSteps(open, 0, 1, 0, 5));
		eq("diagonal: 2", 2, HeatRules.magmaSteps(open, 1, 1, 0, 5));
		eq("five away: 5", 5, HeatRules.magmaSteps(open, 5, 0, 0, 5));
		eq("six away: 0", 0, HeatRules.magmaSteps(open, 6, 0, 0, 5));
		eq("behind a wall: 0", 0, HeatRules.magmaSteps(walled, 3, 0, 0, 5));
		// floors: solid ground over magma at y 0
		HeatRules.WaterGrid ground = new HeatRules.WaterGrid() {
			public boolean water(int x, int y, int z) { return false; }
			public boolean magma(int x, int y, int z) { return y == 0; }
			public boolean lava(int x, int y, int z) { return false; }
			public boolean solid(int x, int y, int z) { return y >= 0 && y <= 4 && x == 0; }
		};
		eq("floor on magma: 0 between", 0, HeatRules.floorGap(ground, 0, 1, 0, 2));
		eq("two between", 2, HeatRules.floorGap(ground, 0, 3, 0, 2));
		eq("three between: none", -1, HeatRules.floorGap(ground, 0, 4, 0, 2));
		eq("magma itself is no floor", -1, HeatRules.floorGap(ground, 0, 0, 0, 2));
		eq("air is no floor", -1, HeatRules.floorGap(ground, 1, 1, 0, 2));
		near("hot floor", 82.5, HeatRules.floorTemp(0, P));
		near("warm floor", 67.5, HeatRules.floorTemp(1, P));
		near("comfortable floor", 50, HeatRules.floorTemp(2, P));
		near("heat never cools", 90, HeatRules.atLeast(90, 82.5));
		near("no heat, no change", 20, HeatRules.atLeast(20, Double.NaN));
	}

	private static HeatRules.WaterGrid grid(boolean wall) {
		return new HeatRules.WaterGrid() {
			public boolean water(int x, int y, int z) { return false; }
			public boolean magma(int x, int y, int z) { return x == 0 && y == 0 && z == 0; }
			public boolean lava(int x, int y, int z) { return false; }
			public boolean solid(int x, int y, int z) { return wall && x == 2; }
		};
	}

	// CSW-H62: a Bloviator's blast (row temperature #143)
	static void blast() {
		double b = 59;
		int t = 0;
		while (b >= P.edges[2]) { b = HeatRules.blast(b, P); t++; }
		eq("comfortable to chilly in about a second", true, t >= 18 && t <= 21);
		t = 0;
		while (b >= P.edges[0]) { b = HeatRules.blast(b, P); t++; }
		eq("chilly and cold take about four seconds", true, t >= 76 && t <= 82);
		t = 0;
		while (b > 0) { b = HeatRules.blast(b, P); t++; }
		eq("freezing's top to bottom in about ten seconds", true, t >= 190 && t <= 201);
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

	private static double keg(double base, double temp, double dist, int walls) {
		return HeatRules.kegHeat(base, new double[] {temp}, new double[] {HeatRules.weight(dist, walls, false, H)}, 1, false, false, P, H);
	}

	// CSW-H65: beside a keg or wine rack one source is warm or chilly at any comfortable base, and two are warm at any
	// chilly one (VB-76, AL-41, alcohol/pack #2); other climates keep the plain pull
	private static double pull(double base, double temp) {
		return HeatRules.applySources(base, new double[] {temp}, new double[] {HeatRules.weight(1, 0, false, H)}, 1, false, false, P, H);
	}

	private static double two(double base, double temp, double dist) {
		double w = HeatRules.weight(dist, 0, false, H);
		return HeatRules.kegHeat(base, new double[] {temp, temp}, new double[] {w, w}, 2, false, false, P, H);
	}

	static void kegBeside() {
		for (double b = 40; b < 60; b += 0.5) {
			eq("furnace or magma (75) at " + b, 4, HeatRules.kegStep(keg(b, 75, 1, 0), P));
			eq("bonfire (82.5) at " + b, 4, HeatRules.kegStep(keg(b, 82.5, 1, 0), P));
			eq("packed ice at " + b, 2, HeatRules.kegStep(keg(b, 17.5, 1, 0), P));
			eq("ice (25) at " + b, 2, HeatRules.kegStep(keg(b, 25, 1, 0), P));
			eq("no source at " + b, 3, HeatRules.kegStep(HeatRules.kegHeat(b, new double[0], new double[0], 0, false, false, P, H), P));
		}
		for (double b = 25; b < 40; b += 0.5) {
			near("chilly place, one furnace or magma (75): the plain pull at " + b, pull(b, 75), keg(b, 75, 1, 0));
			eq("chilly place, one furnace or magma (75): not warm at " + b, true, HeatRules.kegStep(keg(b, 75, 1, 0), P) < 4);
			eq("chilly place, two furnaces at " + b, 4, HeatRules.kegStep(two(b, 75, 1), P));
			eq("chilly place, two soul fires (67.5) at the corners at " + b, 4, HeatRules.kegStep(two(b, 67.5, Math.sqrt(3)), P));
		}
		for (double b = 0; b < 25; b += 0.5) near("cold or freezing place keeps the pull at " + b,
				HeatRules.applySources(b, new double[] {75}, new double[] {HeatRules.weight(1, 0, false, H)}, 1, false, false, P, H), keg(b, 75, 1, 0));
		eq("cold place (20): not warm", true, HeatRules.kegStep(keg(20, 75, 1, 0), P) < 4);
		eq("chilly place, furnace two blocks away: the plain pull", 3, HeatRules.kegStep(keg(35, 75, 2, 0), P));
		eq("chilly place, furnace behind a wall: the plain pull", 2, HeatRules.kegStep(keg(28, 75, 1, 1), P));
		near("a stronger pull is kept", 50 + 32.5 * 0.5 * 5 / 6, keg(50, 82.5, 1, 0));
		eq("two blocks away: the plain pull", 3, HeatRules.kegStep(keg(42, 75, 2, 0), P));
		eq("behind a wall: the plain pull", 3, HeatRules.kegStep(keg(50, 75, 1, 1), P));
		for (double b : new double[] {5, 17.5, 32.5, 67.5, 82.5, 95}) {
			for (double t : new double[] {17.5, 75}) {
				double[] ts = {t}, w = {HeatRules.weight(1, 0, false, H)};
				near("base " + b + ", source " + t + " unchanged", HeatRules.applySources(b, ts, w, 1, false, false, P, H), keg(b, t, 1, 0));
			}
		}
		double one = HeatRules.weight(1, 0, false, H), two = HeatRules.weight(2, 0, false, H);
		double[] mix = {75, 17.5, 17.5, 17.5}, mw = {one, two, two, two};
		eq("more cold than heat: not warm", true, HeatRules.kegStep(HeatRules.kegHeat(50, mix, mw, 4, false, false, P, H), P) <= 3);
		near("the End: nothing", 50, HeatRules.kegHeat(50, new double[] {75}, new double[] {one}, 1, false, true, P, H));
	}

	// CSW-H29: a walled source warms (halved per wall) but does not dry (CS-68, row temperature #72)
	static void walledDrying() {
		double[] t = {82.5, 82.5}, w = {HeatRules.weight(2, 1, false, H), HeatRules.weight(2, 0, false, H)};
		boolean[] open = {false, true};
		double[] dw = HeatRules.openOnly(w, open, 2);
		near("walled weight dropped", 0, dw[0]);
		near("open weight kept", w[1], dw[1]);
		double warm = HeatRules.applySources(32.5, new double[] {82.5}, new double[] {w[0]}, 1, false, false, P, H);
		double dry = HeatRules.applySources(32.5, new double[] {82.5}, HeatRules.openOnly(new double[] {w[0]}, new boolean[] {false}, 1), 1, false, false, P, H);
		eq("walled source still warms", true, warm > 32.5);
		near("walled source dries as nothing", 32.5, dry);
		near("same drying speed as no source", HeatRules.dryPerSecond(32.5, false, false, H), HeatRules.dryPerSecond(dry, false, false, H));
	}

	// CSW-H30: PneumaticCraft kelvin through the display mapping (CS-68 machines, row temperature #91)
	static void machines() {
		near("273.15 K = 0 C = 25", 25, HeatRules.kelvinToScale(273.15, P));
		near("293.15 K = 20 C = 50", 50, HeatRules.kelvinToScale(293.15, P));
		near("hot pipe clamps to 100", 100, HeatRules.kelvinToScale(800, P));
		near("vortex cold side clamps to 0", 0, HeatRules.kelvinToScale(200, P));
	}

	// CSW-H31: heated water (CS-74, row temperature #77); a grid of water over stone with magma and lava cells
	static void heatedWater() {
		java.util.Map<String, Character> cells = new java.util.HashMap<>();
		HeatRules.WaterGrid g = new HeatRules.WaterGrid() {
			char at(int x, int y, int z) {
				Character c = cells.get(x + "," + y + "," + z);
				if (c != null) return c;
				return y >= 0 ? 'w' : 's'; // water from y0 up, stone below
			}
			public boolean water(int x, int y, int z) { return at(x, y, z) == 'w'; }
			public boolean magma(int x, int y, int z) { return at(x, y, z) == 'm'; }
			public boolean lava(int x, int y, int z) { return at(x, y, z) == 'l'; }
			public boolean solid(int x, int y, int z) { return at(x, y, z) == 's'; }
		};
		eq("plain water", 0, HeatRules.heatedWater(g, 0, 5, 0));
		cells.put("0,0,0", 'm'); // a magma block in the water at the origin
		eq("touching magma burns", 3, HeatRules.heatedWater(g, 1, 0, 0));
		eq("1 from burning is hot", 2, HeatRules.heatedWater(g, 2, 0, 0));
		eq("1 from hot is warm", 1, HeatRules.heatedWater(g, 3, 0, 0));
		eq("2 from hot is warm", 1, HeatRules.heatedWater(g, 4, 0, 0));
		eq("3 from hot is not heated", 0, HeatRules.heatedWater(g, 5, 0, 0));
		cells.clear();
		cells.put("20,-2,0", 'l'); // lava 2 below the water's floor: 1 solid block between (y -1)
		eq("1 block over lava is hot", 2, HeatRules.heatedWater(g, 20, 0, 0));
		cells.put("40,-4,0", 'm'); // 3 solid blocks between
		eq("3 blocks over magma is warm", 1, HeatRules.heatedWater(g, 40, 0, 0));
		cells.put("60,-5,0", 'l'); // 4 solid blocks between
		eq("4 blocks over lava is not heated", 0, HeatRules.heatedWater(g, 60, 0, 0));
		near("burning step", 95, HeatRules.heatedWaterTemp(3, P));
		near("warm step", 67.5, HeatRules.heatedWaterTemp(1, P));
		// CSW-H46 (CS-163): in heated water the step value itself, no blend with the surroundings
		near("heated: hot step over a cold world", 82.5, HeatRules.heatedOverride(20, HeatRules.heatedWaterTemp(2, P)));
		near("heated: burning step, sources ignored", 95, HeatRules.heatedOverride(99, HeatRules.heatedWaterTemp(3, P)));
		near("not heated: surroundings kept", 40, HeatRules.heatedOverride(40, HeatRules.heatedWaterTemp(0, P)));
	}

	// CSW-H33: supercooled water is below 0 C (11.7, row temperature #88)
	static void supercooled() {
		eq("24.9 (just under 0 C) supercooled", true, HeatRules.supercooled(24.9, P));
		eq("25 (0 C) not", false, HeatRules.supercooled(25, P));
		eq("fridge water 17.5 supercooled", true, HeatRules.supercooled(17.5, P));
		near("fridge water round trip", 17.5, HeatRules.skinWater(HeatRules.skinColdSweat(17.5), true, H));
		// CSW-H47 (CS-141): the fridge cools to 30 (chilly, not supercooled) at 8 fixed times a day, hotter takes longer
		near("fridge target 30", 30, H.fridgeWater);
		eq("fridge water not supercooled", false, HeatRules.supercooled(H.fridgeWater, P));
		eq("no update inside one slot", 0L, HeatRules.fridgeUpdates(100, 2900, 8));
		eq("one update crossing 3000", 1L, HeatRules.fridgeUpdates(2900, 3100, 8));
		eq("8 updates a day", 8L, HeatRules.fridgeUpdates(500, 24500, 8));
		near("50 after 1 update", 40, HeatRules.fridgeWater(50, 1, 10, 30));
		near("50 after 2 updates reaches 30", 30, HeatRules.fridgeWater(50, 2, 10, 30));
		near("never below 30", 30, HeatRules.fridgeWater(50, 9, 10, 30));
		near("hot water after 2 updates still warm", 62.5, HeatRules.fridgeWater(82.5, 2, 10, 30));
		near("colder water unchanged", 17.5, HeatRules.fridgeWater(17.5, 5, 10, 30));
	}

	// CSW-H48: projectile temperature (CS-171, row temperature #104): one level toward the target, never past, never away
	static void projectiles() {
		near("snowball cools 50 by one level", 35, HeatRules.projectile(50, 17.5, 15, 50));
		near("stray arrow stops at mid cold", 17.5, HeatRules.projectile(25, 17.5, 15, 50));
		near("cold projectile never warms a freezing body", 5, HeatRules.projectile(5, 17.5, 15, 50));
		near("warm projectile never cools a hot body", 82.5, HeatRules.projectile(82.5, 67.5, 15, 50));
		near("Parched arrow warms 40 by one level", 55, HeatRules.projectile(40, 67.5, 15, 50));
		near("Parched arrow stops at mid warm", 67.5, HeatRules.projectile(60, 67.5, 15, 50));
		near("no target", 50, HeatRules.projectile(50, Double.NaN, 15, 50));
		// CS-198: snowball 3 points, ice ball, ice shard, falling icicle and stray arrow 6, Parched 6
		near("CS-198 snowball 3 points", 47, HeatRules.projectile(50, 17.5, 3, 50));
		near("CS-198 ice ball 6 points", 44, HeatRules.projectile(50, 17.5, 6, 50));
		near("CS-198 stray arrow 6 points stops at mid cold", 17.5, HeatRules.projectile(20, 17.5, 6, 50));
		near("CS-198 Parched arrow 6 points", 46, HeatRules.projectile(40, 67.5, 6, 50));
	}

	// CSW-H35: the Thermometer gauge's frames and number (11.1, row temperature #69)
	static void gauge() {
		eq("burning large flames", 0, TempScale.gaugeFrame(TempScale.Level.BURNING));
		eq("hot medium flames (small dropped)", 1, TempScale.gaugeFrame(TempScale.Level.HOT));
		eq("warm plain", 3, TempScale.gaugeFrame(TempScale.Level.WARM));
		eq("comfortable gray", 4, TempScale.gaugeFrame(TempScale.Level.COMFORTABLE));
		eq("chilly plain", 5, TempScale.gaugeFrame(TempScale.Level.CHILLY));
		eq("cold small icicles", 6, TempScale.gaugeFrame(TempScale.Level.COLD));
		eq("freezing large icicles (medium dropped)", 8, TempScale.gaugeFrame(TempScale.Level.FREEZING));
		eq("pack value 50", 50, TempScale.gaugeNumber(50, TempScale.Unit.RAW, false, P));
		eq("pack distance +10", 10, TempScale.gaugeNumber(60, TempScale.Unit.RAW, true, P));
		eq("comfortable middle 20 C", 20, TempScale.gaugeNumber(50, TempScale.Unit.CELSIUS, false, P));
		eq("comfortable middle 68 F", 68, TempScale.gaugeNumber(50, TempScale.Unit.FAHRENHEIT, false, P));
		eq("C distance at the middle 0", 0, TempScale.gaugeNumber(50, TempScale.Unit.CELSIUS, true, P));
		eq("F distance below comfortable is negative", true, TempScale.gaugeNumber(30, TempScale.Unit.FAHRENHEIT, true, P) < 0);
		eq("K distance equals C distance", TempScale.gaugeNumber(30, TempScale.Unit.CELSIUS, true, P),
				TempScale.gaugeNumber(30, TempScale.Unit.KELVIN, true, P));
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
