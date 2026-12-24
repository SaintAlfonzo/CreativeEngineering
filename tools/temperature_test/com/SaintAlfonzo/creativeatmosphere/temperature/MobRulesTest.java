// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Outcome;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Profile;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Range;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * Headless checks of the phase 6 mob rules (plan_cold_sweat.md 2.8, EX-10, EX-14; rows temperature #9, #21 to #25)
 * against the shipped defaults. Run by tools/test_temperature.sh (argument: the mob table CSV). Test ids: CSW-H15
 * ranges, readings and the animal pull, H16 animals, water mobs, villagers, pets, H17 undead, H18 Nether families and
 * flesh, H19 slimes, magma cubes, creepers, bugs, H20 spawn acclimation and leather, H21 the mob table, H36 frozen kind,
 * creepers, level effects, cooling clothing, H37 the reading interval (rows temperature #76, #78, #79, #82, #83), H54
 * magic humanoid Divine robes and the sun hat pool (CS-150, CS-186; rows #80, #79), H56 the flesh and heat scales and
 * their cues, with the player level effect at that level (CS-201, CS-211; rows #76, #78; replaces H52), H57 the warm
 * bug scale with its short hot band and the depth-acclimated cave centipede (CS-202, CS-212, CS-144; row #103;
 * replaces H53).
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
		tickSource();
		tickBlocking();
		frozenAndCreepers();
		interval();
		comfortSpans();
		warmBugs();
		robesAndHats();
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
		eq("cow at freezing -> -3 (R11: the pull no longer caps the cold side)", -3, MobRules.outside(cow, Level.FREEZING, M));
		eq("cow at cold -> -1", -1, MobRules.outside(cow, Level.COLD, M));
		eq("cow at burning -> +2", 2, MobRules.outside(cow, Level.BURNING, M));
		eq("polar bear (cold range) at cold -> 0", 0, MobRules.outside(bear, Level.COLD, M));
		eq("polar bear at warm -> +1", 1, MobRules.outside(bear, Level.WARM, M));
		eq("zombie at freezing -> -3 (no pull)", -3, MobRules.outside(zombie, Level.FREEZING, M));
		near("animals drop time, feel height (R8)", 45, MobRules.reading(cow, 30, -15, 5, 50, false));
		near("zombies feel every factor", 30, MobRules.reading(zombie, 30, -15, 5, 50, false));
		// CSW-54: frozen peaks at night clamps the world to 0 (raw -25.9); animals drop time from the raw sum, keep height (R8)
		near("animals at the clamped end: raw less time", 0, MobRules.reading(cow, 0, -25.9, -15, -15, 4.1, false));
		near("animals at the clamped end, no height share", 4.1, MobRules.reading(cow, 0, -10.9, -15, 0, 4.1, false));
		eq("chicken there feels freezing", Level.FREEZING, TempScale.levelOf(MobRules.reading(cow, 0, -25.9, -15, -15, 4.1, false), P));
		near("zombies keep the clamped total", 0, MobRules.reading(zombie, 0, -25.9, -15, -15, 4.1, false));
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
		o = out(Kind.ANIMAL, Range.TEMPERATE, true, Level.FREEZING); // 3 too cold: no pull (R11)
		eq("small freezing: freezing level effect (R11)", Level.FREEZING, o.effect);
		eq("small freezing: frost damage (the biome check is AnimalFrost's)", 200, o.damageEvery);
		o = out(Kind.ANIMAL, Range.TEMPERATE, false, Level.FREEZING);
		eq("large freezing: freezing level, no damage", true, o.effect == Level.FREEZING && o.damageEvery == 0);
		o = out(Kind.ANIMAL, Range.TEMPERATE, true, Level.BURNING); // heat side unchanged: +2
		eq("small burning: hot level, no damage (heat unchanged)", true, o.effect == Level.HOT && o.damageEvery == 0);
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
		eq("frozen mobs: no sunburn in always cold biomes (temperature #151)", true, MobRules.noSunburn(MobRules.Kind.FROZEN, TempCurves.Climate.FROZEN, false, false));
		eq("frozen mobs: burn in a temperate summer", false, MobRules.noSunburn(MobRules.Kind.FROZEN, TempCurves.Climate.TEMPERATE, false, false));
		eq("frozen mobs: not in winter", true, MobRules.noSunburn(MobRules.Kind.FROZEN, TempCurves.Climate.TEMPERATE, true, false));
		eq("frozen mobs: burn in a desert winter", false, MobRules.noSunburn(MobRules.Kind.FROZEN, TempCurves.Climate.ARID, true, false));
		eq("frozen mobs: not while it snows", true, MobRules.noSunburn(MobRules.Kind.FROZEN, TempCurves.Climate.COLD, false, true));
		eq("zombies burn as always", false, MobRules.noSunburn(MobRules.Kind.ZOMBIE, TempCurves.Climate.FROZEN, true, true));
		eq("skeleton chilly: chilly effect, no turning, aim half worse (temperature #111)", true, o.effect == Level.CHILLY && o.convert == 0 && o.aim == 0.5);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.COLD);
		eq("skeleton cold: worse aim, turns into a stray in a minute", true, o.aim == 1 && o.convert == 1 && !o.extreme);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.FREEZING);
		eq("skeleton freezing: turns in 10 s", true, o.extreme && o.convert == 1);
		o = out(Kind.SKELETON, Range.TEMPERATE, false, Level.HOT);
		eq("skeleton hot: turns into a Parched", true, o.convert == -1 && !o.extreme && o.aim == 0);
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
		// heat and flesh since CS-211: the player level effect at the scale level (H56)
		eq("heat: burning fine (CS-201)", false, out(Kind.HEAT, Range.HOT, false, Level.BURNING).any());
		eq("heat: hot fine", false, out(Kind.HEAT, Range.HOT, false, Level.HOT).any());
		o = out(Kind.HEAT, Range.HOT, false, Level.WARM);
		eq("heat: warm -> chilly level effect, no 2.8 steps (CS-211)", true, o.effect == Level.CHILLY && o.slow == -1 && o.weak == -1);
		o = out(Kind.HEAT, Range.HOT, false, Level.COMFORTABLE);
		eq("heat: comfortable -> cold level effect, no damage", true, o.effect == Level.COLD && o.damageEvery == 0);
		for (Level l : new Level[] {Level.CHILLY, Level.COLD, Level.FREEZING}) {
			o = out(Kind.HEAT, Range.HOT, false, l);
			eq("heat: " + l.id() + " -> freezing level effect, frost damage as players", true,
					o.effect == Level.FREEZING && o.slow == -1 && o.damage == M.damage && o.damageEvery == M.damageTicks && o.cold);
		}
		eq("heat: pet at freezing not hurt", 0, MobRules.outcome(pr(Kind.HEAT, Range.HOT, false), Level.FREEZING, true, 0, M).damageEvery);
		o = out(Kind.FLESH, Range.WARM, false, Level.BURNING);
		eq("flesh: burning -> hot level effect, no damage (CS-211)", true, o.effect == Level.HOT && o.damageEvery == 0);
		eq("flesh: hot -> warm level effect", Level.WARM, out(Kind.FLESH, Range.WARM, false, Level.HOT).effect);
		o = out(Kind.FLESH, Range.WARM, false, Level.COMFORTABLE);
		eq("flesh: comfortable -> chilly level effect", true, o.effect == Level.CHILLY && o.slow == -1 && o.weak == -1);
		eq("flesh: chilly -> cold level effect", Level.COLD, out(Kind.FLESH, Range.WARM, false, Level.CHILLY).effect);
		o = out(Kind.FLESH, Range.WARM, false, Level.COLD);
		eq("flesh: cold -> freezing level effect and frost", true, o.effect == Level.FREEZING && o.damageEvery == M.damageTicks && o.cold);
		o = out(Kind.FLESH, Range.WARM, false, Level.FREEZING);
		eq("flesh: freezing frost damage", true, o.damageEvery == M.damageTicks && o.cold);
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
		// the 2.8 bug table: the depth-acclimated cave centipede only since CS-202 (warm bugs: H57)
		Profile centipede = Profile.parse("bug", "temperate", "depth");
		o = MobRules.outcome(centipede, Level.CHILLY, false, 0, M);
		eq("centipede chilly: Slowness I, Weakness I", true, o.slow == 0 && o.weak == 0);
		o = MobRules.outcome(centipede, Level.COLD, false, 0, M);
		eq("centipede cold: Slowness III, Weakness II", true, o.slow == 2 && o.weak == 1);
		o = MobRules.outcome(centipede, Level.FREEZING, false, 0, M);
		eq("centipede freezing: barely move or bite, no damage", true, o.slow >= 4 && o.weak >= 3 && o.damageEvery == 0);
		o = MobRules.outcome(centipede, Level.BURNING, false, 0, M);
		eq("centipede burning: no slowness (CS-217)", true, o.slow == -1 && o.weak == -1);
		eq("centipede hot: nothing", false, MobRules.outcome(centipede, Level.HOT, false, 0, M).any());
	}

	// CSW-H20
	static void spawn() {
		Profile villager = pr(Kind.VILLAGER, Range.TEMPERATE, false);
		double cap = MobRules.acclimationCap(villager, true, M);
		near("villager cap (row temperature #95, above raiders)", 45, cap);
		near("raider cap", 30, MobRules.acclimationCap(villager, false, M));
		near("animal cap (CS-75)", 45, MobRules.acclimationCap(pr(Kind.ANIMAL, Range.TEMPERATE, false), false, M));
		near("no cap for water mobs (row temperature #110: they read their home value)", 0, MobRules.acclimationCap(pr(Kind.WATER, Range.WARM, false), false, M));
		near("no cap for frozen mobs", 0, MobRules.acclimationCap(pr(Kind.FROZEN, Range.TEMPERATE, false), false, M));
		near("no cap for zombies", 0, MobRules.acclimationCap(pr(Kind.ZOMBIE, Range.TEMPERATE, false), false, M));
		// snowy village (frozen 17.5 all year): shift -32.5 without gear
		double bare = MobRules.spawnShift(villager, P.frozen, P.frozen, cap, 0, P);
		near("frozen village: -32.5 within the cap", -32.5, bare);
		double dressed = MobRules.spawnShift(villager, P.frozen, P.frozen, cap, 3 * M.gearPoints, P);
		near("three pieces of leather replace 22.5 of it", -10, dressed);
		// worst night: frozen 17.5 - 15 (night) - 30 (blizzard) clamps to 0; felt stays above cold's bottom edge
		double feltBare = MobRules.felt(0, bare, 0, M, P);
		double feltDressed = MobRules.felt(0, dressed, 3, M, P);
		eq("bare villager survives the worst frozen night", true, TempScale.levelOf(feltBare, P).ordinal() >= Level.COLD.ordinal());
		eq("dressed villager the same", true, TempScale.levelOf(feltDressed, P).ordinal() >= Level.COLD.ordinal());
		double extreme = MobRules.spawnShift(villager, P.extremeCold, P.extremeCold, cap, 0, P);
		near("extreme cold: -45 within the villager cap of 60", -45, extreme);
		double desert = MobRules.spawnShift(villager, P.arid, P.arid, cap, 0, P);
		near("desert village: +32.5 within the cap", 32.5, desert);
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
	/** Witch hats (temperature #81, CS-75, CS-147; gear-tuning #7, R75, D100): armor per hat, the magic cut, enchantability. */
	static void witchHats() {
		eq("novice hat defense", 1, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.APPRENTICE_DEFENSE);
		eq("gold hat defense", 2, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.GOLD_DEFENSE);
		eq("amethyst hat defense", 2, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.AMETHYST_DEFENSE);
		eq("diamond hat defense", 3, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.DIAMOND_DEFENSE);
		near("amethyst hat toughness", 1.0, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.AMETHYST_TOUGHNESS);
		near("diamond hat toughness", 2.0, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.DIAMOND_TOUGHNESS);
		eq("apprentice enchantability", 3, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.APPRENTICE_ENCHANTABILITY);
		eq("master enchantability", 8, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.MASTER_ENCHANTABILITY);
		near("apprentice: 10 magic -> 9", 9.0, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.magicDamage(10.0F,
				com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.APPRENTICE_MAGIC_CUT));
		near("master: 8 magic -> 6", 6.0, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.magicDamage(8.0F,
				com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.MASTER_MAGIC_CUT));
	}

	/** Which magic hits are ticks (row temperature #81): Poison and Wither; Instant Damage and other magic are one-off. */
	static void tickSource() {
		eq("wither", true, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.isTick(true, false, true, false));
		eq("poison tick", true, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.isTick(false, true, true, false));
		eq("instant damage", false, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.isTick(false, true, true, true));
		eq("magic outside an effect", false, com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.isTick(false, true, false, false));
	}

	/** Tick thinning (row temperature #94): a 25% cut blocks 1 of 4 ticks, a 10% cut 1 of 10. */
	static void tickBlocking() {
		for (float cut : new float[] {0.25F, 0.10F}) {
			float[] acc = new float[1];
			int blocked = 0, n = 100;
			for (int i = 0; i < n; i++) if (com.SaintAlfonzo.creativeatmosphere.mobs.witchhat.WitchHatRules.blockTick(acc, cut)) blocked++;
			eq("blocked ticks of 100 at cut " + cut, Math.round(cut * n), blocked);
		}
	}

	// CSW-H38
	/** Raider cold gear (temperature #80, CS-75, CS-150): cloth slots and colors, robes, witches never a helmet. */
	static void raiderGear() {
		var p = MobRules.humanoidGear("minecraft:pillager");
		eq("pillager pieces", 3, p.size());
		eq("pillager chest color", 0x391E1E, p.get(1).color());
		eq("vindicator boots match the chest", 0x3B3734, MobRules.humanoidGear("minecraft:vindicator").get(0).color());
		eq("vindicator pieces", 3, MobRules.humanoidGear("minecraft:vindicator").size());
		eq("evoker robe boots", "immersive_armors:robe_boots", MobRules.humanoidGear("minecraft:evoker").get(0).item());
		eq("evoker robe chest", "immersive_armors:robe_chestplate", MobRules.humanoidGear("minecraft:evoker").get(1).item());
		eq("illusioner robe legs dyed", 0x0E4B7E, MobRules.humanoidGear("minecraft:illusioner").get(2).color());
		eq("witch hat first", "creativeatmosphere:apprentice_witch_hat", MobRules.humanoidGear("minecraft:witch").get(0).item());
		for (var g : MobRules.humanoidGear("minecraft:witch")) {
			if (!g.slot().equals("head")) {
				eq("witch purple", 0x30174D, g.color());
				eq("witch robes", true, g.item().startsWith("immersive_armors:robe_"));
			}
		}
		var tr = MobRules.humanoidGear("minecraft:wandering_trader");
		eq("trader robes with a hood", 4, tr.size());
		eq("trader hood", "immersive_armors:robe_helmet", tr.get(0).item());
		eq("trader hood = chest color", tr.get(2).color(), tr.get(0).color());
		eq("trader legs = chest color", tr.get(2).color(), tr.get(3).color());
		eq("boots: plain entry", -1, MobRules.villagerColor("feet", false, 0.5, 0.0, 0.5, 0.5, 0.5));
		eq("boots: palette pair, no shift, no nudge", 0x835432, MobRules.villagerColor("feet", false, 0.5, 1.0 / 8 + 0.01, 0.0, 0.0, 0.5));
		eq("hsv red", 0xFF0000, MobRules.hsv(0, 1, 1));
		eq("chest: any color", MobRules.hsv(0.3, 0.7, 0.12 + 0.88 * 0.9), MobRules.villagerColor("chest", false, 0.9, 0.3, 0.7, 0.9, 0.0));
		int vivid = 0;
		java.util.Random rnd = new java.util.Random(7);
		for (int k = 0; k < 500; k++) {
			int c = MobRules.villagerColor("chest", true, rnd.nextDouble(), rnd.nextDouble(), rnd.nextDouble(), 0, 0);
			int mx = Math.max((c >> 16) & 255, Math.max((c >> 8) & 255, c & 255)), mn = Math.min((c >> 16) & 255, Math.min((c >> 8) & 255, c & 255));
			if (mx >= 127 && (mx - mn) >= 0.59 * mx) vivid++;
		}
		// row temperature #98: cold pool, Divine rates, job gear, first boot rolls
		eq("cold pool: low roll goat fur", "cold_sweat:goat_fur_boots", MobRules.coldPick("taiga", "feet", 0.1, 0));
		eq("cold pool: snowy head extra", "wardrobe:snowy_hood_covered_helmet", MobRules.coldPick("snowy", "head", 0.3, 0.2));
		eq("cold pool: taiga head extra", "alexsmobs:frontier_cap", MobRules.coldPick("taiga", "head", 0.3, 0.8));
		eq("cold pool: chest extra wool vest", "wardrobe:wool_vest_chestplate", MobRules.coldPick(null, "chest", 0.4, 0));
		eq("cold pool: legs have no extra", "leather", MobRules.coldPick(null, "legs", 0.4, 0));
		eq("cold pool: high roll leather", "leather", MobRules.coldPick("snowy", "head", 0.9, 0));
		// ruling R2 (row temperature #118): cold heads are an armor helmet 20% of the time, else a hat or hood
		eq("cold head: low roll goat fur helmet", "cold_sweat:goat_fur_helmet", MobRules.coldHead("snowy", true, 0.1, 0.2, 0));
		eq("cold head: low roll leather helmet", "leather", MobRules.coldHead("snowy", true, 0.1, 0.7, 0));
		eq("cold head: set hood", "set", MobRules.coldHead("snowy", true, 0.5, 0.3, 0));
		eq("cold head: snowy hat", "wardrobe:snow_fox_hat_helmet", MobRules.coldHead("snowy", true, 0.5, 0.9, 0.8));
		eq("cold head: no set head, taiga hat", "wardrobe:fox_hat_helmet", MobRules.coldHead("taiga", false, 0.5, 0.3, 0.2));
		{
			java.util.Random hr = new java.util.Random(11);
			int helmets = 0, n = 20000;
			for (int k = 0; k < n; k++) {
				String h = MobRules.coldHead("snowy", true, hr.nextDouble(), hr.nextDouble(), hr.nextDouble());
				if (h.equals("leather") || h.endsWith("goat_fur_helmet")) helmets++;
			}
			near("cold head: armor helmet rate 20% (R2)", 0.2, Math.round(helmets * 100.0 / n) / 100.0);
		}
		near("divine: chest 0.5%", 0.005, MobRules.divineChance("chestplate"));
		near("divine: boots 5%", 0.05, MobRules.divineChance("boots"));
		eq("job gear: fletcher hat only (no belt, CS-180)", 1, MobRules.jobGear("fletcher").size());
		eq("job gear: nitwit flower crown first", MobRules.ANY_FLOWER_CROWN, MobRules.jobGear("nitwit").get(0).item());
		eq("undead hat: cold pool", "wardrobe:fox_hat_helmet", MobRules.undeadHat(true, false, 0.9, 0.0));
		eq("undead hat: dry sun hat", "alexsmobs:sombrero", MobRules.undeadHat(false, true, 0.1, 0.0));
		eq("undead hat: temperate last is a crown", MobRules.ANY_FLOWER_CROWN, MobRules.undeadHat(false, false, 0.1, 0.99));
		eq("undead chest: hot chiton", "wardrobe:chiton", MobRules.undeadChest(false, true, 0.2, 0));
		eq("undead chest: cold vest", "wardrobe:wool_vest_chestplate", MobRules.undeadChest(true, false, 0.2, 0));
		eq("undead: stray dresses", true, MobRules.undeadDresses("minecraft:stray"));
		eq("undead: wither skeleton does not", false, MobRules.undeadDresses("minecraft:wither_skeleton"));
		eq("undead: frostbitten dresses", true, MobRules.undeadDresses("frostbittenbackport:frostbitten",
				"frostbittenbackport:frostbitten", "frostbittenbackport:parched"));
		eq("undead: parched dresses", true, MobRules.undeadDresses("frostbittenbackport:parched",
				"frostbittenbackport:frostbitten", "frostbittenbackport:parched"));
		eq("job gear: unknown job none", 0, MobRules.jobGear("mca:guard").size());
		near("boots first roll: always cold 75%", 0.75, MobRules.COLD_LEATHER_BOOTS);
		near("boots first roll: prismarine 25%", 0.25, MobRules.PRISMARINE_BOOTS);
		eq("pieces: 32.5 cold at 7.5 -> 4", 4, MobRules.villagerPieceCount(32.5, 7.5, 0.0));
		eq("pieces: 10 points, low roll -> 1", 1, MobRules.villagerPieceCount(10, 7.5, 0.0));
		eq("pieces: 10 points, high roll -> 2", 2, MobRules.villagerPieceCount(10, 7.5, 0.9));
		eq("pieces: comfortable biome -> 0", 0, MobRules.villagerPieceCount(0, 7.5, 0.9));
		eq("slots: boots first", "[feet, chest]", MobRules.villagerSlots(2, 0.1).toString());
		eq("slots: legs before chest", "[feet, legs, chest]", MobRules.villagerSlots(3, 0.9).toString());
		eq("set: snowy wins", "snowy", MobRules.biomeSet(true, true, false, TempCurves.Climate.COLD));
		eq("set: jungle", "jungle", MobRules.biomeSet(false, false, true, TempCurves.Climate.TROPICAL));
		eq("set: desert by climate", "desert", MobRules.biomeSet(false, false, false, TempCurves.Climate.DRY));
		eq("always cold: frozen", true, MobRules.alwaysCold(TempCurves.Climate.FROZEN));
		eq("always cold: not plain cold", false, MobRules.alwaysCold(TempCurves.Climate.COLD));
		near("prismarine boots 25%", 0.25, MobRules.PRISMARINE_BOOTS);
		eq("jungle has no hat", false, MobRules.setHas("jungle", "head"));
		eq("taiga has a hat", true, MobRules.setHas("taiga", "head"));
		int[] one = MobRules.clericColors(0.1, 0.2, 0.5, 0.5, 0.5);
		eq("cleric one color", true, one[0] == one[1] && one[1] == one[2] && one[2] == one[3]);
		int[] tb = MobRules.clericColors(0.5, 0.2, 0.5, 0.5, 0.5);
		eq("cleric top/bottom", true, tb[0] == tb[1] && tb[2] == tb[3] && tb[0] != tb[2]);
		int[] hb = MobRules.clericColors(0.9, 0.2, 0.5, 0.5, 0.5);
		eq("cleric hood and boots / chest and legs", true, hb[0] == hb[3] && hb[1] == hb[2] && hb[0] != hb[1]);
		eq("robes always vibrant (saturation >= 0.6, value >= 0.5)", 500, vivid);
		eq("trader not hostile", false, MobRules.hostileHumanoid("minecraft:wandering_trader"));
		eq("pillager hostile", true, MobRules.hostileHumanoid("minecraft:pillager"));
		near("hat drop 5%", 0.05, MobRules.WITCH_HAT_DROP_CHANCE);
		eq("other mob: nothing", 0, MobRules.humanoidGear("minecraft:zombie").size());
		TempParams tp = new TempParams();
		double c = TempScale.comfortableCenter(tp);
		near("trader pull: one step toward comfortable", 7.5, MobRules.traderPull(0, c + 40, 90, 7.5, tp));
		near("trader pull: stops at the want", 40, MobRules.traderPull(35, c + 40, 90, 7.5, tp));
		near("trader pull: capped", 90, MobRules.traderPull(88, c + 200, 90, 7.5, tp));
		eq("least pieces: 60 cold over a cap of 45 -> 2", 2, MobRules.villagerLeastPieces(-60, 45, 7.5));
		eq("least pieces: inside the cap -> 0", 0, MobRules.villagerLeastPieces(-40, 45, 7.5));
		eq("least pieces: at most 4", 4, MobRules.villagerLeastPieces(90, 45, 7.5));
		eq("soaked: villager in cold water", true, MobRules.soaked(MobRules.Profile.parse("villager", "", ""), true, 10, tp));
		eq("soaked: not on land", false, MobRules.soaked(MobRules.Profile.parse("villager", "", ""), false, 10, tp));
		eq("soaked: not in warm water", false, MobRules.soaked(MobRules.Profile.parse("villager", "", ""), true, c + 5, tp));
		eq("soaked: animals keep theirs", false, MobRules.soaked(MobRules.Profile.parse("animal", "", ""), true, 10, tp));
		eq("villagers acclimate more than raiders", true, M.villagerAcclimation > M.raiderAcclimation);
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
			String[] f = line.split(",", -1);
			if (f[0].startsWith("alexsmobs:centipede_")) eq("centipede (CS-144): bug, temperate, depth: " + f[0], "bug,temperate,depth",
					f[1] + "," + f[2] + "," + f[3]);
			else if (f.length > 2 && f[1].equals("bug")) eq("warm bug (CS-185): " + f[0], "warm", f[2]);
		}
	}

	// CSW-H56 flesh and heat scales (CS-201): flesh one level warmer, heat comfortable at hot and burning; cues follow;
	// the player level effect at the scale level (CS-211)
	static void comfortSpans() {
		Profile fire = pr(Kind.FIRE, Range.HOT, false), heat = pr(Kind.HEAT, Range.HOT, false), flesh = pr(Kind.FLESH, Range.WARM, false);
		Level[] world = Level.values();
		Level[] fleshWant = {Level.FREEZING, Level.FREEZING, Level.COLD, Level.CHILLY, Level.COMFORTABLE, Level.WARM, Level.HOT};
		Level[] heatWant = {Level.FREEZING, Level.FREEZING, Level.FREEZING, Level.COLD, Level.CHILLY, Level.COMFORTABLE, Level.COMFORTABLE};
		for (Level l : world) {
			eq("flesh scale at " + l.id(), fleshWant[l.ordinal()], MobRules.familyLevel(flesh, l));
			eq("heat scale at " + l.id(), heatWant[l.ordinal()], MobRules.familyLevel(heat, l));
			eq("heat cue at " + l.id() + " follows the scale", heatWant[l.ordinal()], MobRules.cueLevel(heat, l, M));
			eq("flesh interval off at " + l.id(), fleshWant[l.ordinal()].steps(), out(Kind.FLESH, Range.WARM, false, l).off);
			Level fe = out(Kind.FLESH, Range.WARM, false, l).effect, he = out(Kind.HEAT, Range.HOT, false, l).effect;
			eq("flesh level effect at " + l.id() + " (CS-211)", fleshWant[l.ordinal()],
					fe == null ? Level.COMFORTABLE : fe);
			eq("heat level effect at " + l.id() + " (CS-211)", heatWant[l.ordinal()], he == null ? Level.COMFORTABLE : he);
		}
		eq("flesh at warm: no outcome", false, out(Kind.FLESH, Range.WARM, false, Level.WARM).any());
		eq("heat at hot and burning: no outcome", false, out(Kind.HEAT, Range.HOT, false, Level.HOT).any()
				|| out(Kind.HEAT, Range.HOT, false, Level.BURNING).any());
		eq("heat at hot: calm interval", M.intervalCalm, MobRules.nextInterval(out(Kind.HEAT, Range.HOT, false, Level.HOT), false, M));
		eq("heat at chilly: near interval", M.intervalNear, MobRules.nextInterval(out(Kind.HEAT, Range.HOT, false, Level.CHILLY), false, M));
		// fire, slimes, magma cubes keep their CS-144 spans for the interval
		eq("fire at hot: calm interval", M.intervalCalm, MobRules.nextInterval(out(Kind.FIRE, Range.HOT, false, Level.HOT), false, M));
		eq("fire at comfortable: off -2 reads every 3 s", M.intervalNear,
				MobRules.nextInterval(out(Kind.FIRE, Range.HOT, false, Level.COMFORTABLE), false, M));
		eq("villager cue: its effective level", Level.HOT, MobRules.cueLevel(pr(Kind.VILLAGER, Range.TEMPERATE, false), Level.HOT, M));
	}

	// CSW-H57 warm bugs (CS-202, CS-212): own point scale, Slowness I chilly, Slowness II and Weakness I cold and below,
	// warm from hot's middle, hot from 95 and burning from 98 with the player level effect (heat damage at burning), no
	// frost damage, no cues, no spawns below chilly's middle; the cave centipede exempt (CS-144)
	static void warmBugs() {
		Profile bug = pr(Kind.BUG, Range.WARM, false);
		double cC = TempScale.comfortableCenter(P), hC = TempScale.center(Level.HOT, P), chC = TempScale.center(Level.CHILLY, P);
		double coldLow = TempScale.lowEdge(Level.COLD, P);
		eq("bug: comfortable's middle is comfortable", Level.COMFORTABLE, MobRules.bugLevel(bug, cC, P));
		eq("bug: just under hot's middle comfortable", Level.COMFORTABLE, MobRules.bugLevel(bug, hC - 0.01, P));
		eq("bug: hot's middle starts warm", Level.WARM, MobRules.bugLevel(bug, hC, P));
		eq("bug: top of burning is burning", Level.BURNING, MobRules.bugLevel(bug, TempParams.MAX, P));
		eq("bug: 92 still warm (CS-212)", Level.WARM, MobRules.bugLevel(bug, 92, P));
		eq("bug: just under 95 warm", Level.WARM, MobRules.bugLevel(bug, 94.99, P));
		eq("bug: 95 hot", Level.HOT, MobRules.bugLevel(bug, 95, P));
		eq("bug: just under 98 hot", Level.HOT, MobRules.bugLevel(bug, 97.99, P));
		eq("bug: 98 burning", Level.BURNING, MobRules.bugLevel(bug, 98, P));
		eq("bug: just under comfortable's middle chilly", Level.CHILLY, MobRules.bugLevel(bug, cC - 0.01, P));
		eq("bug: chilly's middle chilly", Level.CHILLY, MobRules.bugLevel(bug, chC, P));
		eq("bug: under chilly's middle cold", Level.COLD, MobRules.bugLevel(bug, chC - 0.01, P));
		eq("bug: cold's low edge cold", Level.COLD, MobRules.bugLevel(bug, coldLow, P));
		eq("bug: under cold freezing", Level.FREEZING, MobRules.bugLevel(bug, coldLow - 0.01, P));
		Outcome o = MobRules.outcome(bug, Level.CHILLY, false, 0, M);
		eq("warm bug chilly: Slowness I only", true, o.slow == 0 && o.weak == -1);
		for (Level l : new Level[] {Level.COLD, Level.FREEZING}) {
			o = MobRules.outcome(bug, l, false, 0, M);
			eq("warm bug " + l.id() + ": Slowness II, Weakness I, no damage", true, o.slow == 1 && o.weak == 0 && o.damageEvery == 0);
		}
		eq("warm bug comfortable: nothing", false, MobRules.outcome(bug, Level.COMFORTABLE, false, 0, M).any());
		for (Level l : new Level[] {Level.COMFORTABLE, Level.WARM, Level.HOT, Level.BURNING}) {
			eq("warm bug " + l.id() + ": no cue", Level.COMFORTABLE, MobRules.cueLevel(bug, l, M));
		}
		for (Level l : new Level[] {Level.WARM, Level.HOT}) {
			o = MobRules.outcome(bug, l, false, 0, M);
			eq("warm bug " + l.id() + ": level effect, no damage (CS-212)", true, o.effect == l && o.damageEvery == 0 && o.slow == -1);
		}
		o = MobRules.outcome(bug, Level.BURNING, false, 0, M);
		eq("warm bug burning: level effect and heat damage, no Slowness (CS-217)", true, o.effect == Level.BURNING && o.damageEvery == M.damageTicks && !o.cold && o.slow == -1);
		eq("warm bug pet burning: not hurt", 0, MobRules.outcome(bug, Level.BURNING, true, 0, M).damageEvery);
		eq("warm bug freezing: no cue", Level.COMFORTABLE, MobRules.cueLevel(bug, Level.FREEZING, M));
		eq("warm bug spawns at chilly", true, MobRules.bugSpawns(bug, Level.CHILLY));
		eq("warm bug does not spawn at cold", false, MobRules.bugSpawns(bug, Level.COLD));
		Profile centipede = Profile.parse("bug", "temperate", "depth");
		eq("centipede spawns at freezing (exempt)", true, MobRules.bugSpawns(centipede, Level.FREEZING));
		eq("not a bug: spawns", true, MobRules.bugSpawns(pr(Kind.ANIMAL, Range.TEMPERATE, false), Level.FREEZING));
		eq("size depth parses as depth-acclimated", true, centipede.depthAcclimated() && !centipede.small());
		near("centipede reads the depth value", 20, MobRules.reading(centipede, 20, 0, 0, 50, true));
		near("warm bug reads the surface base", 50, MobRules.reading(bug, 20, 0, 0, 50, true));
		near("depth shift: first reading made comfortable", 20 - cC, MobRules.depthShift(20, 100, P));
		near("depth shift capped", -M.depthAcclimation, MobRules.depthShift(cC - 200, M.depthAcclimation, P));
		eq("centipede at its spawn reading: comfortable", Level.COMFORTABLE,
				TempScale.levelOf(MobRules.felt(20, MobRules.depthShift(20, M.depthAcclimation, P), 0, M, P), P));
	}

	// CSW-H54 Divine robes on magic humanoids (CS-150) and the sun hat pool (CS-186)
	static void robesAndHats() {
		eq("evoker robe chest: Divine on a low roll", "immersive_armors:divine_chestplate",
				MobRules.upgradedRobe("minecraft:evoker", "immersive_armors:robe_chestplate", 0.001));
		eq("evoker robe chest: robe on 0.01 (chest 0.5%)", "immersive_armors:robe_chestplate",
				MobRules.upgradedRobe("minecraft:evoker", "immersive_armors:robe_chestplate", 0.01));
		eq("witch robe boots: Divine under 5%", "immersive_armors:divine_boots",
				MobRules.upgradedRobe("minecraft:witch", "immersive_armors:robe_boots", 0.04));
		eq("illusioner robe legs: robe at 5%", "immersive_armors:robe_leggings",
				MobRules.upgradedRobe("minecraft:illusioner", "immersive_armors:robe_leggings", 0.05));
		eq("wandering trader never upgraded", "immersive_armors:robe_boots",
				MobRules.upgradedRobe("minecraft:wandering_trader", "immersive_armors:robe_boots", 0.0));
		eq("witch hat never upgraded", "creativeatmosphere:apprentice_witch_hat",
				MobRules.upgradedRobe("minecraft:witch", "creativeatmosphere:apprentice_witch_hat", 0.0));
		List<String> hats = List.of(MobRules.SUN_HATS);
		for (String h : new String[] {"wardrobe:farmers_hat_helmet", "simplehats:farmerbrim", "hearthandharvest:farmers_hat",
				"simplehats:sombrero", "simplehats:cowboy", "simplehats:cowboyrgb", "simplehats:palmtree", "alexsmobs:sombrero"}) {
			eq("sun hat pool has " + h, true, hats.contains(h));
		}
		for (String h : new String[] {"simplehats:explorerhat", "simplehats:fez", "simplehats:fishing_hat", "simplehats:bandana"}) {
			eq("comfortable hat not in the sun hat pool: " + h, false, hats.contains(h));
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
