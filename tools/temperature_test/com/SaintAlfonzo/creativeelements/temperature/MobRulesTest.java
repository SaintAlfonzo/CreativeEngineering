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
 * flesh, H19 slimes, magma cubes, creepers, bugs, H20 spawn acclimation and leather, H21 the mob table, H36 frozen kind,
 * creepers, level effects, cooling clothing, H37 the reading interval (rows temperature #76, #78, #79, #82, #83).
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
		witchHats();
		raiderGear();
		frozenAndCreepers();
		interval();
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

	// CSW-H16 (level effects since row temperature #78)
	static void animals() {
		Outcome o = out(Kind.ANIMAL, Range.TEMPERATE, true, Level.COLD); // +1 after the pull
		eq("small +1: no breeding", true, o.noBreed);
		eq("small +1: chilly level effect", Level.CHILLY, o.effect);
		o = out(Kind.ANIMAL, Range.TEMPERATE, true, Level.FREEZING); // +2
		eq("small +2: cold level effect", Level.COLD, o.effect);
		eq("small +2: no damage", 0, o.damageEvery);
		o = out(Kind.ANIMAL, Range.WARM, true, Level.FREEZING); // -4 -> +3
		eq("small +3: 1 heart every 10 s", 200, o.damageEvery);
		near("small +3: 2 damage", 2, o.damage);
		eq("small +3 cold: frost damage", true, o.cold);
		o = MobRules.outcome(pr(Kind.ANIMAL, Range.WARM, true), Level.FREEZING, true, 0, M);
		eq("pets never damaged", 0, o.damageEvery);
		eq("pets still feel freezing", Level.FREEZING, o.effect);
		o = out(Kind.ANIMAL, Range.TEMPERATE, false, Level.COLD);
		eq("large +1: chilly effect, breeds", true, o.effect == Level.CHILLY && !o.noBreed);
		o = out(Kind.ANIMAL, Range.TEMPERATE, false, Level.FREEZING);
		eq("large +2: no breeding", true, o.noBreed);
		o = out(Kind.ANIMAL, Range.WARM, false, Level.FREEZING);
		eq("large +3: freezing effect, no damage", true, o.effect == Level.FREEZING && o.damageEvery == 0);
		o = out(Kind.WATER, Range.TEMPERATE, false, Level.COMFORTABLE);
		eq("water comfortable: nothing", false, o.any());
		o = out(Kind.WATER, Range.TEMPERATE, false, Level.FREEZING);
		eq("water +3: no breeding", true, o.noBreed);
		eq("water +3: never damaged", 0, o.damageEvery);
		o = out(Kind.VILLAGER, Range.TEMPERATE, false, Level.CHILLY);
		eq("villager +1: chilly effect only", true, o.effect == Level.CHILLY && !o.noBreed && o.damageEvery == 0);
		o = out(Kind.VILLAGER, Range.TEMPERATE, false, Level.COLD);
		eq("villager +2: no breeding, no damage", true, o.noBreed && o.damageEvery == 0);
		o = out(Kind.VILLAGER, Range.TEMPERATE, false, Level.BURNING);
		eq("villager +3: heat damage every 10 s", true, o.damageEvery == 200 && !o.cold);
		o = out(Kind.GENERIC, Range.TEMPERATE, false, Level.FREEZING);
		eq("generic +3: freezing effect and frost damage, no old slow or weak", true,
				o.effect == Level.FREEZING && o.damageEvery == 200 && o.cold && o.slow == -1 && o.weak == -1);
		o = out(Kind.GENERIC, Range.TEMPERATE, false, Level.WARM);
		eq("generic +1 hot side: warm effect (speed trade-off)", Level.WARM, o.effect);
	}

	// CSW-H17 (conversions by felt level since row temperature #82)
	static void undead() {
		Outcome o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.CHILLY);
		eq("skeleton chilly: chilly effect, no turning", true, o.effect == Level.CHILLY && o.convert == 0 && !o.worseAim);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.COLD);
		eq("skeleton cold: worse aim, turns into a stray in a minute", true, o.worseAim && o.convert == 1 && !o.extreme);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.FREEZING);
		eq("skeleton freezing: turns in 10 s", true, o.extreme && o.convert == 1);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.HOT);
		eq("skeleton hot: turns into a Parched", true, o.convert == -1 && !o.extreme && !o.worseAim);
		o = out(Kind.ZOMBIE, Range.TEMPERATE, false, Level.COLD);
		eq("zombie cold: Frostbitten side", true, o.convert == 1 && o.effect == Level.COLD);
		o = out(Kind.ZOMBIE, Range.TEMPERATE, false, Level.HOT);
		eq("zombie hot: husk side", true, o.convert == -1 && !o.extreme);
		o = out(Kind.ZOMBIE, Range.TEMPERATE, false, Level.BURNING);
		eq("zombie burning: extreme", true, o.extreme);
		double pr = 0;
		for (int i = 0; i < 19; i++) pr = MobRules.convertProgress(pr, 60, false, M);
		eq("cold: not turned after 57 s", true, pr < 1);
		pr = MobRules.convertProgress(pr, 60, false, M);
		eq("cold: turned at 60 s", true, pr >= 1 - 1e-9);
		pr = 0;
		for (int i = 0; i < 3; i++) pr = MobRules.convertProgress(pr, 60, true, M);
		eq("freezing: not at 9 s", true, pr < 1);
		pr = MobRules.convertProgress(pr, 60, true, M);
		eq("freezing: turned by 12 s", true, pr >= 1);
		near("5% a minute = per 40-tick reading", 1 - Math.pow(0.95, 40 / 1200.0), MobParams.perReading(0.05, 40));
	}

	// CSW-H36 frozen kind, creepers, generic effects, water mobs (rows temperature #76, #78, #79)
	static void frozenAndCreepers() {
		Profile frozen = pr(Kind.FROZEN, Range.TEMPERATE, false);
		eq("frozen: freezing feels comfortable", Level.COMFORTABLE, MobRules.effective(frozen, Level.FREEZING, M));
		eq("frozen: chilly feels comfortable", Level.COMFORTABLE, MobRules.effective(frozen, Level.CHILLY, M));
		eq("frozen: comfortable feels hot", Level.HOT, MobRules.effective(frozen, Level.COMFORTABLE, M));
		eq("frozen: warm feels burning", Level.BURNING, MobRules.effective(frozen, Level.WARM, M));
		eq("frozen: burning feels burning", Level.BURNING, MobRules.effective(frozen, Level.BURNING, M));
		Outcome o = MobRules.outcome(frozen, Level.FREEZING, false, 0, M);
		eq("frozen at freezing: nothing", false, o.any());
		o = MobRules.outcome(frozen, Level.WARM, false, 0, M);
		eq("frozen at warm: burning effect and heat damage", true, o.effect == Level.BURNING && o.damageEvery == 200 && !o.cold);
		Profile creeper = pr(Kind.CREEPER, Range.TEMPERATE, false);
		eq("creeper burning: acclimated", Level.COMFORTABLE, MobRules.effective(creeper, Level.BURNING, M));
		eq("creeper chilly: acclimated", Level.COMFORTABLE, MobRules.effective(creeper, Level.CHILLY, M));
		eq("creeper cold acts as chilly", Level.CHILLY, MobRules.effective(creeper, Level.COLD, M));
		eq("creeper freezing acts as cold", Level.COLD, MobRules.effective(creeper, Level.FREEZING, M));
		eq("creeper freezing: no damage", 0, MobRules.outcome(creeper, Level.FREEZING, false, 0, M).damageEvery);
		eq("fire family keeps its table (no level effect)", null, out(Kind.FIRE, Range.HOT, false, Level.COLD).effect);
		eq("frozen kind parses", Kind.FROZEN, Kind.parse("frozen"));
		near("cooling clothing helps on the hot side", 80 - 2 * M.gearPoints, MobRules.felt(80, 0, 0, 2, M, P));
		near("cooling clothing never below comfortable's middle", 50, MobRules.felt(55, 0, 0, 4, M, P));
		near("cooling clothing no help on the cold side", 30, MobRules.felt(30, 0, 0, 4, M, P));
		eq("desert clothes in dry", "desert", MobRules.hotClothes(TempCurves.Climate.DRY));
		eq("savanna clothes in tropical", "savanna", MobRules.hotClothes(TempCurves.Climate.TROPICAL));
		eq("none in temperate", null, MobRules.hotClothes(TempCurves.Climate.TEMPERATE));
	}

	// CSW-H37 reading interval (row temperature #83, CS-78)
	static void interval() {
		eq("defaults 300 and 60", true, M.intervalCalm == 300 && M.intervalNear == 60);
		Profile zombie = pr(Kind.ZOMBIE, Range.TEMPERATE, false);
		eq("calm comfortable zombie: 15 s", 300, MobRules.nextInterval(MobRules.outcome(zombie, Level.COMFORTABLE, false, 0, M), false, M));
		eq("chilly zombie: 15 s", 300, MobRules.nextInterval(MobRules.outcome(zombie, Level.CHILLY, false, 0, M), false, M));
		eq("cold zombie: 3 s", 60, MobRules.nextInterval(MobRules.outcome(zombie, Level.COLD, false, 0, M), false, M));
		eq("near a source: 3 s", 60, MobRules.nextInterval(MobRules.outcome(zombie, Level.COMFORTABLE, false, 0, M), true, M));
		Profile blaze = pr(Kind.FIRE, Range.HOT, false);
		eq("hurt blaze: 3 s", 60, MobRules.nextInterval(MobRules.outcome(blaze, Level.COLD, false, 0, M), false, M));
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
		near("villager cap (CS-75)", 30, cap);
		near("raider cap", 30, MobRules.acclimationCap(villager, false, M));
		near("animal cap (CS-75)", 45, MobRules.acclimationCap(pr(Kind.ANIMAL, Range.TEMPERATE, false), false, M));
		near("no cap for frozen mobs", 0, MobRules.acclimationCap(pr(Kind.FROZEN, Range.TEMPERATE, false), false, M));
		near("no cap for zombies", 0, MobRules.acclimationCap(pr(Kind.ZOMBIE, Range.TEMPERATE, false), false, M));
		// snowy village (frozen 17.5 all year): shift -32.5 without gear
		double bare = MobRules.spawnShift(villager, P.frozen, P.frozen, cap, 0, P);
		near("frozen village: -32.5 capped at -30", -30, bare);
		double dressed = MobRules.spawnShift(villager, P.frozen, P.frozen, cap, 3 * M.gearPoints, P);
		near("three pieces of leather replace 22.5 of it", -10, dressed);
		// worst night: frozen 17.5 - 15 (night) - 30 (blizzard) clamps to 0; felt stays above cold's bottom edge
		double feltBare = MobRules.felt(0, bare, 0, M, P);
		double feltDressed = MobRules.felt(0, dressed, 3, M, P);
		eq("bare villager survives the worst frozen night", true, TempScale.levelOf(feltBare, P).ordinal() >= Level.COLD.ordinal());
		eq("dressed villager the same", true, TempScale.levelOf(feltDressed, P).ordinal() >= Level.COLD.ordinal());
		double extreme = MobRules.spawnShift(villager, P.extremeCold, P.extremeCold, cap, 0, P);
		near("extreme cold capped at -30", -30, extreme);
		double desert = MobRules.spawnShift(villager, P.arid, P.arid, cap, 0, P);
		near("desert village: +32.5 capped at +30", 30, desert);
		near("desert clothes replace 22.5 of it", 10, MobRules.spawnShift(villager, P.arid, P.arid, cap, 0, 3 * M.gearPoints, P));
		eq("desert noon (100) felt warm, not burning", Level.WARM, TempScale.levelOf(MobRules.felt(100, desert, 0, M, P), P));
		near("temperate village: year middle 50 -> 0", 0, MobRules.spawnShift(villager, 32.5, 67.5, cap, 0, P));
		near("warm max of temperate", 67.5, MobRules.maxBase(TempCurves.Climate.TEMPERATE, P));
		near("polar bear in frozen: -17.5 toward its own cold middle", -17.5,
				MobRules.spawnShift(pr(Kind.ANIMAL, Range.COLD, false), P.frozen, P.frozen, 45, 0, P));
		eq("leather: boots roll 0.95 -> none", "[false, false, false]", java.util.Arrays.toString(MobRules.villagerLeather(0.95, 0.1, M)));
		eq("leather: boots and chest", "[true, true, false]", java.util.Arrays.toString(MobRules.villagerLeather(0.1, 0.1, M)));
		eq("leather: boots and legs", "[true, false, true]", java.util.Arrays.toString(MobRules.villagerLeather(0.1, 0.5, M)));
		eq("leather: boots, chest and legs", "[true, true, true]", java.util.Arrays.toString(MobRules.villagerLeather(0.1, 0.9, M)));
		eq("cold climates", true, MobRules.coldClimate(TempCurves.Climate.FROZEN) && !MobRules.coldClimate(TempCurves.Climate.TEMPERATE));
	}

	// CSW-H21
	/** Witch hats (temperature #81, CS-75, CS-147): copper and steel helmet defense, the magic cut, enchantability. */
	static void witchHats() {
		eq("apprentice hat defense", 2, com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.APPRENTICE_DEFENSE);
		eq("master hat defense", 2, com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.MASTER_DEFENSE);
		eq("apprentice enchantability", 3, com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.APPRENTICE_ENCHANTABILITY);
		eq("master enchantability", 8, com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.MASTER_ENCHANTABILITY);
		near("apprentice: 10 magic -> 9", 9.0, com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.magicDamage(10.0F,
				com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.APPRENTICE_MAGIC_CUT));
		near("master: 8 magic -> 6", 6.0, com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.magicDamage(8.0F,
				com.SaintAlfonzo.creativeelements.mobs.witchhat.WitchHatRules.MASTER_MAGIC_CUT));
	}

	// CSW-H38
	/** Raider cold gear (temperature #80, CS-75, CS-150): cloth slots and colors, robes, witches never a helmet. */
	static void raiderGear() {
		var p = MobRules.raiderGear("minecraft:pillager", true);
		eq("pillager pieces", 3, p.size());
		eq("pillager chest color", 0x391E1E, p.get(1).color());
		eq("vindicator: no boots", 2, MobRules.raiderGear("minecraft:vindicator", true).size());
		eq("evoker robe", "immersive_armors:robe_chestplate", MobRules.raiderGear("minecraft:evoker", true).get(0).item());
		eq("illusioner robe legs", "immersive_armors:robe_leggings", MobRules.raiderGear("minecraft:illusioner", true).get(1).item());
		for (var g : MobRules.raiderGear("minecraft:witch", true)) {
			eq("witch never a helmet", false, g.slot().equals("head"));
			eq("witch purple", 0x30174D, g.color());
		}
		eq("not cold: nothing", 0, MobRules.raiderGear("minecraft:pillager", false).size());
		eq("other mob: nothing", 0, MobRules.raiderGear("minecraft:zombie", true).size());
	}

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
		for (String line : lines) {
			if (line.startsWith("minecraft:stray,") || line.startsWith("minecraft:snow_golem,") || line.startsWith("frostbittenbackport:frostbitten,")) {
				eq("frozen kind (CS-74): " + line.split(",")[0], "frozen", line.split(",")[1]);
			}
		}
	}

	static void eq(String what, Object want, Object got) {
		if (java.util.Objects.equals(want, got)) oks++;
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
