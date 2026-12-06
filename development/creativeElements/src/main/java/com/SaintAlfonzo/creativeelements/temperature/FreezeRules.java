// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

/**
 * Pure rules of the pack's water freezing (plan_cold_sweat.md 2.12, row temperature #17), tested headless by
 * tools/test_temperature.sh (FreezeRulesTest). The game side is {@link Freezing}.
 *
 * One temperature decides both ways: the steady temperature at the water (biome, season, height or underground; no
 * weather or time of day, so nothing flips between day and night), with heat sources. Water freezes at
 * {@code freezeAt} or colder and the ice thaws at {@link #thawEdge} or warmer; between the two nothing changes, so a
 * block never flips back and forth on the same edge.
 */
public final class FreezeRules {

	private FreezeRules() {}

	/** The thaw edge: thawAt, at least minGap above freezeAt. */
	public static double thawEdge(FreezeParams f) {
		return Math.max(f.thawAt, f.freezeAt + Math.max(0, f.minGap));
	}

	/** Covered water at temperature {@code t} (sources included) freezes. */
	public static boolean freezes(double t, FreezeParams f) {
		return t <= f.freezeAt;
	}

	/** Covered ice at temperature {@code t} (sources included) thaws. */
	public static boolean thaws(double t, FreezeParams f) {
		return t >= thawEdge(f);
	}

	/**
	 * The coldest the place gets in a year ({@code coldestBase} = the climate's coldest season, plus the height offset)
	 * could freeze water. Thawing is limited to such places, so ice in warm biomes (builds) is never touched, and the
	 * chunk look skips the rest of the world without a scan.
	 */
	public static boolean couldFreeze(double coldestBase, double heightOffset, FreezeParams f) {
		return coldestBase + heightOffset <= f.freezeAt;
	}

	/** Frozen ocean warm patch: {@code roll} (0 to 1) lets vanilla's freeze through. */
	public static boolean patchFreezes(double roll, FreezeParams f) {
		return roll < f.oceanPatchChance;
	}

	/**
	 * Mean seconds for one ice block to freeze one given covered neighbor (or to thaw with one water face): a block
	 * gets a random tick every 4096 / randomTickSpeed game ticks on average (16 x 16 x 16 section, randomTickSpeed
	 * picks per tick), then the chance, then one face of six.
	 */
	public static double meanSeconds(int randomTickSpeed, double chance) {
		if (randomTickSpeed <= 0 || chance <= 0) return Double.POSITIVE_INFINITY;
		return 4096.0 / randomTickSpeed / chance * 6 / 20.0;
	}

	/** Mean seconds until one given column of a chunk is looked at by the chunk look (one column of 256 per seedOneIn ticks). */
	public static double seedColumnSeconds(FreezeParams f) {
		if (f.seedOneIn <= 0) return Double.POSITIVE_INFINITY;
		return 256.0 * f.seedOneIn / 20.0;
	}
}
