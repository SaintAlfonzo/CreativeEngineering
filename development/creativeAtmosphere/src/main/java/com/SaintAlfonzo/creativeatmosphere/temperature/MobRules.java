// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Locale;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * What temperature does to a mob (plan_cold_sweat.md 2.8; rows temperature #9, #21 to #25; rulings EX-10, EX-14).
 * Pure Java: the game side ({@link MobTemperature}) reads the mob's surroundings and applies the {@link Outcome}.
 *
 * Each mob has a {@link Kind} and a {@link Range} (feature_writeup/cold_sweat/mob_temperature.csv). "+n" is how many
 * levels the mob is outside its comfortable range: its felt level minus the range shift. Animals feel 1 level less
 * (the pull toward the middle). The fire, slime, magma cube and creeper tables are by level as written in 2.8 and
 * ignore the range. Flesh and heat mobs act at their scale level (CS-201, {@link #familyLevel}): flesh one level
 * warmer (comfortable in a warm world), heat comfortable at hot and burning and two levels colder below; both get
 * the player level effect of that level (CS-211). Warm bugs read
 * their own point scale (CS-202, {@link #bugLevel}); the cave centipede stays temperate on the 2.8 bug table and spawns
 * acclimated to its depth ({@link Profile#depthAcclimated}).
 */
public final class MobRules {

	private MobRules() {}

	public enum Kind {
		ANIMAL, WATER, VILLAGER, SKELETON, ZOMBIE, FIRE, HEAT, FLESH, SLIME, MAGMA_CUBE, CREEPER, BUG, GENERIC, FROZEN, IMMUNE;

		/** Kinds that get the player's level effect at their effective level (row temperature #78, CS-74). */
		public boolean levelEffects() {
			return switch (this) {
				case ANIMAL, WATER, VILLAGER, SKELETON, ZOMBIE, GENERIC, FROZEN, CREEPER -> true;
				default -> false;
			};
		}

		public static Kind parse(String s) {
			try {
				return valueOf(s.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				return null;
			}
		}
	}

	/** Where a mob is comfortable, as a shift in levels from comfortable. NONE: immune. */
	public enum Range {
		COLD(-1), TEMPERATE(0), WARM(1), HOT(2), NONE(0);

		public final int shift;

		Range(int shift) {
			this.shift = shift;
		}

		public static Range parse(String s) {
			try {
				return valueOf(s.trim().toUpperCase(Locale.ROOT));
			} catch (IllegalArgumentException e) {
				return null;
			}
		}
	}

	/**
	 * One mob type's row. {@code depthAcclimated} (size column "depth", CS-144: the cave centipede): reads the depth
	 * curves, not the surface biome, and spawns acclimated to that reading.
	 */
	public record Profile(Kind kind, Range range, boolean small, boolean depthAcclimated) {
		public static final Profile NONE = new Profile(Kind.IMMUNE, Range.NONE, false);

		public Profile(Kind kind, Range range, boolean small) {
			this(kind, range, small, false);
		}

		public boolean immune() {
			return kind == Kind.IMMUNE || range == Range.NONE;
		}

		/**
		 * Bugs do not feel time of day or height (not depth either); animals feel height but not time of day (R8, row
		 * temperature #132); water mobs only their water.
		 */
		public boolean noTimeOrHeight() {
			return kind == Kind.BUG;
		}

		/** Animals and bugs do not feel time of day. */
		public boolean noTime() {
			return kind == Kind.ANIMAL || kind == Kind.BUG;
		}

		/** "kind,range[,small|large|depth]" (the config override form). */
		public static Profile parse(String kind, String range, String size) {
			Kind k = Kind.parse(kind);
			Range r = range == null || range.isBlank() ? Range.TEMPERATE : Range.parse(range);
			if (k == null || r == null) return null;
			String z = size == null ? "" : size.trim();
			return new Profile(k, r, "small".equalsIgnoreCase(z), "depth".equalsIgnoreCase(z));
		}
	}

	// ── reading ─────────────────────────────────────────────────────────

	/**
	 * The world temperature a mob reads from the factors of {@link TempCurves.Breakdown}: {@code total} with every factor,
	 * {@code time} and {@code height} the shares to drop for animals and bugs, {@code depth} true when the value came
	 * from the depth curves (bugs then read the surface biome's {@code base}, but depth-acclimated ones the depth value).
	 */
	public static double reading(Profile pr, double total, double time, double height, double base, boolean depth) {
		return reading(pr, total, total, time, height, base, depth);
	}

	/**
	 * As above with the unclamped total: animals drop time (bugs time and height) from the raw sum, so a world clamped at
	 * the scale end (frozen peaks at night: raw -26, total 0) does not read warmer for them (CSW-54). Animals feel height
	 * since R8 (row temperature #132); their spawn acclimation covers the spawn height.
	 */
	public static double reading(Profile pr, double total, double raw, double time, double height, double base, boolean depth) {
		if (pr.kind == Kind.BUG && depth && !pr.depthAcclimated) return TempScale.clamp(base);
		if (pr.noTimeOrHeight()) return TempScale.clamp(raw - time - height);
		if (pr.noTime()) return TempScale.clamp(raw - time);
		return total;
	}

	/** Felt value: the reading less the acclimation shift, plus worn warm clothing when that is on the cold side. */
	public static double felt(double reading, double shift, int warmPieces, MobParams mp, TempParams p) {
		return felt(reading, shift, warmPieces, 0, mp, p);
	}

	/**
	 * Felt value with worn cooling clothing too (row temperature #79, CS-75): warm pieces pull it up to comfortable's
	 * middle on the cold side, cooling pieces (cool clothing: Wardrobe desert and savanna clothes; sun hats; leather, which pulls both ways, CS-188) down to it on
	 * the hot side.
	 */
	public static double felt(double reading, double shift, int warmPieces, int coolPieces, MobParams mp, TempParams p) {
		double t = reading - shift;
		double center = TempScale.comfortableCenter(p);
		if (warmPieces > 0 && t < center) t = Math.min(center, t + warmPieces * mp.gearPoints);
		if (coolPieces > 0 && t > center) t = Math.max(center, t - coolPieces * mp.gearPoints);
		return t;
	}

	/** The level for signed steps from comfortable, clamped to freezing .. burning. */
	public static Level ofSteps(int steps) {
		int s = Math.max(-3, Math.min(3, steps));
		return Level.values()[Level.COMFORTABLE.ordinal() + s];
	}

	/**
	 * The level a mob of a level-effect kind acts at (rows temperature #76, #78, #79): the levels outside its range
	 * (animals after the pull). Frozen mobs (CS-74): immune to every cold level, chilly and colder feel comfortable,
	 * comfortable feels hot, warm and above feel burning. Creepers (CS-75): acclimated to everything but cold and
	 * freezing, which act on them as chilly and cold.
	 */
	public static Level effective(Profile pr, Level felt, MobParams mp) {
		int off = outside(pr, felt, mp);
		return switch (pr.kind) {
			case FROZEN -> off < 0 ? Level.COMFORTABLE : off == 0 ? Level.HOT : Level.BURNING;
			case CREEPER -> off <= -3 ? Level.COLD : off == -2 ? Level.CHILLY : Level.COMFORTABLE;
			default -> ofSteps(off);
		};
	}

	/**
	 * Signed levels outside the range: negative cold side, positive hot side; animals pulled toward the middle. The pull
	 * no longer caps the cold side (R11, row temperature #132): an animal 3 or more levels too cold is freezing.
	 */
	public static int outside(Profile pr, Level felt, MobParams mp) {
		int off = felt.steps() - pr.range.shift;
		if (pr.kind == Kind.ANIMAL && off <= -3) return -3;
		if (pr.kind == Kind.ANIMAL && mp.animalPull > 0) {
			int n = Math.max(0, Math.abs(off) - mp.animalPull);
			off = off < 0 ? -n : n;
		}
		return off;
	}

	/**
	 * The level a flesh or heat mob acts at (CS-201), from its felt level and range (flesh warm, heat
	 * hot). Flesh: one level warmer than a player (comfortable in a warm world, warm in hot, hot in burning, chilly in
	 * comfortable, cold in chilly, freezing in cold); fire and lava burn them. Heat: comfortable at hot
	 * and burning, chilly at warm, cold at comfortable, freezing below. Other kinds: the levels outside their range.
	 */
	public static Level familyLevel(Profile pr, Level felt) {
		int off = felt.steps() - pr.range.shift;
		return ofSteps(pr.kind == Kind.HEAT ? Math.min(0, off) : off);
	}

	/**
	 * Signed levels a mob is outside its comfort, for the reading interval (row temperature #83): fire burning and hot,
	 * slime comfortable, magma cube hot (CS-144); flesh and heat their scale level (CS-201); warm bugs their bug-scale
	 * level ({@code felt} is already that level, CS-202); every other kind its range ({@link #outside}).
	 */
	public static int comfortOff(Profile pr, Level felt, MobParams mp) {
		int s = felt.steps();
		return switch (pr.kind) {
			case FIRE -> Math.min(0, s - 2);
			case HEAT, FLESH -> familyLevel(pr, felt).steps();
			case BUG -> pr.depthAcclimated ? outside(pr, felt, mp) : s;
			case SLIME -> s;
			case MAGMA_CUBE -> s - 2;
			default -> outside(pr, felt, mp);
		};
	}

	/**
	 * The level a mob's body cues show (breath, sweat; row temperature #96): its effective level for level-effect kinds,
	 * the scale level for flesh and heat mobs (CS-201: a piglin at hot or burning neither sweats nor breathes, at warm it
	 * breathes as chilly), none for bugs (CS-202), else the levels outside its comfort ({@link #comfortOff}).
	 */
	public static Level cueLevel(Profile pr, Level felt, MobParams mp) {
		if (pr.immune() || pr.kind == Kind.BUG) return Level.COMFORTABLE;
		if (pr.kind == Kind.HEAT || pr.kind == Kind.FLESH) return familyLevel(pr, felt);
		return pr.kind.levelEffects() ? effective(pr, felt, mp) : ofSteps(comfortOff(pr, felt, mp));
	}

	/** A warm bug's felt value (bug scale) from which it is hot, and burning: a short band near the top (CS-212). */
	public static final double BUG_HOT_FROM = TempParams.MAX - 5, BUG_BURNING_FROM = TempParams.MAX - 2;

	/**
	 * A warm bug's level from its felt value (CS-202, CS-212; row temperature #103): comfortable from comfortable's middle
	 * to hot's middle; above that warm, hot from {@link #BUG_HOT_FROM} (95) and burning from {@link #BUG_BURNING_FROM}
	 * (98), so the heat bites only in a short band near the top; chilly from comfortable's middle down to chilly's middle,
	 * cold from there to cold's low edge, freezing below. A bug of another range is shifted by whole levels. The cave
	 * centipede (depth-acclimated) does not use it: its level is the plain one.
	 */
	public static Level bugLevel(Profile pr, double felt, TempParams p) {
		double t = felt - (pr.range.shift - Range.WARM.shift) * p.levelPoints;
		double midHot = TempScale.center(Level.HOT, p);
		if (t >= midHot) {
			if (t >= BUG_BURNING_FROM) return Level.BURNING;
			if (t >= BUG_HOT_FROM) return Level.HOT;
			return Level.WARM;
		}
		if (t >= TempScale.comfortableCenter(p)) return Level.COMFORTABLE;
		if (t >= TempScale.center(Level.CHILLY, p)) return Level.CHILLY;
		if (t >= TempScale.lowEdge(Level.COLD, p)) return Level.COLD;
		return Level.FREEZING;
	}

	/**
	 * Warm bugs never spawn naturally below chilly's middle (felt under 32.5 on their scale: cold or freezing there;
	 * CS-202, CS-212); the cave centipede is exempt (CS-144).
	 */
	public static boolean bugSpawns(Profile pr, Level bugLevel) {
		return pr.kind != Kind.BUG || pr.depthAcclimated || bugLevel.steps() >= -1;
	}

	/** Spawn acclimation of a depth-acclimated mob (CS-144): its first reading becomes comfortable's middle, within {@code cap}. */
	public static double depthShift(double reading, double cap, TempParams p) {
		double want = reading - TempScale.comfortableCenter(p);
		return Math.max(-cap, Math.min(cap, want));
	}

	// ── what happens ────────────────────────────────────────────────────

	/** What one reading leads to. Amplifiers are -1 for none. */
	public static final class Outcome {
		public int slow = -1, weak = -1;
		public boolean noBreed;
		/** How much worse a skeleton aims: 0 as usual, 0.5 at chilly, 1 from cold down. */
		public double aim;
		/** Damage per hit and ticks between hits (0: none); cold true = frost damage, false = heat damage. */
		public double damage;
		public int damageEvery;
		public boolean cold;
		public double jump = 1, knockback = 1;
		/** Undead conversions (#21): 1 cold side, -1 hot side, 0 none; {@code extreme} at freezing or burning. */
		public int convert;
		public boolean extreme;
		/** Slimes: chance a minute to split. */
		public double split;
		/** The player level effect the mob gets (row temperature #78); null: none (comfortable or a family table kind). */
		public Level effect;
		/** Signed levels outside the range (for the reading interval, row temperature #83). */
		public int off;

		void slow(int amp) {
			slow = Math.max(slow, amp);
		}

		void weak(int amp) {
			weak = Math.max(weak, amp);
		}

		void hurt(double base, int ticks, boolean cold) {
			damage = base;
			damageEvery = ticks;
			this.cold = cold;
		}

		public boolean any() {
			return slow >= 0 || weak >= 0 || noBreed || aim > 0 || damageEvery > 0 || jump != 1 || knockback != 1 || convert != 0
					|| split > 0 || effect != null;
		}
	}

	/** The rules of 2.8 for a mob at its felt level. {@code pet}: tamed, never damaged (SN-H19). */
	public static Outcome outcome(Profile pr, Level felt, boolean pet, int size, MobParams mp) {
		Outcome o = new Outcome();
		if (pr.immune()) return o;
		int off = outside(pr, felt, mp);
		o.off = comfortOff(pr, felt, mp);
		int n = Math.abs(off);
		boolean cold = off < 0;
		double d = mp.damage;
		int every = mp.damageTicks;
		if (pr.kind.levelEffects()) {
			// every player level effect at the effective level, but the sweat and breath visuals (row temperature #78)
			Level eff = effective(pr, felt, mp);
			int e = eff.steps();
			if (e != 0) o.effect = eff;
			// frost or heat damage at freezing and burning, as for players; never pets, large animals or water mobs;
			// animal frost only in a frozen biome or a frost block (AnimalFrost, R11), checked by the caller
			boolean hurts = !pet && pr.kind != Kind.WATER && !(pr.kind == Kind.ANIMAL && !pr.small);
			if (Math.abs(e) >= 3 && hurts) o.hurt(d, every, e < 0);
		}
		switch (pr.kind) {
			case ANIMAL -> {
				if (pr.small ? n >= 1 : n >= 2) o.noBreed = true;
			}
			case WATER, VILLAGER -> {
				if (n >= 2) o.noBreed = true;
			}
			case SKELETON -> {
				// cold: worse aim, turns into a stray; hot: turns into a Parched (CS-76, CS-120)
				// chilly: half as much worse (row temperature #111)
				if (off <= -1) o.aim = off <= -2 ? 1 : 0.5;
				if (n >= 2) {
					o.convert = cold ? 1 : -1;
					o.extreme = n >= 3;
				}
			}
			case ZOMBIE -> {
				if (n >= 2) {
					o.convert = cold ? 1 : -1;
					o.extreme = n >= 3;
				}
			}
			case CREEPER -> o.knockback = mp.creeperKnockback[felt.ordinal()];
			case FIRE -> fire(o, felt, mp);
			case HEAT, FLESH -> family(o, familyLevel(pr, felt), pet, mp);
			case BUG -> bug(o, pr, felt, pet, mp);
			case SLIME -> {
				o.jump = mp.slimeJump[felt.ordinal()];
				if (felt == Level.HOT) o.split = mp.splitHot;
				if (felt == Level.BURNING) o.split = mp.splitBurning;
			}
			case MAGMA_CUBE -> {
				o.jump = mp.magmaJump[felt.ordinal()];
				if (felt == Level.FREEZING && size > 1) o.hurt(d * mp.netherMultiplier, (int) Math.round(every / mp.netherMultiplier), true);
			}
			default -> {}
		}
		return o;
	}

	/** Fire family (2.8 table): fine hot and burning; slowed warm; slowed and weak comfortable; very slow and weak chilly;
	 *  hurt cold (1 heart every 10 s) and freezing (every 5 s), each 2x as hard and 2x as often (EX-10). */
	private static void fire(Outcome o, Level l, MobParams mp) {
		double m = mp.fireMultiplier;
		switch (l) {
			case WARM -> o.slow(0);
			case COMFORTABLE -> {
				o.slow(0);
				o.weak(0);
			}
			case CHILLY, COLD, FREEZING -> {
				o.slow(2);
				o.weak(0);
			}
			default -> {}
		}
		if (l == Level.COLD) o.hurt(mp.damage * m, (int) Math.round(mp.damageTicks / m), true);
		if (l == Level.FREEZING) o.hurt(mp.damage * m, (int) Math.round(mp.damageTicks / 2.0 / m), true);
	}

	/**
	 * Flesh and heat mobs at their scale level ({@link #familyLevel}, CS-201): the player level effect of that level, as
	 * the generic mobs get it (row temperature #78), with frost damage at freezing as for players (heat damage at
	 * burning, which neither family reaches); never on pets. The older 2.8 steps (Slowness, Weakness, 1.5x frost damage)
	 * are replaced (CS-211).
	 */
	private static void family(Outcome o, Level l, boolean pet, MobParams mp) {
		if (l == Level.COMFORTABLE) return;
		o.effect = l;
		if (Math.abs(l.steps()) >= 3 && !pet) o.hurt(mp.damage, mp.damageTicks, l.steps() < 0);
	}

	/**
	 * Bugs. Warm bugs at their bug-scale level ({@link #bugLevel}, CS-202): chilly Slowness I; cold and freezing Slowness
	 * II and Weakness I; no frost damage; warm, hot and burning the player level effect, heat damage at burning (CS-212,
	 * a short band near the top of their scale). The cave centipede (depth-acclimated, CS-144)
	 * keeps the 2.8 table at its plain level: chilly Slowness I and Weakness I, cold Slowness III and Weakness II,
	 * freezing barely move or bite; no slowness on the hot side (CS-217: its burning Slowness I is dropped). The level
	 * effect brings no slowness at any heat level either (CS-217).
	 */
	private static void bug(Outcome o, Profile pr, Level l, boolean pet, MobParams mp) {
		if (!pr.depthAcclimated) {
			if (l == Level.CHILLY) o.slow(0);
			if (l == Level.COLD || l == Level.FREEZING) {
				o.slow(1);
				o.weak(0);
			}
			// the hot side: the player level effect, heat damage at burning (CS-212)
			if (l.steps() > 0) {
				o.effect = l;
				if (l == Level.BURNING && !pet) o.hurt(mp.damage, mp.damageTicks, false);
			}
			return;
		}
		switch (l) {
			case CHILLY -> {
				o.slow(0);
				o.weak(0);
			}
			case COLD -> {
				o.slow(2);
				o.weak(1);
			}
			case FREEZING -> {
				o.slow(4);
				o.weak(3);
			}
			default -> {}
		}
	}

	// ── spawn acclimation (EX-10) ───────────────────────────────────────

	/** Warmest seasonal base of a climate. */
	public static double maxBase(TempCurves.Climate c, TempParams p) {
		double[] a = switch (c) {
			case TEMPERATE -> p.temperate;
			case COLD -> p.cold;
			case TROPICAL -> p.tropical;
			case DRY -> p.dry;
			default -> null;
		};
		if (a == null || a.length == 0) return TempCurves.base(c, 0, 0, p);
		double m = a[0];
		for (double v : a) m = Math.max(m, v);
		return m;
	}

	/** The acclimation cap a mob gets at spawn (points; 0 for none). */
	public static double acclimationCap(Profile pr, boolean villager, boolean trader, MobParams mp) {
		if (trader && !pr.immune()) return mp.traderAcclimation;
		return acclimationCap(pr, villager, mp);
	}

	public static double acclimationCap(Profile pr, boolean villager, MobParams mp) {
		if (pr.immune()) return 0;
		return switch (pr.kind) {
			case ANIMAL -> mp.animalAcclimation;
			// water mobs read their range's home value, not the biome (CS-74), so a spawn shift would only offset
			// that home: a frozen-ocean cod read hot (row temperature #110)
			case WATER -> 0;
			case VILLAGER -> villager ? mp.villagerAcclimation : mp.raiderAcclimation;
			default -> 0;
		};
	}

	/**
	 * Spawn acclimation: the shift that puts the middle of the biome's year ({@code minBase} to {@code maxBase}) at the
	 * middle of the mob's range, within {@code cap}; worn warm clothing ({@code gear} points) counts toward it on the
	 * cold side, so a dressed villager gets that much less acclimation (EX-10: gear or "a large equivalent acclimation").
	 */
	public static double spawnShift(Profile pr, double minBase, double maxBase, double cap, double gear, TempParams p) {
		return spawnShift(pr, minBase, maxBase, cap, gear, 0, p);
	}

	/** {@link #spawnShift} with cooling clothing ({@code coolGear} points) counting toward it on the hot side (CS-75). */
	public static double spawnShift(Profile pr, double minBase, double maxBase, double cap, double gear, double coolGear,
			TempParams p) {
		if (cap <= 0) return 0;
		double center = TempScale.comfortableCenter(p) + pr.range.shift * p.levelPoints;
		double want = (minBase + maxBase) / 2 - center;
		if (want < 0) want = Math.min(0, want + gear);
		if (want > 0) want = Math.max(0, want - coolGear);
		return Math.max(-cap, Math.min(cap, want));
	}

	// ── villager outfits by biome (row temperature #98) ──

	/** Share of cold-side pieces that are the biome's Wardrobe piece (else the cold pool, see {@link #coldPick}). */
	public static final double BIOME_SET_SHARE = 0.6;
	/**
	 * Desert and dry villagers: chance of each sun hat, one at most (CS-176). The sun hat family
	 * (creativeatmosphere:clothing/sun_hat) with the CS-186 members: farmer's hats, farmer brim, Simple Hats sombrero,
	 * cowboy hats, palm tree (row temperature #79).
	 */
	public static final double SOMBRERO_CHANCE = 0.05;
	public static final String[] SUN_HATS = {"alexsmobs:sombrero", "vinery:straw_hat", "simplehats:summerhat",
			"wardrobe:farmers_hat_helmet", "hearthandharvest:farmers_hat", "simplehats:farmerbrim", "simplehats:sombrero",
			"simplehats:cowboy", "simplehats:cowboyrgb", "simplehats:palmtree"};
	/** Villagers with ocean or beach within {@link #OCEAN_RADIUS} blocks: prismarine boots, prismarine in other slots. */
	public static final double PRISMARINE_BOOTS = 0.25, PRISMARINE_OTHER = 0.05;
	/** Always-cold biomes: first boot roll, leather boots (powder snow walking); the other boot rolls only on a miss. */
	public static final double COLD_LEATHER_BOOTS = 0.75;
	/** Clerics: chance of the hood; chance of the Divine piece instead of the robe piece (the chestplate much rarer). */
	public static final double CLERIC_HOOD_CHANCE = 0.5, DIVINE_CHANCE = 0.05, DIVINE_CHEST_CHANCE = 0.005;
	/** Cold pool after the biome set: Cold Sweat goat fur, then a slot extra (hats, the wool vest), else leather. */
	public static final double GOAT_FUR_SHARE = 0.2, COLD_EXTRA_SHARE = 0.3;
	/** Desert and dry: roadrunner boots; dry and tropical (savanna, outback): emu leggings. Replace the slot. */
	public static final double ROADRUNNER_CHANCE = 0.1, EMU_CHANCE = 0.1;
	/** Villagers outside cold biomes with an empty head slot: a flower crown (nitwits: boosted, see {@link #JOB_GEAR}). */
	public static final double FLOWER_CROWN_CHANCE = 0.03;
	/** Job-gear item that stands for one of the {@link #FLOWER_CROWNS}, picked at random. */
	public static final String ANY_FLOWER_CROWN = "flower_crown";
	/** Hot-side villagers: chance the chest slot is the Wardrobe chiton (warm-weather clothing) instead of the set coat. */
	public static final double CHITON_CHANCE = 0.15;
	public static final String[] FLOWER_CROWNS = {"floralench:black_crown", "floralench:blue_crown", "floralench:pink_crown",
			"floralench:red_crown", "floralench:tulips_crown", "floralench:white_crown", "floralench:yellow_crown"};

	/**
	 * A cold-side piece that is not the biome set: goat fur, a slot extra, or "leather" (palette-dyed leather).
	 * Extras: head = covered snowy hood or snow fox hat (snowy), fox hat or frontier cap (other cold); chest = wool vest.
	 */
	public static String coldPick(String set, String slot, double r1, double r2) {
		if (r1 < GOAT_FUR_SHARE) return "cold_sweat:goat_fur_" + piece(slot);
		if (r1 < GOAT_FUR_SHARE + COLD_EXTRA_SHARE) {
			boolean snowy = "snowy".equals(set);
			switch (slot) {
				case "head":
					if (snowy) return r2 < 0.5 ? "wardrobe:snowy_hood_covered_helmet" : "wardrobe:snow_fox_hat_helmet";
					return r2 < 0.5 ? "wardrobe:fox_hat_helmet" : "alexsmobs:frontier_cap";
				case "chest":
					return "wardrobe:wool_vest_chestplate";
				default:
			}
		}
		return "leather";
	}

	/** Cold-side heads (ruling R2, row temperature #118): share of dressed heads that are an armor helmet. */
	public static final double HEAD_HELMET_SHARE = 0.2;

	/**
	 * A cold-side head piece (ruling R2 of plan_scratch_fixes_1213.md, row temperature #118): an armor helmet, Cold
	 * Sweat goat fur or "leather" (palette-dyed) half each, {@link #HEAD_HELMET_SHARE} of the time; else a hat or hood:
	 * "set" (the biome set's head piece, {@link #BIOME_SET_SHARE} of the rest when the set has one) or a cold-pool hat
	 * (covered snowy hood or snow fox hat when snowy, else fox hat or frontier cap). The other slots keep
	 * {@link #coldPick}.
	 */
	public static String coldHead(String set, boolean setHead, double r1, double r2, double r3) {
		if (r1 < HEAD_HELMET_SHARE) return r2 < 0.5 ? "cold_sweat:goat_fur_helmet" : "leather";
		if (setHead && r2 < BIOME_SET_SHARE) return "set";
		if ("snowy".equals(set)) return r3 < 0.5 ? "wardrobe:snowy_hood_covered_helmet" : "wardrobe:snow_fox_hat_helmet";
		return r3 < 0.5 ? "wardrobe:fox_hat_helmet" : "alexsmobs:frontier_cap";
	}

	// ── zombie and skeleton clothes (row temperature #97) ──

	/**
	 * Fresh zombies and skeletons: a cosmetic hat, a cosmetic chest piece, and per empty slot a clothing armor piece
	 * (rarer than on villagers); cosmetics drop often, armor pieces at the vanilla rate. An eighth of the first chances
	 * (CA-23, row temperature #152); babies get none (CA-1, row temperature #119).
	 */
	public static final double UNDEAD_HAT = 0.25 / 8, UNDEAD_CHEST = 0.12 / 8, UNDEAD_ARMOR = 0.05 / 8, UNDEAD_COSMETIC_DROP = 0.25;
	/** Hats any undead may wear, outside the cold and hot pools. */
	public static final String[] UNDEAD_HATS = {"wardrobe:farmers_hat_helmet", "wardrobe:fletchers_hat_helmet",
			"wardrobe:hat_helmet", "wardrobe:newsboy_cap_helmet", "wardrobe:leather_top_hat_helmet", ANY_FLOWER_CROWN};
	public static final String[] COLD_HATS = {"wardrobe:fox_hat_helmet", "wardrobe:snow_fox_hat_helmet",
			"alexsmobs:frontier_cap", "wardrobe:snowy_hood_covered_helmet"};
	public static final String[] APRONS = {"wardrobe:leather_apron", "wardrobe:fishing_apron", "wardrobe:brewing_apron"};

	/** The cosmetic hat for an undead: cold hats in cold climates, sun hats in dry ones (half the time), else any hat. */
	public static String undeadHat(boolean cold, boolean dry, double r1, double r2) {
		String[] pool = cold ? COLD_HATS : dry && r1 < 0.5 ? SUN_HATS : UNDEAD_HATS;
		return pool[(int) Math.min(pool.length - 1, r2 * pool.length)];
	}

	/** The cosmetic chest piece: the wool vest in the cold, the chiton or an apron in hot climates, else an apron. */
	public static String undeadChest(boolean cold, boolean hot, double r1, double r2) {
		if (cold) return "wardrobe:wool_vest_chestplate";
		if (hot && r1 < 0.5) return "wardrobe:chiton";
		return APRONS[(int) Math.min(APRONS.length - 1, r2 * APRONS.length)];
	}

	/** Zombie-type and skeleton-type mobs that get clothes (not the Nether ones), with the Frostbitten and the Parched. */
	public static boolean undeadDresses(String entityId, String frostbittenId, String parchedId) {
		return entityId.equals(frostbittenId) || entityId.equals(parchedId) || undeadDresses(entityId);
	}

	public static boolean undeadDresses(String entityId) {
		return switch (entityId) {
			case "minecraft:zombie", "minecraft:husk", "minecraft:drowned", "minecraft:zombie_villager",
					"minecraft:skeleton", "minecraft:stray" -> true;
			default -> false;
		};
	}

	/** One job-gear roll: the item goes in the slot with this chance, if the slot is empty or holds leather. */
	public record Pick(String slot, String item, double chance) {}

	/**
	 * Job gear on a villager's first job (row temperature #98): Wardrobe job hats, aprons (chest slot), the Vinery
	 * winemaker set on farmers. Picks for one slot are tried in order; the first hit wins.
	 */
	public static final java.util.Map<String, java.util.List<Pick>> JOB_GEAR = java.util.Map.ofEntries(
			java.util.Map.entry("farmer", java.util.List.of(new Pick("head", "wardrobe:farmers_hat_helmet", 0.3),
					new Pick("head", "vinery:straw_hat", 0.15), new Pick("chest", "vinery:vinemaker_apron", 0.1),
					new Pick("legs", "vinery:vinemaker_leggings", 0.1), new Pick("feet", "vinery:vinemaker_boots", 0.1))),
			java.util.Map.entry("fletcher", java.util.List.of(new Pick("head", "wardrobe:fletchers_hat_helmet", 0.3))),
			java.util.Map.entry("fisherman", java.util.List.of(new Pick("head", "wardrobe:hat_helmet", 0.15),
					new Pick("chest", "wardrobe:fishing_apron", 0.3))),
			java.util.Map.entry("leatherworker", java.util.List.of(new Pick("head", "wardrobe:leather_top_hat_helmet", 0.2),
					new Pick("chest", "wardrobe:leather_apron", 0.3))),
			java.util.Map.entry("butcher", java.util.List.of(new Pick("chest", "wardrobe:leather_apron", 0.3))),
			java.util.Map.entry("armorer", java.util.List.of(new Pick("chest", "wardrobe:leather_apron", 0.2))),
			java.util.Map.entry("toolsmith", java.util.List.of(new Pick("chest", "wardrobe:leather_apron", 0.2))),
			java.util.Map.entry("weaponsmith", java.util.List.of(new Pick("chest", "wardrobe:leather_apron", 0.2))),
			java.util.Map.entry("cleric", java.util.List.of(new Pick("chest", "wardrobe:brewing_apron", 0.15))),
			java.util.Map.entry("librarian", java.util.List.of(new Pick("head", "wardrobe:newsboy_cap_helmet", 0.15))),
			java.util.Map.entry("cartographer", java.util.List.of(new Pick("head", "wardrobe:newsboy_cap_helmet", 0.25))),
			java.util.Map.entry("shepherd", java.util.List.of(new Pick("head", "wardrobe:hat_helmet", 0.2))),
			java.util.Map.entry("nitwit", java.util.List.of(new Pick("head", ANY_FLOWER_CROWN, 0.25),
					new Pick("head", "wardrobe:hat_helmet", 0.1))));

	public static java.util.List<Pick> jobGear(String profession) {
		return JOB_GEAR.getOrDefault(profession, java.util.List.of());
	}

	/** Divine chance for a cleric robe piece. */
	public static double divineChance(String piece) {
		return "chestplate".equals(piece) ? DIVINE_CHEST_CHANCE : DIVINE_CHANCE;
	}

	/**
	 * Points of cold a villager's clothes cover (row temperature #98): from its comfortable middle down to the coldest
	 * base of the year, so cold-biome villagers dress for the extremes while acclimation still covers the middle.
	 */
	public static double coldNeed(Profile pr, double minBase, TempParams p) {
		return TempScale.comfortableCenter(p) + pr.range.shift * p.levelPoints - minBase;
	}

	/** Biomes cold all year (frozen, extreme cold, permanent winter). */
	public static boolean alwaysCold(TempCurves.Climate c) {
		return c == TempCurves.Climate.FROZEN || c == TempCurves.Climate.EXTREME_COLD || c == TempCurves.Climate.PERMANENT_WINTER;
	}
	public static final int OCEAN_RADIUS = 48;

	/** Signed points from the mob's comfortable middle to its biome's yearly middle: negative = colder. */
	public static double spawnWant(Profile pr, double minBase, double maxBase, TempParams p) {
		return (minBase + maxBase) / 2 - (TempScale.comfortableCenter(p) + pr.range.shift * p.levelPoints);
	}

	/**
	 * How many pieces a villager wears for {@code need} points of cold or heat: need / gearPoints, rounded up or down by
	 * the roll, 0 to 4. Acclimation covers what the pieces leave.
	 */
	public static int villagerPieceCount(double need, double gearPoints, double r) {
		if (need <= 0 || gearPoints <= 0) return 0;
		return (int) Math.max(0, Math.min(4, Math.floor(need / gearPoints + r)));
	}

	/**
	 * The least pieces a villager wears (CA-22): its biome's cold or heat {@code want} past the acclimation cap, in whole
	 * pieces, so a lower cap is made up by clothing.
	 */
	public static int villagerLeastPieces(double want, double cap, double gearPoints) {
		if (gearPoints <= 0) return 0;
		return (int) Math.max(0, Math.min(4, Math.ceil((Math.abs(want) - cap) / gearPoints)));
	}

	/**
	 * Water soaks a villager, illager or trader (row temperature #141): on the cold side neither their acclimation nor
	 * their warm clothes help, so freezing water hurts them.
	 */
	public static boolean soaked(Profile pr, boolean inWater, double reading, TempParams p) {
		return inWater && pr.kind == Kind.VILLAGER && reading < TempScale.comfortableCenter(p);
	}

	/** The first {@code k} slots a villager dresses: boots, then chest and legs in a rolled order, then the head. */
	public static java.util.List<String> villagerSlots(int k, double r) {
		java.util.List<String> order = r < 0.5 ? java.util.List.of("feet", "chest", "legs", "head")
				: java.util.List.of("feet", "legs", "chest", "head");
		return order.subList(0, Math.max(0, Math.min(4, k)));
	}

	/** The Wardrobe set for a biome: snowy, taiga, jungle by tag, else desert or savanna by climate; null for none. */
	public static String biomeSet(boolean snowy, boolean taiga, boolean jungle, TempCurves.Climate c) {
		if (snowy) return "snowy";
		if (taiga) return "taiga";
		if (jungle) return "jungle";
		return c == null ? null : hotClothes(c);
	}

	/** Cold sets warm, the others cool. */
	public static boolean coldSet(String set) {
		return "snowy".equals(set) || "taiga".equals(set);
	}

	/** Whether a Wardrobe set has a piece for the slot (jungle and savanna have no hat). */
	public static boolean setHas(String set, String slot) {
		return !slot.equals("head") || !("jungle".equals(set) || "savanna".equals(set));
	}

	/** Armor item path suffix for a slot. */
	public static String piece(String slot) {
		return switch (slot) {
			case "head" -> "helmet";
			case "chest" -> "chestplate";
			case "legs" -> "leggings";
			default -> "boots";
		};
	}

	/** Hot biomes, where villagers spawn in Wardrobe clothes (CS-75): desert clothes in dry and arid, savanna in tropical. */
	public static String hotClothes(TempCurves.Climate c) {
		return switch (c) {
			case DRY, ARID, PERMANENT_SUMMER -> "desert";
			case TROPICAL -> "savanna";
			default -> null;
		};
	}

	// ── conversions and the reading interval (rows temperature #82, #83) ──

	/**
	 * Conversion progress after {@code elapsed} more ticks at a converting level (CS-76): one minute at cold or hot,
	 * {@link MobParams#convertExtremeTicks} at freezing or burning; the mob turns when it reaches 1.
	 */
	public static double convertProgress(double progress, int elapsed, boolean extreme, MobParams mp) {
		int need = Math.max(1, extreme ? mp.convertExtremeTicks : mp.convertTicks);
		return progress + (double) elapsed / need;
	}

	/**
	 * Ticks to the mob's next reading (CS-78): {@link MobParams#intervalNear} near extreme temperatures (2 or more levels
	 * outside its range, being hurt or turning, or a heat or cold source, heated water or snow changed the reading),
	 * else {@link MobParams#intervalCalm}.
	 */
	public static int nextInterval(Outcome o, boolean nearSource, MobParams mp) {
		boolean near = nearSource || Math.abs(o.off) >= 2 || o.damageEvery > 0 || o.convert != 0 || o.split > 0;
		return near ? mp.intervalNear : mp.intervalCalm;
	}

	/**
	 * Frozen mobs do not burn in daylight (row temperature #151): in biomes cold all year, while it snows there, and all
	 * winter where there is a winter.
	 */
	public static boolean noSunburn(Kind kind, TempCurves.Climate c, boolean winter, boolean snowing) {
		if (kind != Kind.FROZEN) return false;
		if (alwaysCold(c) || snowing) return true;
		return winter && c != TempCurves.Climate.TROPICAL && c != TempCurves.Climate.DRY && c != TempCurves.Climate.ARID
				&& c != TempCurves.Climate.PERMANENT_SUMMER;
	}

	/** Cold biomes, where villagers spawn in leather (2.8). */
	public static boolean coldClimate(TempCurves.Climate c) {
		return c == TempCurves.Climate.COLD || c == TempCurves.Climate.FROZEN || c == TempCurves.Climate.EXTREME_COLD
				|| c == TempCurves.Climate.PERMANENT_WINTER;
	}

	/**
	 * Leather for a cold-biome villager from two rolls in [0,1): {feet, chest, legs}. Boots {@code bootsChance}; with
	 * boots, chestplate only, leggings only or both by their shares (2.8: 38/38/25); never a helmet.
	 */
	public static boolean[] villagerLeather(double r1, double r2, MobParams mp) {
		boolean[] out = new boolean[3];
		if (r1 >= mp.bootsChance) return out;
		out[0] = true;
		double sum = mp.chestOnly + mp.legsOnly + mp.chestAndLegs;
		if (sum <= 0) return out;
		double x = r2 * sum;
		if (x < mp.chestOnly) out[1] = true;
		else if (x < mp.chestOnly + mp.legsOnly) out[2] = true;
		else out[1] = out[2] = true;
		return out;
	}
	/** One piece a humanoid wears: armor slot name (head, feet, chest, legs), item id, dye color or -1 (undyed). */
	public record GearPiece(String slot, String item, int color) {}

	private static GearPiece robe(String piece, int color) {
		String slot = switch (piece) {
			case "helmet" -> "head";
			case "chestplate" -> "chest";
			case "leggings" -> "legs";
			default -> "feet";
		};
		return new GearPiece(slot, "immersive_armors:robe_" + piece, color);
	}

	// Villager clothing colors (row temperature #95). Boots draw from a dark palette, pants and helmets from a neutral
	// one: a color between two palette entries (or plain leather), its brightness nudged a little; a small share is any
	// color. Chestplates are any color. Robes lean vibrant: any hue, strong saturation, mid to high brightness.
	public static final double VILLAGER_ANY_SHARE = 0.1;
	private static final int[] DARK = {-1, 0x835432, 0x9D9D97, 0x474F52, 0x1D1D21, 0x5E7C16, 0xF9801D, 0x5A3A22};
	private static final int[] NEUTRAL = {-1, 0x3C44AA, 0x3AB3DA, 0x835432, 0x9D9D97, 0x474F52, 0x1D1D21, 0xC9A23A, 0xEDE3C8};

	/** HSV in [0,1] to RGB. */
	public static int hsv(double h, double s, double v) {
		h = (h % 1 + 1) % 1 * 6;
		int i = (int) h;
		double f = h - i, p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
		double r, g, b;
		switch (i) {
			case 0 -> { r = v; g = t; b = p; }
			case 1 -> { r = q; g = v; b = p; }
			case 2 -> { r = p; g = v; b = t; }
			case 3 -> { r = p; g = q; b = v; }
			case 4 -> { r = t; g = p; b = v; }
			default -> { r = v; g = p; b = q; }
		}
		return ((int) Math.round(r * 255) << 16) | ((int) Math.round(g * 255) << 8) | (int) Math.round(b * 255);
	}

	private static int any(double r1, double r2, double r3) {
		return hsv(r1, r2, 0.12 + 0.88 * r3);
	}

	private static int mix(int a, int b, double t, double bright) {
		int out = 0;
		for (int sh = 16; sh >= 0; sh -= 8) {
			double c = (((a >> sh) & 255) * (1 - t) + ((b >> sh) & 255) * t) * bright;
			out |= (int) Math.max(0, Math.min(255, Math.round(c))) << sh;
		}
		return out;
	}

	/**
	 * A villager piece's color for five rolls in [0,1): an RGB value, or -1 for plain leather. {@code slot} is head,
	 * chest, legs or feet; {@code robe} picks the vibrant robe rule (clerics).
	 */
	public static int villagerColor(String slot, boolean robe, double r1, double r2, double r3, double r4, double r5) {
		if (robe) return hsv(r1, 0.6 + 0.4 * r2, 0.5 + 0.45 * r3);
		if (slot.equals("chest") || r1 < VILLAGER_ANY_SHARE) return any(r2, r3, r4);
		int[] pal = slot.equals("feet") ? DARK : NEUTRAL;
		int i = Math.min(pal.length - 1, (int) (r2 * pal.length));
		if (pal[i] < 0) return -1;
		int j = 1 + Math.min(pal.length - 2, (int) (r3 * (pal.length - 1)));
		return mix(pal[i], pal[j], r4 * 0.5, 0.9 + 0.2 * r5);
	}

	/**
	 * A cleric robe's colors {head, chest, legs, feet} for five rolls in [0,1) (row temperature #95): one vibrant color,
	 * or two, split either top (hood, chest) against bottom (legs, boots) or hood and boots against chest and legs. The
	 * second color's hue is at least 0.15 away from the first's.
	 */
	public static int[] clericColors(double r1, double r2, double r3, double r4, double r5) {
		int a = hsv(r2, 0.6 + 0.4 * r3, 0.5 + 0.45 * r4);
		int b = hsv(r2 + 0.15 + 0.7 * r5, 0.6 + 0.4 * r4, 0.5 + 0.45 * r3);
		if (r1 < 1.0 / 3) return new int[] {a, a, a, a};
		if (r1 < 2.0 / 3) return new int[] {a, a, b, b};
		return new int[] {a, b, b, a};
	}

	/** Clerics wear a full robe (row temperature #95), in {@link #clericColors}. */
	public static final String[] CLERIC_ROBE = {"helmet", "chestplate", "leggings", "boots"};

	// Every piece a humanoid can drop is worn from spawn, in every climate, and never drawn (the illager, witch and
	// villager models have no armor layer). Leather and robes are dyed the cloth color of the mob's own texture (median
	// of the texture region: jacket front upper half for chest, lower part for legs, leg bottom for feet; CS-150, CS-121,
	// row temperature #93). Robes are dyeable (Immersive Armors DyeableExtendedArmorItem).
	private static final java.util.Map<String, java.util.List<GearPiece>> HUMANOID_GEAR = java.util.Map.of(
			"minecraft:pillager", java.util.List.of(new GearPiece("feet", "minecraft:leather_boots", 0x4F2B19),
					new GearPiece("chest", "minecraft:leather_chestplate", 0x391E1E),
					new GearPiece("legs", "minecraft:leather_leggings", 0x1E2A2A)),
			"minecraft:vindicator", java.util.List.of(new GearPiece("feet", "minecraft:leather_boots", 0x3B3734),
					new GearPiece("chest", "minecraft:leather_chestplate", 0x3B3734),
					new GearPiece("legs", "minecraft:leather_leggings", 0x255557)),
			"minecraft:evoker", java.util.List.of(new GearPiece("feet", "immersive_armors:robe_boots", 0x565B5C),
					new GearPiece("chest", "immersive_armors:robe_chestplate", 0x1E1F24),
					new GearPiece("legs", "immersive_armors:robe_leggings", 0x1E1C1A)),
			"minecraft:illusioner", java.util.List.of(new GearPiece("feet", "immersive_armors:robe_boots", 0x565B5C),
					new GearPiece("chest", "immersive_armors:robe_chestplate", 0x115187),
					new GearPiece("legs", "immersive_armors:robe_leggings", 0x0E4B7E)),
			// witches: the apprentice hat (drawn by its own layer) and robes dyed the witch's purple
			"minecraft:witch", java.util.List.of(new GearPiece("head", "creativeatmosphere:apprentice_witch_hat", -1),
					robe("boots", 0x30174D), robe("chestplate", 0x30174D), robe("leggings", 0x30174D)),
			// the wandering trader's robe: jacket back face (the front is open), leg bottom for the boots
			// hood, chest and legs in the coat's color
			"minecraft:wandering_trader", java.util.List.of(robe("helmet", 0x435482),
					new GearPiece("feet", "immersive_armors:robe_boots", 0x784A37),
					new GearPiece("chest", "immersive_armors:robe_chestplate", 0x435482),
					new GearPiece("legs", "immersive_armors:robe_leggings", 0x435482)));

	/** Magic humanoids whose robe pieces may spawn upgraded to Divine (CS-150, row temperature #80); clerics roll in robeCleric. */
	public static final java.util.Set<String> MAGIC_HUMANOIDS = java.util.Set.of("minecraft:evoker", "minecraft:illusioner",
			"minecraft:witch");

	/**
	 * A magic humanoid's robe piece (CS-150): the Divine piece instead at the cleric chance ({@link #divineChance}), kept
	 * in the same color; any other item or mob unchanged.
	 */
	public static String upgradedRobe(String entityId, String item, double roll) {
		String pre = "immersive_armors:robe_";
		if (!MAGIC_HUMANOIDS.contains(entityId) || !item.startsWith(pre)) return item;
		String piece = item.substring(pre.length());
		return roll < divineChance(piece) ? "immersive_armors:divine_" + piece : item;
	}

	/** Worn witch hats drop with this chance (the vanilla default is 8.5%); the loot table drops none (row temperature #94). */
	public static final float WITCH_HAT_DROP_CHANCE = 0.05F;

	/** Gear a humanoid wears from spawn in every climate (rows temperature #80, #93, #94, #95); empty for other mobs. */
	public static java.util.List<GearPiece> humanoidGear(String entityId) {
		return HUMANOID_GEAR.getOrDefault(entityId, java.util.List.of());
	}

	/** Hostile humanoids (pillagers, illagers, witches): their worn armor is offset so their defense stays vanilla. */
	public static boolean hostileHumanoid(String entityId) {
		return HUMANOID_GEAR.containsKey(entityId) && !"minecraft:wandering_trader".equals(entityId);
	}

	/**
	 * The wandering trader's acclimation, every reading (row temperature #94): moves at most {@code step} points toward the
	 * shift that would make this reading comfortable, within {@code cap}.
	 */
	public static double traderPull(double shift, double reading, double cap, double step, TempParams p) {
		double want = Math.max(-cap, Math.min(cap, reading - TempScale.comfortableCenter(p)));
		return shift + Math.max(-step, Math.min(step, want - shift));
	}
}
