// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

/**
 * Dropped item weights (rows {@code item-physics #28}, {@code #29}): the numbers, free of game classes
 * (tools/test_item_weights.sh). {@link ItemWeight} says which item has which weight.
 */
public final class WeightRules {

	private WeightRules() {}

	/** {@code bounce}: share of the landing speed kept upward. {@code slide}: share of the ground speed kept per tick. */
	public enum Weight {
		VERY_LIGHT(0.0, 0.5),
		LIGHT(0.35, 0.95),
		MEDIUM(0.25, 1.0),
		HEAVY(0.12, 0.8),
		VERY_HEAVY(0.0, 0.5);

		public final double bounce, slide;

		Weight(double bounce, double slide) {
			this.bounce = bounce;
			this.slide = slide;
		}
	}

	/** What one item does. {@code sticky}: stays where it lands. {@code bounce}: multiplies the weight's bounce. */
	public record Entry(Weight weight, boolean sticky, double bounce) {
		public boolean drifts() {
			return weight == Weight.VERY_LIGHT && !sticky;
		}
	}

	public static final Entry DEFAULT = new Entry(Weight.MEDIUM, false, 1.0);

	/** Landings slower than this (blocks per tick; a drop of about a third of a block) do not bounce. */
	public static final double MIN_IMPACT = 0.15;
	/** Fastest fall of a drifting item, blocks per tick (1.2 blocks a second). */
	public static final double DRIFT_FALL = 0.06;
	/** Pull of one tick, already in the speed. */
	private static final double PULL = 0.04;
	/** Sideways push of a drifting item per tick, and the ticks of one swing. */
	public static final double DRIFT_SWAY = 0.006;
	public static final int SWING = 40;
	/** Every {@code FLIP_EVERY} ticks a drifting item turns over once, in {@code FLIP} ticks. */
	public static final int FLIP_EVERY = 100, FLIP = 24;
	private static final double ROCK = 38.0;

	/** Upward speed after landing at {@code impact} (negative: falling), or 0 to stay down. */
	public static double bounce(Entry e, double impact) {
		if (e.sticky() || impact > -MIN_IMPACT) return 0.0;
		return -impact * e.weight().bounce * e.bounce();
	}

	/** Ground speed factor per tick, on top of the block's own friction. */
	public static double slide(Entry e) {
		return e.sticky() ? 0.0 : e.weight().slide;
	}

	/** Vertical speed of a drifting item: a quick fall (thrown down) slows over a few ticks, not at once. */
	public static double driftFall(double vy) {
		double fast = -vy - PULL - DRIFT_FALL;
		return fast <= 0.0 ? Math.max(vy, -DRIFT_FALL) : -DRIFT_FALL - fast * 0.7;
	}

	/** Phase of one item, from its entity id, so that items dropped together do not swing together. */
	private static double phase(int id, double ticks) {
		return ticks + (id * 17 % SWING);
	}

	/** Sideways push this tick along the swing. */
	public static double sway(int id, double ticks) {
		return DRIFT_SWAY * Math.cos(2.0 * Math.PI * phase(id, ticks) / SWING);
	}

	/** Heading of the swing, radians: fixed per item. */
	public static double heading(int id) {
		return (id * 2.399963) % (2.0 * Math.PI);
	}

	/** Tilt in degrees: rocks with the swing, and turns over once every {@link #FLIP_EVERY} ticks. */
	public static double tilt(int id, double ticks) {
		double p = phase(id, ticks);
		double rock = ROCK * Math.sin(2.0 * Math.PI * p / SWING);
		double turn = p % FLIP_EVERY;
		if (turn >= FLIP) return rock;
		double f = turn / FLIP;
		return rock + 360.0 * f * f * (3.0 - 2.0 * f);
	}
}
