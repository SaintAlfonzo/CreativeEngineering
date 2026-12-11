// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

/**
 * Pure numbers and decisions of the Frostbitten Backport content (no Minecraft classes), tested headless by
 * {@code tools/test_frostbitten.sh}. Values are Minecraft 26.4-rc-1's (plan_cold_sweat.md 2.8, rows
 * {@code temperature #20}, {@code #29}, {@code #30}); recheck against the 26.4 release.
 */
public final class FrostbittenRules {
	private FrostbittenRules() {}

	/** Frostbitten attributes: zombie defaults with these two changed. */
	public static final double MAX_HEALTH = 24.0;
	public static final double MOVEMENT_SPEED = 0.21;
	/** Ticks between melee hits (zombies: 20). */
	public static final int MELEE_INTERVAL = 30;
	/** Freezing effect ticks a melee hit gives. */
	public static final int FREEZING_ON_HIT = 60;
	/** Farthest a Frostbitten throws, in blocks. */
	public static final float THROW_RANGE = 16.0F;
	/** Throw speed of a Frostbitten and of a player. */
	public static final float MOB_THROW_SPEED = 1.6F;
	public static final float PLAYER_THROW_SPEED = 1.5F;
	/** Ice ball damage per unit of speed at impact, rounded up. */
	public static final float ICE_BALL_DAMAGE_PER_SPEED = 1.3F;
	/** Ice balls stack to 16. */
	public static final int ICE_BALL_STACK = 16;
	/** Freezing potion lengths in ticks (45 s and 90 s). */
	public static final int POTION_TICKS = 900;
	public static final int LONG_POTION_TICKS = 1800;
	/** Freeze damage while fully frozen with the Freezing effect, against 1 without. */
	public static final float FREEZING_DAMAGE_FACTOR = 1.5F;
	/** Powder snow conversions: ticks in powder snow before the conversion starts, then ticks until it happens. */
	public static final int FREEZE_AFFLICTION_TICKS = 140;
	public static final int FREEZE_CONVERSION_TICKS = 300;
	/** Sharp icicle: 4 uses, hits like a stone (or copper) knife: +1.5 attack damage, -2.0 attack speed. */
	public static final int ICICLE_DURABILITY = 4;
	public static final double ICICLE_DAMAGE = 1.5;
	public static final double ICICLE_SPEED = -2.0;

	/** Parched (26.4 desert skeleton, creative-split #7): 16 health, bow shots every 50 ticks on hard and 70 otherwise
	 * (skeletons: 20 and 40), its arrows give Weakness for 30 s. */
	public static final double PARCHED_MAX_HEALTH = 16.0;
	public static final int PARCHED_HARD_ATTACK_INTERVAL = 50;
	public static final int PARCHED_ATTACK_INTERVAL = 70;
	public static final int PARCHED_WEAKNESS_TICKS = 600;

	/** Ticks between Parched bow shots on this difficulty. */
	public static int parchedAttackInterval(boolean hard) {
		return hard ? PARCHED_HARD_ATTACK_INTERVAL : PARCHED_ATTACK_INTERVAL;
	}

	/** Ice ball damage for a hit at this speed (blocks per tick). */
	public static int iceBallDamage(double speed) {
		double d = Math.max(0.0, speed * ICE_BALL_DAMAGE_PER_SPEED);
		return (int) Math.min(Integer.MAX_VALUE, Math.ceil(d));
	}

	/** Throw spread of a mob: 14 - 4 per difficulty id (peaceful 0 .. hard 3). */
	public static float throwSpread(int difficultyId) {
		return 14 - difficultyId * 4;
	}

	/** Shortest wait between throws in ticks, by difficulty id (peaceful 0, easy 1, normal 2, hard 3). */
	public static int throwIntervalMin(int difficultyId) {
		return (int) (20.0F * switch (difficultyId) {
			case 1 -> 3.0F;
			case 3 -> 0.75F;
			default -> 1.0F;
		});
	}

	/** Longest wait between throws in ticks, by difficulty id. */
	public static int throwIntervalMax(int difficultyId) {
		return (int) (20.0F * switch (difficultyId) {
			case 1 -> 3.0F;
			case 3 -> 1.5F;
			default -> 2.0F;
		});
	}

