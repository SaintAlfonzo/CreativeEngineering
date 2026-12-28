// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/** Steady's speed rules ({@link SteadyRules}). Plain Java, no game classes (tools/test_effect_rules.sh). */
public final class SteadyMath {

	private SteadyMath() {}

	/** A block's speed or jump factor for a steady walker: slowdowns gone, gains kept. */
	public static float factor(float blockFactor) {
		return Math.max(1.0F, blockFactor);
	}

	/** True when the horizontal motion after a block's {@code stepOn} is less than before it. */
	public static boolean slowed(double beforeX, double beforeZ, double afterX, double afterZ) {
		return afterX * afterX + afterZ * afterZ < beforeX * beforeX + beforeZ * beforeZ;
	}
}
