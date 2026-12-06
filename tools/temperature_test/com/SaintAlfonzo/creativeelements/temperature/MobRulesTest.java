// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.SaintAlfonzo.creativeelements.temperature.MobRules.Kind;
import com.SaintAlfonzo.creativeelements.temperature.MobRules.Outcome;
import com.SaintAlfonzo.creativeelements.temperature.MobRules.Profile;
import com.SaintAlfonzo.creativeelements.temperature.MobRules.Range;
import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;

/**
 * Headless checks of the phase 6 mob rules (plan_cold_sweat.md 2.8, EX-10, EX-14; rows temperature #9, #21 to #25)
 * against the shipped defaults. Run by tools/test_temperature.sh (argument: the mob table CSV). Test ids: CSW-H15
 * ranges, readings and the animal pull, H16 animals, water mobs, villagers, pets, H17 undead, H18 Nether families and
 * flesh, H19 slimes, magma cubes, creepers, bugs, H20 spawn acclimation and leather, H21 the mob table.
 */
public final class MobRulesTest {

	private static int fails, oks;
	private static final TempParams P = TempParams.DEFAULTS;
	private static final MobParams M = MobParams.DEFAULTS;

	public static void main(String[] args) throws Exception {
		ranges();
		animals();
		undead();
		nether();
		slimesCreepersBugs();
		spawn();
		if (args.length > 0) table(Path.of(args[0]));
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static Profile pr(Kind k, Range r, boolean small) {
		return new Profile(k, r, small);
	}

	static Outcome out(Kind k, Range r, boolean small, Level l) {
		return MobRules.outcome(pr(k, r, small), l, false, 0, M);
	}

	// CSW-H15
	static void ranges() {
		Profile cow = pr(Kind.ANIMAL, Range.TEMPERATE, false);
		Profile bear = pr(Kind.ANIMAL, Range.COLD, false);
		Profile spider = pr(Kind.BUG, Range.TEMPERATE, false);
		Profile zombie = pr(Kind.ZOMBIE, Range.TEMPERATE, false);
		eq("cow at chilly pulled to 0", 0, MobRules.outside(cow, Level.CHILLY, M));
		eq("cow at freezing -> -2", -2, MobRules.outside(cow, Level.FREEZING, M));
		eq("cow at burning -> +2", 2, MobRules.outside(cow, Level.BURNING, M));
		eq("polar bear (cold range) at cold -> 0", 0, MobRules.outside(bear, Level.COLD, M));
		eq("polar bear at warm -> +1", 1, MobRules.outside(bear, Level.WARM, M));
		eq("zombie at freezing -> -3 (no pull)", -3, MobRules.outside(zombie, Level.FREEZING, M));
		near("animals drop time and height", 40, MobRules.reading(cow, 30, -15, 5, 50, false));
		near("zombies feel every factor", 30, MobRules.reading(zombie, 30, -15, 5, 50, false));
		near("bugs ignore depth: surface base", 50, MobRules.reading(spider, 20, 0, 0, 50, true));
		near("warm clothing helps on the cold side", 20 + 2 * M.gearPoints, MobRules.felt(30, 10, 2, M, P));
		near("warm clothing never past comfortable's middle", 50, MobRules.felt(60, 15, 4, M, P));
		near("no help on the hot side", 70, MobRules.felt(70, 0, 4, M, P));
		eq("immune mobs: nothing", false, MobRules.outcome(Profile.NONE, Level.FREEZING, false, 0, M).any());
	}

	// CSW-H16
	static void animals() {
		Outcome o = out(Kind.ANIMAL, Range.TEMPERATE, true, Level.COLD); // +1 after the pull
		eq("small +1: no breeding", true, o.noBreed);
		eq("small +1: not slowed", -1, o.slow);
		o = out(Kind.ANIMAL, Range.TEMPERATE, true, Level.FREEZING); // +2
		eq("small +2: slowed", 0, o.slow);
		eq("small +2: no damage", 0, o.damageEvery);
		o = out(Kind.ANIMAL, Range.WARM, true, Level.FREEZING); // -4 -> +3
		eq("small +3: 1 heart every 10 s", 200, o.damageEvery);
		near("small +3: 2 damage", 2, o.damage);
		eq("small +3 cold: frost damage", true, o.cold);
		o = MobRules.outcome(pr(Kind.ANIMAL, Range.WARM, true), Level.FREEZING, true, 0, M);
		eq("pets never damaged", 0, o.damageEvery);
		eq("pets still slowed", 0, o.slow);
		o = out(Kind.ANIMAL, Range.TEMPERATE, false, Level.COLD);
		eq("large +1: nothing", false, o.any());
		o = out(Kind.ANIMAL, Range.TEMPERATE, false, Level.FREEZING);
		eq("large +2: no breeding", true, o.noBreed);
		eq("large +2: slowed", 0, o.slow);
		o = out(Kind.ANIMAL, Range.WARM, false, Level.FREEZING);
		eq("large +3: slowed, no damage", 0, o.damageEvery);
		o = out(Kind.WATER, Range.TEMPERATE, false, Level.CHILLY);
		eq("water +1: nothing", false, o.any());
		o = out(Kind.WATER, Range.TEMPERATE, false, Level.FREEZING);
		eq("water +3: slowed, no breeding", true, o.noBreed && o.slow == 0);
		eq("water +3: never damaged", 0, o.damageEvery);
		o = out(Kind.VILLAGER, Range.TEMPERATE, false, Level.CHILLY);
		eq("villager +1: nothing", false, o.any());
		o = out(Kind.VILLAGER, Range.TEMPERATE, false, Level.COLD);
		eq("villager +2: slowed, no breeding", true, o.noBreed && o.slow == 0 && o.damageEvery == 0);
		o = out(Kind.VILLAGER, Range.TEMPERATE, false, Level.BURNING);
		eq("villager +3: heat damage every 10 s", true, o.damageEvery == 200 && !o.cold);
		o = out(Kind.GENERIC, Range.TEMPERATE, false, Level.FREEZING);
		eq("generic +3: slowed, weak, no damage", true, o.slow == 1 && o.weak == 0 && o.damageEvery == 0);
	}

	// CSW-H17
	static void undead() {
		Outcome o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.CHILLY);
		eq("skeleton chilly: nothing", false, o.any());
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.COLD);
		eq("skeleton cold: slowed, worse aim, may turn", true, o.slow == 0 && o.worseAim && o.convert == 1 && !o.extreme);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.FREEZING);
		eq("skeleton freezing: turns after 30 s", true, o.extreme);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.BURNING);
		eq("warm skeletons unaffected", false, o.any());
		o = out(Kind.ZOMBIE, Range.TEMPERATE, false, Level.COLD);
		eq("zombie cold: slow, weak, Frostbitten side", true, o.slow == 0 && o.weak == 0 && o.convert == 1);
		o = out(Kind.ZOMBIE, Range.TEMPERATE, false, Level.HOT);
		eq("zombie hot: slow, weak, husk side", true, o.slow == 0 && o.weak == 0 && o.convert == -1 && !o.extreme);
		o = out(Kind.ZOMBIE, Range.TEMPERATE, false, Level.BURNING);
		eq("zombie burning: turns after 30 s", true, o.extreme);
		near("5% a minute = per 40-tick reading", 1 - Math.pow(0.95, 40 / 1200.0), MobParams.perReading(0.05, 40));
		double stay = Math.pow(1 - MobParams.perReading(0.05, 40), 30);
		near("30 readings (one minute) leave 95%", 0.95, stay);
	}

	// CSW-H18
	static void nether() {
		eq("fire: burning fine", false, out(Kind.FIRE, Range.HOT, false, Level.BURNING).any());
		eq("fire: hot fine", false, out(Kind.FIRE, Range.HOT, false, Level.HOT).any());
		Outcome o = out(Kind.FIRE, Range.HOT, false, Level.WARM);
		eq("fire: warm slowed", true, o.slow == 0 && o.weak == -1);
		o = out(Kind.FIRE, Range.HOT, false, Level.COMFORTABLE);
		eq("fire: comfortable slowed and weak", true, o.slow == 0 && o.weak == 0);
		o = out(Kind.FIRE, Range.HOT, false, Level.CHILLY);
		eq("fire: chilly very slow and weak", true, o.slow == 2 && o.weak == 0 && o.damageEvery == 0);
		o = out(Kind.FIRE, Range.HOT, false, Level.COLD);
		eq("fire: cold 1 heart / 10 s at 2x each -> 4 every 100", true, o.damage == 4 && o.damageEvery == 100 && o.cold);
		o = out(Kind.FIRE, Range.HOT, false, Level.FREEZING);
		eq("fire: freezing 1 heart / 5 s at 2x each -> 4 every 50", true, o.damage == 4 && o.damageEvery == 50);
		o = out(Kind.HEAT, Range.HOT, false, Level.BURNING);
		eq("heat: burning 1.5x -> 3 every 133, heat", true, o.damage == 3 && o.damageEvery == 133 && !o.cold);
		eq("heat: hot fine", false, out(Kind.HEAT, Range.HOT, false, Level.HOT).any());
		eq("heat: warm fine", false, out(Kind.HEAT, Range.HOT, false, Level.WARM).any());
		o = out(Kind.HEAT, Range.HOT, false, Level.COMFORTABLE);
		eq("heat: comfortable slowed", true, o.slow == 0 && o.weak == -1);
		o = out(Kind.HEAT, Range.HOT, false, Level.CHILLY);
		eq("heat: chilly slowed and weak", true, o.slow == 0 && o.weak == 0);
		o = out(Kind.HEAT, Range.HOT, false, Level.COLD);
		eq("heat: cold very slow and weak, no damage", true, o.slow == 2 && o.weak == 0 && o.damageEvery == 0);
		o = out(Kind.HEAT, Range.HOT, false, Level.FREEZING);
		eq("heat: freezing 3 every 133, frost", true, o.damage == 3 && o.damageEvery == 133 && o.cold);
		eq("flesh: burning heat does nothing", false, out(Kind.FLESH, Range.WARM, false, Level.BURNING).any());
		o = out(Kind.FLESH, Range.WARM, false, Level.COMFORTABLE);
		eq("flesh: comfortable slow and weak", true, o.slow == 0 && o.weak == 0);
		o = out(Kind.FLESH, Range.WARM, false, Level.COLD);
		eq("flesh: growing (cold Slowness III, Weakness II)", true, o.slow == 2 && o.weak == 1 && o.damageEvery == 0);
		o = out(Kind.FLESH, Range.WARM, false, Level.FREEZING);
		eq("flesh: freezing frost damage", true, o.damageEvery == 133 && o.cold);
	}

	// CSW-H19
	static void slimesCreepersBugs() {
		double[] slime = {0, 0.5, 0.75, 1, 1.1, 1.25, 1.5};
		double[] magma = {0, 0, 0.25, 0.5, 0.75, 1, 1.25};
		double[] creeper = {0.25, 0.5, 0.75, 1, 1.5, 2.25, 3};
		for (Level l : Level.values()) {
			near("slime jump at " + l.id(), slime[l.ordinal()], out(Kind.SLIME, Range.TEMPERATE, false, l).jump);
			near("magma jump at " + l.id(), magma[l.ordinal()], out(Kind.MAGMA_CUBE, Range.HOT, false, l).jump);
			near("creeper knockback at " + l.id(), creeper[l.ordinal()], out(Kind.CREEPER, Range.TEMPERATE, false, l).knockback);
		}
		near("hot slimes split 10%/min", 0.10, out(Kind.SLIME, Range.TEMPERATE, false, Level.HOT).split);
		near("burning slimes split 30%/min", 0.30, out(Kind.SLIME, Range.TEMPERATE, false, Level.BURNING).split);
		near("warm slimes do not split", 0, out(Kind.SLIME, Range.TEMPERATE, false, Level.WARM).split);
		Outcome o = MobRules.outcome(pr(Kind.MAGMA_CUBE, Range.HOT, false), Level.FREEZING, false, 2, M);
		eq("freezing magma cube (size 2) hurt", true, o.damageEvery > 0 && o.cold);
		o = MobRules.outcome(pr(Kind.MAGMA_CUBE, Range.HOT, false), Level.FREEZING, false, 1, M);
		eq("the smallest is not", 0, o.damageEvery);
		o = out(Kind.BUG, Range.TEMPERATE, false, Level.CHILLY);
		eq("bug chilly: Slowness I, Weakness I", true, o.slow == 0 && o.weak == 0);
		o = out(Kind.BUG, Range.TEMPERATE, false, Level.COLD);
		eq("bug cold: Slowness III, Weakness II", true, o.slow == 2 && o.weak == 1);
		o = out(Kind.BUG, Range.TEMPERATE, false, Level.FREEZING);
		eq("bug freezing: barely move or bite", true, o.slow >= 4 && o.weak >= 3);
		o = out(Kind.BUG, Range.TEMPERATE, false, Level.BURNING);
		eq("bug burning: Slowness I", true, o.slow == 0 && o.weak == -1);
		eq("bug hot: nothing", false, out(Kind.BUG, Range.TEMPERATE, false, Level.HOT).any());
	}

	// CSW-H20
	static void spawn() {
		Profile villager = pr(Kind.VILLAGER, Range.TEMPERATE, false);
		double cap = MobRules.acclimationCap(villager, true, M);
		near("villager cap", 45, cap);
		near("raider cap", 30, MobRules.acclimationCap(villager, false, M));
		near("animal cap", 30, MobRules.acclimationCap(pr(Kind.ANIMAL, Range.TEMPERATE, false), false, M));
		near("no cap for zombies", 0, MobRules.acclimationCap(pr(Kind.ZOMBIE, Range.TEMPERATE, false), false, M));
		// snowy village (frozen 17.5 all year): shift -32.5 without gear
		double bare = MobRules.spawnShift(villager, P.frozen, P.frozen, cap, 0, P);
		near("frozen village: -32.5", -32.5, bare);
		double dressed = MobRules.spawnShift(villager, P.frozen, P.frozen, cap, 3 * M.gearPoints, P);
		near("three pieces of leather replace 22.5 of it", -10, dressed);
		// worst night: frozen 17.5 - 15 (night) - 30 (blizzard) clamps to 0; felt stays above cold's bottom edge
		double feltBare = MobRules.felt(0, bare, 0, M, P);
		double feltDressed = MobRules.felt(0, dressed, 3, M, P);
		eq("bare villager survives the worst frozen night", true, TempScale.levelOf(feltBare, P).ordinal() >= Level.COLD.ordinal());
		eq("dressed villager the same", true, TempScale.levelOf(feltDressed, P).ordinal() >= Level.COLD.ordinal());
		double extreme = MobRules.spawnShift(villager, P.extremeCold, P.extremeCold, cap, 0, P);
		near("extreme cold capped at -45", -45, extreme);
		double desert = MobRules.spawnShift(villager, P.arid, P.arid, cap, 0, P);
		near("desert village: +32.5", 32.5, desert);
		eq("desert noon (100) felt warm, not burning", Level.WARM, TempScale.levelOf(MobRules.felt(100, desert, 0, M, P), P));
		near("temperate village: year middle 50 -> 0", 0, MobRules.spawnShift(villager, 32.5, 67.5, cap, 0, P));
		near("warm max of temperate", 67.5, MobRules.maxBase(TempCurves.Climate.TEMPERATE, P));
		near("polar bear in frozen: -17.5 toward its own cold middle", -17.5,
				MobRules.spawnShift(pr(Kind.ANIMAL, Range.COLD, false), P.frozen, P.frozen, 30, 0, P));
		eq("leather: boots roll 0.95 -> none", "[false, false, false]", java.util.Arrays.toString(MobRules.villagerLeather(0.95, 0.1, M)));
		eq("leather: boots and chest", "[true, true, false]", java.util.Arrays.toString(MobRules.villagerLeather(0.1, 0.1, M)));
		eq("leather: boots and legs", "[true, false, true]", java.util.Arrays.toString(MobRules.villagerLeather(0.1, 0.5, M)));
		eq("leather: boots, chest and legs", "[true, true, true]", java.util.Arrays.toString(MobRules.villagerLeather(0.1, 0.9, M)));
		eq("cold climates", true, MobRules.coldClimate(TempCurves.Climate.FROZEN) && !MobRules.coldClimate(TempCurves.Climate.TEMPERATE));
	}

	// CSW-H21
	static void table(Path csv) throws Exception {
		List<String> lines = Files.readAllLines(csv);
		eq("header", "entity,kind,range,size,basis,spawns,note", lines.get(0));
		int bad = 0;
		java.util.Set<String> ids = new java.util.HashSet<>();
		for (String line : lines.subList(1, lines.size())) {
			String[] f = line.split(",", -1);
			Profile p = f.length >= 4 ? Profile.parse(f[1], f[2], f[3]) : null;
			if (p == null) {
				bad++;
				fail("row does not parse: " + line);
			}
			ids.add(f[0]);
		}
		eq("every row parses", 0, bad);
		for (String need : new String[] {"minecraft:zombie", "minecraft:skeleton", "minecraft:villager", "minecraft:blaze",
				"minecraft:piglin", "minecraft:slime", "minecraft:magma_cube", "minecraft:creeper", "minecraft:spider",
				"minecraft:enderman", "minecraft:phantom", "minecraft:iron_golem", "minecraft:wither", "minecraft:cow"}) {
			eq("table has " + need, true, ids.contains(need));
		}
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