	/**
	 * Whether a Frostbitten throws instead of walking up to hit. It needs an ice ball in its main hand and a living
	 * target within 16 blocks. Already throwing, it keeps throwing past 3 blocks; otherwise it starts past 5. Closer, it
	 * throws only when out of melee reach and its path ends at the target's block without reaching it.
	 */
	public static boolean throwMode(boolean holdsIceBall, boolean liveTarget, double distSqr, boolean throwing,
									boolean inMeleeReach, boolean pathStuck) {
		if (!holdsIceBall || !liveTarget) return false;
		if (distSqr > (double) (THROW_RANGE * THROW_RANGE)) return false;
		float threshold = throwing ? 9.0F : 25.0F;
		if (distSqr >= threshold) return true;
		if (inMeleeReach) return false;
		return pathStuck;
	}

	/** Wait after a throw, by distance (closer throws come sooner), as the ranged attack goal times it. */
	public static int nextThrowDelay(double dist, int min, int max) {
		double f = dist / THROW_RANGE;
		return (int) Math.floor(f * (max - min) + min);
	}

	/**
	 * Powder snow conversion timer of one mob (26.4's conversion tracker): {@code affliction} counts ticks spent
	 * afflicted (in powder snow, no leather or other freeze-immune armor); at {@link #FREEZE_AFFLICTION_TICKS} the
	 * conversion starts and runs {@link #FREEZE_CONVERSION_TICKS}; leaving the snow stops it and resets the count.
	 */
	public static final class FreezeTimer {
		public int affliction;
		/** Ticks left of a running conversion, -1 = not converting. */
		public int conversion = -1;

		public enum Step { NONE, STARTED, CONVERT, STOPPED }

		public boolean converting() {
			return conversion >= 0;
		}

		public Step tick(boolean afflicted) {
			if (!afflicted) {
				boolean was = converting();
				affliction = -1;
				conversion = -1;
				return was ? Step.STOPPED : Step.NONE;
			}
			if (converting()) {
				conversion--;
				return conversion < 0 ? Step.CONVERT : Step.NONE;
			}
			affliction++;
			if (affliction >= FREEZE_AFFLICTION_TICKS) {
				conversion = FREEZE_CONVERSION_TICKS;
				return Step.STARTED;
			}
			return Step.NONE;
		}
	}

	/**
	 * Frozen ticks to add at the start of a tick for an entity with the Freezing effect, so that after 1.19.2's own
	 * update in aiStep (+1 in powder snow, else -2) the net is +1 per tick up to {@code required} and no thaw, as 26.4
	 * does. {@code inSnow} is last tick's powder snow state (this tick's is not known yet).
	 */
	public static int freezingHold(int frozen, int required, boolean inSnow) {
		if (inSnow) return Math.min(required, frozen + 1);
		return Math.min(required + 2, frozen + 3);
	}
	// ---------------------------------------------------------------------------------------------------- part B: ice blocks

	/** 26.4 icicles grow (random ticks under packed ice) only while the column is shorter than this. */
	public static final int ICICLE_MAX_GROWTH = 4;
	/** 26.4 growth chance per random tick at the start of a column (an average of 5 days per segment). */
	public static final float ICICLE_GROWTH_CHANCE = 0.011377778F;
	/** An icicle melts above this block light (26.4). */
	public static final int ICICLE_MELT_LIGHT = 4;
	/** Brittle ice: ticks before the same block can crack again (26.4). */
	public static final int BRITTLE_ICE_DELAY = 24;
	/** WTHIT stages (FB-5): a column of this length or longer is named by its type (thin or thick). */
	public static final int ICICLE_TYPE_NAME_LENGTH = 3;

	/** A uniform number in [0, 1) from a position seed (splitmix64), the same on every call. */
	public static double unit(long seed) {
		long z = seed + 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z = z ^ (z >>> 31);
		return (z >>> 11) * 0x1.0p-53;
	}

	/**
	 * Whether a column shows the attached base (FB-6, FB-7): only at {@code minLength} and longer, and then on a share of
	 * columns picked by the seed of the column's first segment, so a column keeps its answer while it grows. 26.4
	 * itself is {@code minLength} 1 and share 1.
	 */
	public static boolean baseShown(int length, int minLength, double share, long startSeed) {
		return length >= Math.max(1, minLength) && unit(startSeed) < share;
	}

