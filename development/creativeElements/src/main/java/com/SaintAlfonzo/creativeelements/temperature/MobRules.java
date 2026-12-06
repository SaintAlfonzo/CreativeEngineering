// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.Locale;

import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;

/**
 * What temperature does to a mob (plan_cold_sweat.md 2.8; rows temperature #9, #21 to #25; rulings EX-10, EX-14).
 * Pure Java: the game side ({@link MobTemperature}) reads the mob's surroundings and applies the {@link Outcome}.
 *
 * Each mob has a {@link Kind} and a {@link Range} (feature_writeup/cold_sweat/mob_temperature.csv). "+n" is how many
 * levels the mob is outside its comfortable range: its felt level minus the range shift. Animals feel 1 level less
 * (the pull toward the middle). The fire, heat, flesh, slime, magma cube, creeper and bug tables are by level as
 * written in 2.8 and ignore the range.
 */
public final class MobRules {

	private MobRules() {}

	public enum Kind {
		ANIMAL, WATER, VILLAGER, SKELETON, ZOMBIE, FIRE, HEAT, FLESH, SLIME, MAGMA_CUBE, CREEPER, BUG, GENERIC, IMMUNE;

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

	/** One mob type's row. */
	public record Profile(Kind kind, Range range, boolean small) {
		public static final Profile NONE = new Profile(Kind.IMMUNE, Range.NONE, false);

		public boolean immune() {
			return kind == Kind.IMMUNE || range == Range.NONE;
		}

		/** Animals and bugs do not feel time of day or height (bugs not depth either); water mobs only their water. */
		public boolean noTimeOrHeight() {
			return kind == Kind.ANIMAL || kind == Kind.BUG;
		}

		/** "kind,range[,small|large]" (the config override form). */
		public static Profile parse(String kind, String range, String size) {
			Kind k = Kind.parse(kind);
			Range r = range == null || range.isBlank() ? Range.TEMPERATE : Range.parse(range);
			if (k == null || r == null) return null;
			return new Profile(k, r, "small".equalsIgnoreCase(size == null ? "" : size.trim()));
		}
	}

	// ── reading ─────────────────────────────────────────────────────────

	/**
	 * The world temperature a mob reads from the factors of {@link TempCurves.Breakdown}: {@code total} with every factor,
	 * {@code time} and {@code height} the shares to drop for animals and bugs, {@code depth} true when the value came
	 * from the depth curves (bugs then read the surface biome's {@code base}).
	 */
	public static double reading(Profile pr, double total, double time, double height, double base, boolean depth) {
		if (pr.kind == Kind.BUG && depth) return TempScale.clamp(base);
		if (pr.noTimeOrHeight()) return TempScale.clamp(total - time - height);
		return total;
	}

	/** Felt value: the reading less the acclimation shift, plus worn warm clothing when that is on the cold side. */
	public static double felt(double reading, double shift, int warmPieces, MobParams mp, TempParams p) {
		double t = reading - shift;
		double center = TempScale.comfortableCenter(p);
		if (warmPieces > 0 && t < center) t = Math.min(center, t + warmPieces * mp.gearPoints);
		return t;
	}

	/** Signed levels outside the range: negative cold side, positive hot side; animals pulled toward the middle. */
	public static int outside(Profile pr, Level felt, MobParams mp) {
		int off = felt.steps() - pr.range.shift;
		if (pr.kind == Kind.ANIMAL && mp.animalPull > 0) {
			int n = Math.max(0, Math.abs(off) - mp.animalPull);
			off = off < 0 ? -n : n;
		}
		return off;
	}

	// ── what happens ────────────────────────────────────────────────────

	/** What one reading leads to. Amplifiers are -1 for none. */
	public static final class Outcome {
		public int slow = -1, weak = -1;
		public boolean noBreed, worseAim;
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
			return slow >= 0 || weak >= 0 || noBreed || worseAim || damageEvery > 0 || jump != 1 || knockback != 1 || convert != 0
					|| split > 0;
		}
	}

