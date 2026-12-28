// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMath;
import com.SaintAlfonzo.creativeatmosphere.temperature.ClothingRules.Family;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules.Feature;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * Headless checks of the phase 4 rules (plan_cold_sweat.md 2.7, 2.13, EX-11, EX-13, CS-59, SN-7 to SN-9; rows
 * temperature #8, #18, #19, blockrunner #29) against the shipped defaults. Run by tools/test_temperature.sh.
 * Test ids: CSW-H01 armor families, H02 insulation, H03 Warmth and Frigidness, H04 acclimation, H05 food, H06 spicy (H27 Spicy itself), H63 Frost Immunity and Fire Resistance limits, H07 deep
 * snow frost pieces, H25 tooltip lines (row temperature #57, CS-117), H41 leather (CS-188, replaced by H49 comfortable equipment, CS-194), H42 Felsic per piece (CS-135),
 * H43 soul sprout (row temperature #102), H49 comfortable equipment (CS-194), H50 timed soul sprout (CS-195), H51 Sticky rules (CS-164),
 * H64 an MCA villager's clothing fit (mob-and-block-tweaks #11).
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
		immunity();
		snowFrost();
		tooltips();
		sticky();
		soulSprout();
		villagerFit();
		clothesOnly();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	// CSW-H64: an MCA villager dressing itself takes only clothing right for the weather (mob-and-block-tweaks #11)
	static void villagerFit() {
		eq("cold: warm clothing fits", 2, ClothingRules.villagerFit(Family.WARM_COLD, true));
		eq("cold: leather fits", 2, ClothingRules.villagerFit(Family.WARM_CHILLY, true));
		eq("cold: sun hat is wrong", 0, ClothingRules.villagerFit(Family.SUN_HAT, true));
		eq("cold: metal is neither", 1, ClothingRules.villagerFit(Family.METAL, true));
		eq("cold: nothing is neither", 1, ClothingRules.villagerFit(Family.NONE, true));
		eq("heat: cool clothing fits", 2, ClothingRules.villagerFit(Family.COOL, false));
		eq("heat: comfortable fits", 2, ClothingRules.villagerFit(Family.COMFORTABLE, false));
		eq("heat: warm clothing is wrong", 0, ClothingRules.villagerFit(Family.WARM_COLD, false));
		eq("heat: plain is neither", 1, ClothingRules.villagerFit(Family.PLAIN, false));
	}

	// CSW-H64b: a filled clothing slot counts, an empty one lets the armor piece stand in, villagers included (R109,
	// revises D156)
	static void clothesOnly() {
		eq("clothing filled: clothing counts", true, ClothingRules.counted(true));
		eq("clothing empty: the armor counts", false, ClothingRules.counted(false));
	}

	// CSW-H32: sticky gives the slime effect (CS-71; since CS-164 full sticky = 2 pieces, half = 1, none in the fluid)
	static void sticky() {
		near("half sticky = boots", 0.25, ClothingRules.stickyShare(StickyRules.HALF, false, P));
		near("full sticky = leggings and boots", 0.5, ClothingRules.stickyShare(StickyRules.FULL, false, P));
		near("none", 0, ClothingRules.stickyShare(StickyRules.NONE, false, P));
		near("in the fluid: its own heat, no slime share", 0, ClothingRules.stickyShare(StickyRules.FULL, true, P));
		Family[] bare = all(Family.NONE);
		Family[] legsFeet = {Family.NONE, Family.NONE, Family.SLIME, Family.SLIME};
		double x = 50;
		near("full sticky = wearing slime leggings and boots",
				ClothingRules.target(x, legsFeet, 0, 0, 0, 0, false, false, P),
				ClothingRules.target(x, bare, 0, 0, 0, 0, false, false, 0.5, P));
		near("stacks with worn slime up to a full set",
				ClothingRules.target(x, all(Family.SLIME), 0, 0, 0, 0, false, false, P),
				ClothingRules.target(x, legsFeet, 0, 0, 0, 0, false, false, 0.5, P));
		near("never past a full set",
				ClothingRules.target(x, all(Family.SLIME), 0, 0, 0, 0, false, false, P),
				ClothingRules.target(x, all(Family.SLIME), 0, 0, 0, 0, false, false, 0.5, P));
		eq("sticky warms at comfortable", true, ClothingRules.target(x, bare, 0, 0, 0, 0, false, false, 0.5, P) > x);
		// CSW-H51 Sticky rules (CS-164, row temperature #74)
		eq("under the fluid: full", StickyRules.FULL, StickyRules.contact(true, true, false));
		eq("feet in the fluid: half", StickyRules.HALF, StickyRules.contact(false, true, false));
		eq("honey or slime block: half", StickyRules.HALF, StickyRules.contact(false, false, true));
		eq("nothing", StickyRules.NONE, StickyRules.contact(false, false, false));
		eq("half never lowers full", StickyRules.FULL, StickyRules.combine(StickyRules.FULL, StickyRules.HALF));
		eq("amplifiers", "0 1 -1", StickyRules.amplifier(1) + " " + StickyRules.amplifier(2) + " " + StickyRules.amplifier(0));
		eq("levels from amplifiers", "1 2 0", StickyRules.levelOf(0) + " " + StickyRules.levelOf(1) + " " + StickyRules.levelOf(-1));
		var H = HeatParams.DEFAULTS;
		near("grounded on stone: 0.6x", 0.6, StickyRules.speedMultiplier(2, true, false, 1, H.stickySpeed));
		near("in the air: no slowdown", 1, StickyRules.speedMultiplier(2, false, false, 1, H.stickySpeed));
		near("in the fluid: drag instead", 1, StickyRules.speedMultiplier(2, true, true, 1, H.stickySpeed));
		near("on honey (0.4): the block wins, no stacking", 1, StickyRules.speedMultiplier(1, true, false, 0.4, H.stickySpeed));
		near("on a 0.8 block: the total is 0.6", 0.6, 0.8 * StickyRules.speedMultiplier(1, true, false, 0.8, H.stickySpeed));
		near("not sticky: nothing", 1, StickyRules.speedMultiplier(0, true, false, 1, H.stickySpeed));
		near("fluid drag close to lava", 0.5, StickyRules.fluidKeep(false, H.stickyFluidDrag));
		near("Sugar Rush: as water", 1, StickyRules.fluidKeep(true, H.stickyFluidDrag));
		check("no full-block jump (honey's 0.5)", H.stickyJump <= 0.5);
	}

	static Family[] all(Family f) {
		return new Family[] {f, f, f, f};
	}

	static Family[] some(Family f, int n) {
		Family[] out = all(Family.NONE);
		for (int i = 0; i < n; i++) out[i] = f;
		return out;
	}

	static double t(double world, Family[] slots) {
		return ClothingRules.target(world, slots, 0, 0, 0, 0, false, false, P);
	}

	// CSW-H01: armor families (rows temperature #54, #70, #64, #90; CS-107, CS-61)
	static void clothing() {
		near("no armor changes nothing", 17.5, t(17.5, all(Family.NONE)));
		near("untagged armor changes nothing", 17.5, t(17.5, all(Family.PLAIN)));
		near("metal in heat: 1 level cooler", 67.5, t(82.5, all(Family.METAL)));
		near("metal in burning: out of its range", 95, t(95, all(Family.METAL)));
		near("metal in chilly: 1 level colder", 17.5, t(32.5, all(Family.METAL)));
		near("metal: not past the freezing edge", 10, t(17.5, all(Family.METAL)));
		near("metal already freezing: no change", 5, t(5, all(Family.METAL)));
		near("diamond in heat: 2 levels cooler", 52.5, t(82.5, all(Family.DIAMOND)));
		near("diamond in chilly: not past the freezing edge", 10, t(32.5, all(Family.DIAMOND)));
		near("bone: half a level cooler", 42.5, t(50, all(Family.BONE)));
		near("shell: half a level cooler, even in burning", 87.5, t(95, all(Family.SHELL)));
		near("netherite in heat: 2 levels", 52.5, t(82.5, all(Family.NETHERITE)));
		near("netherite in heat: never past the middle", 50, t(67.5, all(Family.NETHERITE)));
		near("netherite in cold: 2 levels warmer", 47.5, t(17.5, all(Family.NETHERITE)));
		near("half a netherite set: 1 level (per piece, CS-61)", 67.5, t(82.5, some(Family.NETHERITE, 2)));
		near("epic in burning: 3 levels to the middle", 50, t(95, all(Family.EPIC)));
		near("epic in freezing: 3 levels to the middle", 50, t(5, all(Family.EPIC)));
		near("three dragon pieces: distance x0.25 (CS-129)", 61.25, t(95, some(Family.DRAGON, 3)));
		near("one dragon piece: distance x0.75 (CS-131)", 83.75, t(95, some(Family.DRAGON, 1)));
		near("two dragon pieces in the cold: distance x0.5", 27.5, t(5, some(Family.DRAGON, 2)));
		near("dragon set: immune (hot)", 50, t(95, all(Family.DRAGON)));
		near("dragon set: immune (cold)", 50, t(5, all(Family.DRAGON)));
		near("wooden in cold: half a level warmer", 25, t(17.5, all(Family.WOODEN)));
		near("wooden in chilly: out of its range", 32.5, t(32.5, all(Family.WOODEN)));
		near("wooden in hot: half a level cooler", 75, t(82.5, all(Family.WOODEN)));
		near("slime in freezing: nothing", 5, t(5, all(Family.SLIME)));
		near("slime in chilly: 1 level warmer", 47.5, t(32.5, all(Family.SLIME)));
		near("slime at 60: 1.4 levels (step 2 of 5)", 81, t(60, all(Family.SLIME)));
		near("slime in hot: never burning", 89.99, t(80, all(Family.SLIME)));
		near("warm chilly clothing in cold: 1.5 levels", 40, t(17.5, all(Family.WARM_CHILLY)));
		near("warm chilly clothing: up to warm's hot edge", 74.99, t(70, all(Family.WARM_CHILLY)));
		near("warm chilly clothing in hot: nothing", 80, t(80, all(Family.WARM_CHILLY)));
		near("warm cold clothing in cold: 2.5 levels", 55, t(17.5, all(Family.WARM_COLD)));
		near("warm cold clothing: never burning", 89.99, t(80, all(Family.WARM_COLD)));
		near("half a warm chilly set: 0.75 level", 28.75, t(17.5, some(Family.WARM_CHILLY, 2)));
		near("cool clothing in heat: 1.5 levels cooler", 60, t(82.5, all(Family.COOL)));
		near("cool clothing below the middle: half of it (CS-129)", 28.75, t(40, all(Family.COOL)));
		near("cool clothing: not past chilly's cold edge", 25, t(26, all(Family.COOL)));
		// CSW-H49 comfortable equipment (CS-194, replaces CSW-H41's leather family): 1 level toward the middle from
		// either side; warm and cool clothing 1.5x that; leather is warm clothing for chilly weather again (+1.5)
		near("comfortable in cold: 1 level warmer", 32.5, t(17.5, all(Family.COMFORTABLE)));
		near("comfortable in heat: 1 level cooler", 67.5, t(82.5, all(Family.COMFORTABLE)));
		near("comfortable: never past the middle (cold side)", 50, t(45, all(Family.COMFORTABLE)));
		near("comfortable: never past the middle (hot side)", 50, t(55, all(Family.COMFORTABLE)));
		near("half a comfortable set: half a level", 25, t(17.5, some(Family.COMFORTABLE, 2)));
		near("comfortable middle: comfortable equipment does nothing", 50, t(50, all(Family.COMFORTABLE)));
		check("warm and cool clothing 1.5x comfortable (CS-194)", P.chillyClothesLevels == 1.5 * P.comfortableLevels
				&& P.coldClothesLevels >= 1.5 * P.comfortableLevels && P.warmClothesLevels == 1.5 * P.comfortableLevels);
		check("comfortable equipment is not warming (CS-194)", !Family.COMFORTABLE.warming());
		near("sun hats in heat: 1.5 levels cooler", 60, t(82.5, all(Family.SUN_HAT)));
		near("sun hats: not past the middle", 50, t(55, all(Family.SUN_HAT)));
		near("sun hats below the middle: nothing", 40, t(40, all(Family.SUN_HAT)));
		near("cardboard: nothing", 82.5, t(82.5, all(Family.CARDBOARD)));
		near("hats: nothing", 17.5, t(17.5, all(Family.HATS)));
		near("elytra: nothing", 82.5, t(82.5, some(Family.ELYTRA, 2)));
		near("comfortable middle: metal still cools", 35, t(50, all(Family.METAL)));
		near("full felsic set: target never past chilly", 25, ClothingRules.target(5, all(Family.NONE), 1.0, 0, 0, 0, false, false, P));
		// CSW-H42 Felsic per piece (CS-135): the cold below chilly's edge cut 25% a piece
		near("one felsic piece: x0.75 below chilly", 10, ClothingRules.target(5, all(Family.NONE), 0.25, 0, 0, 0, false, false, P));
		near("two felsic pieces: x0.5 below chilly", 15, ClothingRules.target(5, all(Family.NONE), 0.5, 0, 0, 0, false, false, P));
		near("felsic pieces: nothing above chilly's edge", 40, ClothingRules.target(40, all(Family.NONE), 0.5, 0, 0, 0, false, false, P));
		near("full felsic set: body floor", 25, ClothingRules.felsicFloor(10, 1.0, P));
		near("half a felsic set: no body floor", 10, ClothingRules.felsicFloor(10, 0.5, P));
		near("no felsic set: no floor", 10, ClothingRules.felsicFloor(10, 0, P));
		eq("warming families", true, Family.WARM_CHILLY.warming() && Family.WARM_COLD.warming()
				&& !Family.COOL.warming() && !Family.METAL.warming());
		eq("no-effect families", true, Family.HATS.noEffect() && Family.CARDBOARD.noEffect() && Family.ELYTRA.noEffect()
				&& !Family.PLAIN.noEffect());
		eq("tag paths (temperature #106)", "warm_chilly warm_cold cool comfortable", Family.WARM_CHILLY.path() + " "
				+ Family.WARM_COLD.path() + " " + Family.COOL.path() + " " + Family.COMFORTABLE.path());
		near("prismarine set: no water effect", 50, ClothingRules.prismarine(50, 30, all(Family.PRISMARINE), P));
		near("two prismarine pieces: half", 40, ClothingRules.prismarine(50, 30, some(Family.PRISMARINE, 2), P));
		near("no prismarine: full water effect", 30, ClothingRules.prismarine(50, 30, all(Family.NONE), P));
		near("metal set: x0.35 of source heat", 64, ClothingRules.radiant(50, 90, all(Family.METAL), P));
		near("half a metal set: x0.675", 77, ClothingRules.radiant(50, 90, some(Family.METAL, 2), P));
		near("metal: cold sources untouched", 30, ClothingRules.radiant(50, 30, all(Family.METAL), P));
	}

	// CSW-H02: insulation kinds (row temperature #55, CS-113 to CS-115, CS-132)
	static void insulation() {
		java.util.Map<String, InsulationKinds.Kind> k = InsulationKinds.parse(InsulationKinds.DEFAULT_LINES);
		check("every shipped kind line parses", k.size() == InsulationKinds.DEFAULT_LINES.size());
		check("ravager hide is cold 1.75 (CS-115)", k.get("ravager_hide").side() == InsulationKinds.Side.COLD && k.get("ravager_hide").levels() == 1.75);
		check("cotton boll is heat 1.0 (CS-115)", k.get("cotton_boll").side() == InsulationKinds.Side.HEAT && k.get("cotton_boll").levels() == 1.0);
		check("feathers return fluff (CS-113)", k.get("feathers").returns().equals("create_crush_everything:feather_fluff"));
		check("bad side or id skipped", InsulationKinds.parse(java.util.List.of("x|warm|1|a:b", "Y Z|cold|1|")).isEmpty());
		// CS-133 (rows temperature #55, #56): a kind's items are its item tag, extra matchers after it
		eq("shipped kind: only its tag", java.util.List.of("#creativeatmosphere:insulation/wool"), k.get("wool").insulators());
		eq("extra insulators kept after the tag", java.util.List.of("#creativeatmosphere:insulation/y", "a:b"),
				InsulationKinds.parse(java.util.List.of("y|cold|1|a:b")).get("y").insulators());
		check("cost: chestplate 4, others 2", InsulationKinds.cost(1) == 4 && InsulationKinds.cost(0) == 2 && InsulationKinds.cost(3) == 2);
		check("prefix matcher", InsulationKinds.idMatches("cold_sweat:goat_fur_boots", "cold_sweat:goat_fur_*")
				&& !InsulationKinds.idMatches("cold_sweat:goat_fur", "cold_sweat:goat_fur_*"));
		InsulationKinds.Kind wool = k.get("wool"), leather = k.get("leather"), thermo = k.get("thermoweave"), dragon = k.get("dragon_scales");
		double[] full = InsulationKinds.levels(new InsulationKinds.Kind[] {wool, wool, wool, wool}, P.slotShares);
		near("four wool pieces: the set bonus, cold", 0.75, full[0]);
		near("wool: no heat side", 0, full[1]);
		double[] one = InsulationKinds.levels(new InsulationKinds.Kind[] {null, wool, null, null}, P.slotShares);
		near("one wool piece: 25% of the set bonus", 0.1875, one[0]);
		double[] mixed = InsulationKinds.levels(new InsulationKinds.Kind[] {leather, leather, thermo, null}, P.slotShares);
		near("leather both sides + thermoweave: cold", 0.25 + 0.5, mixed[0]);
		near("leather both sides + thermoweave: heat", 0.25 + 0.5, mixed[1]);
		near("dragon scales: immune share", 0.5, InsulationKinds.levels(new InsulationKinds.Kind[] {dragon, dragon, null, null}, P.slotShares)[2]);
		near("full wool set in cold: 0.75 levels warmer", 17.5 + 0.75 * 15, ClothingRules.insulate(17.5, 0.75, 0, P));
		near("insulation never past the middle", 50, ClothingRules.insulate(45, 2, 0, P));
		near("insulation capped at insulationMax", 17.5 + 2 * 15, ClothingRules.insulate(17.5, 5, 0, P));
		near("heat insulation in heat", 82.5 - 1.5 * 15, ClothingRules.insulate(82.5, 0, 1.5, P));
		near("cold insulation does nothing in heat", 82.5, ClothingRules.insulate(82.5, 2, 0, P));
		near("after the armor: warm chilly clothing then 0.4 levels", 40 + 0.4 * 15,
				ClothingRules.target(17.5, all(Family.WARM_CHILLY), 0, 0.4, 0, 0, false, false, P));
		near("four dragon-scale pieces: the middle", 50, ClothingRules.target(-20, all(Family.NONE), 0, 0, 0, 1, false, false, P));
		near("dragon armor + dragon scales make a full set", 50,
				ClothingRules.target(120, some(Family.DRAGON, 2), 0, 0, 0, 0.5, false, false, P));
		check("half dragon scales: pulls toward the middle", ClothingRules.target(-20, all(Family.NONE), 0, 0, 0, 0.5, false, false, P) > -20);
		near("curio points: 0.04 levels a point", 0.4, ClothingRules.pointsToLevels(10, P));
	}

	// CSW-H03: Warmth and Frigidness, flat 2.5 levels (CS-108, row temperature #58)
	static void thermal() {
		near("no effect", 17.5, ClothingRules.thermal(17.5, false, false, P));
		near("warmth: 2.5 levels warmer", 55, ClothingRules.thermal(17.5, true, false, P));
		near("warmth: capped at warm", 74.99, ClothingRules.thermal(50, true, false, P));
		near("warmth does nothing in hot", 80, ClothingRules.thermal(80, true, false, P));
		near("frigidness: 2.5 levels cooler", 45, ClothingRules.thermal(82.5, false, true, P));
		near("frigidness: capped at chilly", 25, ClothingRules.thermal(30, false, true, P));
		near("frigidness does nothing in cold", 20, ClothingRules.thermal(20, false, true, P));
		near("after armor and insulation", 74.99, ClothingRules.target(17.5, all(Family.WARM_CHILLY), 0, 0, 0, 0, true, false, P));
	}

	// CSW-H43 soul sprout (row temperature #102, CS-137): toward warm's middle from either side, never past it
	static void soulSprout() {
		near("soul sprout in burning: down toward warm", 85, ClothingRules.soulSprout(95, 10, P));
		near("soul sprout near warm: stops at warm's middle", 67.5, ClothingRules.soulSprout(60, 20, P));
		near("soul sprout in cold: up toward warm", 30, ClothingRules.soulSprout(20, 10, P));
		// CSW-H50 timed soul sprout (CS-195): the 10 points run over 15 s, the same end as at once
		eq("soul sprout over 15 s by default", 15, P.soulSproutSeconds);
		double body = 95, rem = 10;
		for (int left = P.soulSproutSeconds; left >= 1; left--) {
			double step = ClothingRules.soulSproutStep(rem, left);
			if (left == P.soulSproutSeconds) near("first second: a fifteenth", 10.0 / 15, step);
			body = ClothingRules.soulSprout(body, step, P);
			rem -= step;
		}
		near("15 timed steps end where the instant pull does", 85, body);
		near("nothing left after the last second", 0, rem);
		double b2 = 60;
		for (int left = 15; left >= 1; left--) b2 = ClothingRules.soulSprout(b2, ClothingRules.soulSproutStep(20, 15), P);
		near("timed pull still stops at warm's middle", 67.5, b2);
		near("last second takes the rest", 3, ClothingRules.soulSproutStep(3, 1));
		// on top of the drift (every 3 s, 1 point a second): settled places move the whole 10 points
		near("settled at 95: 85 after 15 s", 85, sproutRun(95, 95, 15, 1));
		near("settled at 20: 30 after 15 s", 30, sproutRun(20, 20, 15, 1));
		near("settled at 62: warm's middle", 67.5, sproutRun(62, 62, 15, 1));
		near("settled at 20, 7 s in", 20 + 7 * 10.0 / 15, sproutRun(20, 20, 7, 1));
		near("drifting down from 95 toward 80: 10 below the plain drift, at any speed", 82.5 - 10, sproutRun(95, 80, 15, 12.5 / 15));
		near("drift to 70: the sprout stops at warm's middle", 67.5, sproutRun(95, 70, 15, 5));
		// 80 to 65 at 3 s (under warm's middle: nothing kept of the pull down), then 12 s of pull up: 50 + 8
		near("the drift crosses warm by itself: the sprout then pulls up", 58, sproutRun(80, 50, 15, 5));
	}

	/** The body {@code seconds} after a 10-point sprout in a place it drifts to {@code target} in (BodyTemperature's order). */
	private static double sproutRun(double body, double target, int seconds, double factor) {
		double rem = 10, moved = 0;
		for (int s = 1, left = 15; s <= seconds; s++, left--) {
			double step = ClothingRules.soulSproutStep(rem, left), b = ClothingRules.soulSprout(body, step, P);
			moved += b - body;
			body = b;
			rem -= step;
			if (s % 3 == 0) {
				double drifted = TempCurves.drift(body - moved, target, 3, factor, P);
				body = ClothingRules.soulSproutOver(drifted, moved, P);
				moved = body - drifted;
			}
		}
		return body;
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
		near("warm food in the cold: 1 level", 15, ClothingRules.foodOffset(17.5, true, false, P));
		near("warm food up to 65", 5, ClothingRules.foodOffset(60, true, false, P));
		near("warm food from the middle: +15", 15, ClothingRules.foodOffset(50, true, false, P));
		near("warm food when already warm: nothing", 0, ClothingRules.foodOffset(67.5, true, false, P));
		near("cold food in the heat: 1 level", -15, ClothingRules.foodOffset(82.5, false, true, P));
		near("cold food down to 35", -5, ClothingRules.foodOffset(40, false, true, P));
		near("cold food from the middle: -15", -15, ClothingRules.foodOffset(50, false, true, P));
		near("cold food when chilly: nothing", 0, ClothingRules.foodOffset(32.5, false, true, P));
		near("Cold Sweat body units", -10, ClothingRules.fromColdSweatBody(-20, P));
	}

	// CSW-H06
	static void spicy() {
		eq("spicy cancels hot weak attack", false, EffectRules.active(Level.HOT, EffectRules.Feature.WEAK_ATTACK, true));
		eq("hot weak attack without spicy", true, EffectRules.active(Level.HOT, EffectRules.Feature.WEAK_ATTACK, false));
		eq("no hot slowness to cancel (CS-217)", false, EffectRules.slowness(Level.HOT, false));
		eq("burning may sprint without spicy (CS-217)", false, EffectRules.noSprint(Level.BURNING, false));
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
		eq("damage interval spicy burning: plain since CS-63 (row temperature #71)", 60, EffectRules.damageInterval(Level.BURNING, true, E, P));
		eq("damage interval spicy freezing: plain", 60, EffectRules.damageInterval(Level.FREEZING, true, E, P));
		eq("heat damage blocked in fire", true, EffectRules.heatDamageBlocked(true, false));
		eq("heat damage without fire", false, EffectRules.heatDamageBlocked(false, false));
		eq("Fire Resistance or Spicy blocks", true, EffectRules.heatDamageBlocked(false, true));
		// CSW-H27: Spicy (CA-15, CA-16, row temperature #130)
		int hits = 0, first = 0;
		for (int left = P.spicyTicks; left >= 1; left--) {
			if (!EffectRules.spicyHit(left, P)) continue;
			if (hits++ == 0) first = P.spicyTicks - left;
		}
		eq("30 s of Spicy: 10 hits", 10, hits);
		near("5 hearts", 10, hits * P.spicyDamage);
		eq("the first after 3 s", 59, first);
		for (double start : new double[] {5, 50, 80}) {
			double body = start;
			boolean rises = true;
			for (int left = 30; left >= 1; left--) {
				double next = ClothingRules.spicyStep(ClothingRules.spicyHold(body, body - 3, P), left, P);
				rises &= next > body && next <= 82.5 + 1e-9;
				body = next;
			}
			near("Spicy from " + start + ": mid hot at its end", 82.5, body);
			check("Spicy from " + start + ": rises every second", rises);
		}
		near("a hotter body is not lowered", 95, ClothingRules.spicyStep(95, 1, P));
		near("a hotter body drifts as usual", 92, ClothingRules.spicyHold(95, 92, P));
		eq("spicy tooltip: time and hearts", java.util.List.of("30 s", "5"),
				TempTooltips.food(false, false, true, TempTooltips.Style.EXACT, TempScale.Unit.PLUS_MINUS, P).get(0).args());
	}

	// CSW-H63: Frost Immunity and Fire Resistance limits (CA-7, CA-17, row temperature #130)
	static void immunity() {
		near("frost: drift stops at mid chilly", 32.5, ClothingRules.immunityHold(34, 29, true, false, P));
		near("frost: no colder when below", 10, ClothingRules.immunityHold(10, 7, true, false, P));
		near("frost: may warm up below", 12, ClothingRules.immunityHold(10, 12, true, false, P));
		near("frost: heat untouched", 90, ClothingRules.immunityHold(85, 90, true, false, P));
		near("fire: drift stops at mid warm", 67.5, ClothingRules.immunityHold(66, 70, false, true, P));
		near("fire: no hotter when above", 90, ClothingRules.immunityHold(90, 93, false, true, P));
		near("fire: cold untouched", 5, ClothingRules.immunityHold(8, 5, false, true, P));
		near("neither: as drifted", 5, ClothingRules.immunityHold(8, 5, false, false, P));
		near("frost: 1 level in 2 s", 15, ClothingRules.immunityStep(ClothingRules.immunityStep(0, true, false, P), true, false, P));
		near("frost: stops at mid chilly", 32.5, ClothingRules.immunityStep(30, true, false, P));
		near("fire: 1 level in 2 s", 85, ClothingRules.immunityStep(ClothingRules.immunityStep(100, false, true, P), false, true, P));
		near("fire: stops at mid warm", 67.5, ClothingRules.immunityStep(70, false, true, P));
		near("inside the limits: nothing", 50, ClothingRules.immunityStep(50, true, true, P));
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

	// CSW-H25: tooltip lines (row temperature #57, CS-117): a piece's own 25% share, one level 15 points
	static void tooltips() {
		TempTooltips.Style X = TempTooltips.Style.EXACT, S = TempTooltips.Style.SIMPLE;
		TempScale.Unit PM = TempScale.Unit.PLUS_MINUS, F = TempScale.Unit.FAHRENHEIT;
		String k = TempTooltips.PREFIX;
		var metal = TempTooltips.armor(Family.METAL, 0, false, X, PM, P);
		eq("metal helmet: -3.8 while warmer than freezing's edge", java.util.List.of("-3.8", "-40"), metal.get(0).args());
		eq("metal key", k + "while_warmer", metal.get(0).key());
		// 1 level = 15 points = 12 C = 21.6 F; a quarter of 2 levels (diamond) = 7.5 points = 10.8 F
		eq("diamond in F", "-10.8°F", TempTooltips.armor(Family.DIAMOND, 1, false, X, F, P).get(0).args().get(0));
		eq("warm_cold: raises while colder than hot's burning edge",
				java.util.List.of("+9.4", "+40"), TempTooltips.armor(Family.WARM_COLD, 3, false, X, PM, P).get(0).args());
		var epic = TempTooltips.armor(Family.EPIC, 2, false, X, PM, P).get(0);
		eq("epic: toward the middle, unsigned", java.util.List.of("11.3", "0"), epic.args());
		eq("epic simple", k + "comfortable", TempTooltips.armor(Family.EPIC, 2, false, S, PM, P).get(0).key());
		eq("metal simple", k + "lowers", TempTooltips.armor(Family.METAL, 2, false, S, PM, P).get(0).key());
		eq("dragon immune", k + "immune", TempTooltips.armor(Family.DRAGON, 0, false, X, PM, P).get(0).key());
		for (Family f : new Family[] {Family.CARDBOARD, Family.HATS, Family.ELYTRA})
			eq(f + " has no effect", k + "none", TempTooltips.armor(f, 0, false, X, PM, P).get(0).key());
		check("plain armor: no line", TempTooltips.armor(Family.PLAIN, 0, false, X, PM, P).isEmpty());
		eq("prismarine piece: 25%", "25", TempTooltips.armor(Family.PRISMARINE, 0, false, X, PM, P).get(0).args().get(0));
		var felsic = TempTooltips.armor(Family.EPIC, 0, true, X, PM, P);
		eq("felsic per piece (CS-135): second line, 25% below chilly's cold edge", java.util.List.of(k + "felsic", "25", "-25"),
				java.util.List.of(felsic.get(1).key(), felsic.get(1).args().get(0), felsic.get(1).args().get(1)));
		eq("comfortable piece (CS-194): toward the middle", java.util.List.of(k + "toward", "3.8", "0"),
				java.util.List.of(TempTooltips.armor(Family.COMFORTABLE, 0, false, X, PM, P).get(0).key(),
						TempTooltips.armor(Family.COMFORTABLE, 0, false, X, PM, P).get(0).args().get(0),
						TempTooltips.armor(Family.COMFORTABLE, 0, false, X, PM, P).get(0).args().get(1)));
		var kinds = InsulationKinds.parse(InsulationKinds.DEFAULT_LINES);
		var wool = TempTooltips.insulation(kinds.get("wool"), 0, X, PM, P);
		eq("wool piece: +2.8 while colder than the middle", java.util.List.of(k + "while_colder", "+2.8", "0"),
				java.util.List.of(wool.key(), wool.args().get(0), wool.args().get(1)));
		eq("plastic: lowers", k + "while_warmer", TempTooltips.insulation(kinds.get("plastic"), 0, X, PM, P).key());
		eq("thermoweave: toward", k + "toward", TempTooltips.insulation(kinds.get("thermoweave"), 0, X, PM, P).key());
		eq("dragon scales: immune", k + "immune", TempTooltips.insulation(kinds.get("dragon_scales"), 0, X, PM, P).key());
		var food = TempTooltips.food(true, false, false, X, PM, P);
		eq("warm food: +15 up to 65, shown from the middle", java.util.List.of("+15", "+15", "3:00"), food.get(0).args());
		eq("warm food on the 0 to 100 scale", java.util.List.of("+15", "65", "3:00"),
				TempTooltips.food(true, false, false, X, TempScale.Unit.RAW, P).get(0).args());
		eq("cold food on the 0 to 100 scale", java.util.List.of("-15", "35", "3:00"),
				TempTooltips.food(false, true, false, X, TempScale.Unit.RAW, P).get(0).args());
		eq("soul sprout pull", java.util.List.of("10", "67.5", "0:15"), TempTooltips.soulSprout(X, TempScale.Unit.RAW, P).args());
		eq("cold food simple", k + "food_cold_simple", TempTooltips.food(false, true, false, S, PM, P).get(0).key());
		eq("style parse", TempTooltips.Style.SIMPLE, TempTooltips.Style.of("Simple"));
		eq("style default exact", TempTooltips.Style.EXACT, TempTooltips.Style.of("x"));
	}

	static void eq(String what, Object want, Object got) {
		if (want.equals(got)) oks++;
		else fail(what + ": expected " + want + ", got " + got);
	}

	static void check(String what, boolean ok) {
		if (ok) oks++;
		else fail(what);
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