	/** WTHIT name of an icicle column (FB-5): "icicle" below {@link #ICICLE_TYPE_NAME_LENGTH}, else "thin" or "thick". */
	public static String icicleStageName(int length, boolean thin) {
		if (length < ICICLE_TYPE_NAME_LENGTH) return "icicle";
		return thin ? "thin" : "thick";
	}

	/**
	 * Segment kinds of a hanging (or standing) column of {@code length} from its tip: index 0 is the tip. Mirrors 26.4's
	 * thickness rule for a column that meets nothing: tip, then frustum, then middle, and base at the support end once
	 * the column is 3 or longer. Values: 0 tip, 1 frustum, 2 middle, 3 base.
	 */
	public static int segmentFromTip(int indexFromTip, int length) {
		if (indexFromTip == 0) return 0;
		if (indexFromTip == 1) return 1;
		return indexFromTip == length - 1 ? 3 : 2;
	}

	/**
	 * Length of a generated icicle in a cluster (26.4 icicle_cluster, simplified): the full {@code height} at the
	 * center, shorter toward the rim, plus {@code jitter} (-1 to 1), at least 1 and at most {@code room}.
	 */
	public static int clusterLength(int height, double dist, int radius, int jitter, int room) {
		double f = radius <= 0 ? 1.0 : Math.max(0.0, 1.0 - dist / (radius + 1.0));
		int len = (int) Math.round(height * f) + jitter;
		return Math.max(1, Math.min(room, len));
	}

	/**
	 * Chance of a column in a cluster: {@code density} within {@code radius - edge}, falling to {@code rimChance} x
	 * density at the rim (26.4 icicle_cluster: edge 3, rim 0.1).
	 */
	public static double clusterChance(double density, double dist, int radius, int edge, double rimChance) {
		double fromEdge = radius - dist;
		if (fromEdge >= edge) return density;
		double t = Math.max(0.0, fromEdge) / Math.max(1, edge);
		return density * (rimChance + (1.0 - rimChance) * t);
	}

	/**
	 * Crevasse thick spots (FB-3, FB-4, pack addition): extra stacked layers under the surface of an edge column of a
	 * crevasse with at least {@code minFootprint} columns, with {@code chance}; {@code roll} is a uniform [0, 1) draw
	 * and {@code layers} the drawn layer count. 0 means a single layer.
	 */
	public static int thickSpotLayers(boolean edge, int footprint, int minFootprint, double chance, double roll, int layers) {
		if (!edge || footprint < minFootprint || roll >= chance) return 0;
		return Math.max(0, layers);
	}

	/**
	 * Crevasse water level with an air gap under the lid (pack, CS-92): flat, {@code gap} blocks of air under the lowest
	 * lid, the gap shrunk so the highest lid has at most {@code maxGap} blocks of air (never below 0; a crevasse whose
	 * lids differ by more than {@code maxGap} has more air under its highest lids).
	 */
	public static int crevasseGapFill(int lowestLid, int highestLid, int gap, int maxGap) {
		int g = Math.max(0, Math.min(gap, maxGap - (highestLid - lowestLid)));
		return lowestLid - 1 - g;
	}
	/**
	 * Height of a large speleothem (26.4's large icicle, 1.19.2's large dripstone) at {@code dist} blocks from its axis:
	 * a cone profile from 0 at the rim to the tallest at the axis, its tip flattened within {@code bluntness} of the
	 * axis, stretched by {@code scale}. Same curve as 1.19.2's large dripstone.
	 */
	public static double speleothemHeight(double dist, double radius, double scale, double bluntness) {
		double d = Math.max(dist, bluntness);
		double r = d / radius * 0.384;
		double h = scale * (0.75 * Math.pow(r, 4.0 / 3.0) - Math.pow(r, 2.0 / 3.0) - Math.log(r) / 3.0);
		return Math.max(h, 0.0) / 0.384 * radius;
	}

	/** 26.4's ice cave bands by gradient noise value, first match wins: 0 none, 1 calcite, 2 packed ice. */
	public static int iceBand(double noise) {
		if (noise >= -0.6F && noise <= -0.5) return 1;
		if (noise >= -0.5 && noise <= 0.2F) return 2;
		if (noise >= 0.2F && noise <= 0.3F) return 1;
		if (noise >= 0.3F && noise <= 0.5) return 2;
		if (noise >= 0.5 && noise <= 0.7F) return 1;
		return 0;
	}
}