	/** The rules of 2.8 for a mob at its felt level. {@code pet}: tamed, never damaged (SN-H19). */
	public static Outcome outcome(Profile pr, Level felt, boolean pet, int size, MobParams mp) {
		Outcome o = new Outcome();
		if (pr.immune()) return o;
		int off = outside(pr, felt, mp);
		int n = Math.abs(off);
		boolean cold = off < 0;
		double d = mp.damage;
		int every = mp.damageTicks;
		switch (pr.kind) {
			case ANIMAL -> {
				if (pr.small) {
					if (n >= 1) o.noBreed = true;
					if (n >= 2) o.slow(0);
					if (n >= 3 && !pet) o.hurt(d, every, cold);
				} else {
					if (n >= 2) {
						o.noBreed = true;
						o.slow(0);
					}
				}
			}
			case WATER -> {
				if (n >= 2) {
					o.noBreed = true;
					o.slow(0);
				}
			}
			case VILLAGER -> {
				if (n >= 2) {
					o.noBreed = true;
					o.slow(0);
				}
				if (n >= 3) o.hurt(d, every, cold);
			}
			case GENERIC -> {
				if (n >= 2) o.slow(0);
				if (n >= 3) {
					o.slow(1);
					o.weak(0);
				}
			}
			case SKELETON -> {
				if (off <= -2) {
					o.slow(0);
					o.worseAim = true;
					o.convert = 1;
					o.extreme = off <= -3;
				}
			}
			case ZOMBIE -> {
				if (n >= 2) {
					o.slow(0);
					o.weak(0);
					o.convert = cold ? 1 : -1;
					o.extreme = n >= 3;
				}
			}
			case FIRE -> fire(o, felt, mp);
			case HEAT -> heat(o, felt, mp);
			case FLESH -> flesh(o, felt, mp);
			case BUG -> bug(o, felt);
			case SLIME -> {
				o.jump = mp.slimeJump[felt.ordinal()];
				if (felt == Level.HOT) o.split = mp.splitHot;
				if (felt == Level.BURNING) o.split = mp.splitBurning;
			}
			case MAGMA_CUBE -> {
				o.jump = mp.magmaJump[felt.ordinal()];
				if (felt == Level.FREEZING && size > 1) o.hurt(d * mp.netherMultiplier, (int) Math.round(every / mp.netherMultiplier), true);
			}
			case CREEPER -> o.knockback = mp.creeperKnockback[felt.ordinal()];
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

	/** Heat family: hurt burning; fine hot and warm; slowed comfortable; slowed and weak chilly; very slow and weak cold
	 *  and freezing, hurt freezing; 1.5x as hard and as often (EX-10). */
	private static void heat(Outcome o, Level l, MobParams mp) {
		double m = mp.netherMultiplier;
		switch (l) {
			case COMFORTABLE -> o.slow(0);
			case CHILLY -> {
				o.slow(0);
				o.weak(0);
			}
			case COLD, FREEZING -> {
				o.slow(2);
				o.weak(0);
			}
			default -> {}
		}
		if (l == Level.BURNING) o.hurt(mp.damage * m, (int) Math.round(mp.damageTicks / m), false);
		if (l == Level.FREEZING) o.hurt(mp.damage * m, (int) Math.round(mp.damageTicks / m), true);
	}

	/** Flesh mobs: no harm from heat; growing Slowness and Weakness from comfortable down; frost damage freezing. */
	private static void flesh(Outcome o, Level l, MobParams mp) {
		double m = mp.netherMultiplier;
		switch (l) {
			case COMFORTABLE -> {
				o.slow(0);
				o.weak(0);
			}
			case CHILLY -> {
				o.slow(1);
				o.weak(0);
			}
			case COLD, FREEZING -> {
				o.slow(2);
				o.weak(1);
			}
			default -> {}
		}
		if (l == Level.FREEZING) o.hurt(mp.damage * m, (int) Math.round(mp.damageTicks / m), true);
	}

	/** Bugs (#25): chilly Slowness I and Weakness I; cold Slowness III and Weakness II; freezing barely move or bite;
	 *  burning Slowness I; other heat nothing. */
	private static void bug(Outcome o, Level l) {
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
			case BURNING -> o.slow(0);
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
	public static double acclimationCap(Profile pr, boolean villager, MobParams mp) {
		if (pr.immune()) return 0;
		return switch (pr.kind) {
			case ANIMAL, WATER -> mp.animalAcclimation;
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
		if (cap <= 0) return 0;
		double center = TempScale.comfortableCenter(p) + pr.range.shift * p.levelPoints;
		double want = (minBase + maxBase) / 2 - center;
		if (want < 0) want = Math.min(0, want + gear);
		return Math.max(-cap, Math.min(cap, want));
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
}
