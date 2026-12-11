// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

/**
 * Pure rules of the pack's water freezing (plan_cold_sweat.md 2.12 and 11.5, rows temperature #17, #84), tested
 * headless by tools/test_temperature.sh (FreezeRulesTest). The game side is {@link Freezing}.
 *
 * The temperature is the steady one at the block (biome, season, height or underground; no weather or time of day, so
 * nothing flips between day and night), with heat sources. Two edges by place: water with sky access freezes at
 * {@code openAt} (cold) or colder, covered water at {@code coveredAt} (freezing) or colder; ice in the same place thaws
 * above the same edge (ruling CS-79 to CS-81, owner 2026-12-10).
 */
public final class FreezeRules {

	private FreezeRules() {}

	/** The edge for a place: sky access ({@code open}) or covered. */
	public static double edge(boolean open, FreezeParams f) {
		return open ? f.openAt : f.coveredAt;
	}

	/** Water at temperature {@code t} (sources included) freezes. */
	public static boolean freezes(double t, boolean open, FreezeParams f) {
		return t <= edge(open, f);
	}

	/** Ice touching water at temperature {@code t} (sources included) thaws. */
	public static boolean thaws(double t, boolean open, FreezeParams f) {
		return t > edge(open, f);
	}

	/**
	 * The coldest the place gets in a year ({@code coldestBase} = the climate's coldest season, plus the height offset)
	 * could freeze water with sky access. Thawing is limited to such places, so ice in warm biomes (builds) is never
	 * touched, and water elsewhere pays no temperature read.
	 */
	public static boolean couldFreeze(double coldestBase, double heightOffset, FreezeParams f) {
		return coldestBase + heightOffset <= Math.max(f.openAt, f.coveredAt);
	}

	/** Frozen ocean warm patch: {@code roll} (0 to 1) lets vanilla's freeze through. */
	public static boolean patchFreezes(double roll, FreezeParams f) {
		return roll < f.oceanPatchChance;
	}

	/**
	 * Mean seconds for one block to freeze (or thaw) once the temperature allows it: a block gets a random tick every
	 * 4096 / randomTickSpeed game ticks on average (16 x 16 x 16 section, randomTickSpeed picks per tick), then the chance.
	 */
	public static double meanSeconds(int randomTickSpeed, double chance) {
		if (randomTickSpeed <= 0 || chance <= 0) return Double.POSITIVE_INFINITY;
		return 4096.0 / randomTickSpeed / chance / 20.0;
	}
}
