// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * Sticky (CS-164, row temperature #74), pure rules (tested headless by ClothingRulesTest, CSW-H51). One Sticky effect:
 * full sticky (amplifier 1) after being under a sticky fluid (chocolate, honey, milk), half sticky (amplifier 0) after
 * standing in one with the head out or touching a sticky block (honey, slime). Outside the fluid, while grounded, the
 * wearer moves at {@code stickySpeed} on blocks that slow less than that (the largest slowdown wins, no stacking); in
 * the fluid the movement drags close to lava unless Sugar Rush is on.
 */
public final class StickyRules {

	private StickyRules() {}

	public static final int NONE = 0, HALF = 1, FULL = 2;

	/** The sticky level a contact gives: eyes in a sticky fluid full, feet in one or a sticky block touched half. */
	public static int contact(boolean eyesInFluid, boolean feetInFluid, boolean stickyBlock) {
		if (eyesInFluid) return FULL;
		return feetInFluid || stickyBlock ? HALF : NONE;
	}

	/** The level after a contact: the stronger of the running level and the new contact. */
	public static int combine(int running, int contact) {
		return Math.max(Math.max(NONE, running), Math.max(NONE, contact));
	}

	/** Effect amplifier for a level (0 half, 1 full); -1 for none. */
	public static int amplifier(int level) {
		return level <= NONE ? -1 : Math.min(level, FULL) - 1;
	}

	/** Level of an effect amplifier ({@link #amplifier} reversed). */
	public static int levelOf(int amplifier) {
		return amplifier < 0 ? NONE : amplifier >= 1 ? FULL : HALF;
	}

	/**
	 * Movement speed multiplier of the Sticky effect: {@code stickySpeed} in total while grounded outside a sticky
	 * fluid, never stacking with the block's own slowdown ({@code blockFactor}, 1 = none): the slower one wins.
	 */
	public static double speedMultiplier(int level, boolean grounded, boolean inStickyFluid, double blockFactor,
			double stickySpeed) {
		if (level <= NONE || !grounded || inStickyFluid) return 1;
		double b = blockFactor > 0 && blockFactor < 1 ? blockFactor : 1;
		if (b <= stickySpeed) return 1;
		return stickySpeed / b;
	}

	/** The share of each tick's motion kept in a sticky fluid: {@code drag}, or all of it with Sugar Rush (as water). */
	public static double fluidKeep(boolean sugarRush, double drag) {
		return sugarRush ? 1 : Math.max(0, Math.min(1, drag));
	}
}
