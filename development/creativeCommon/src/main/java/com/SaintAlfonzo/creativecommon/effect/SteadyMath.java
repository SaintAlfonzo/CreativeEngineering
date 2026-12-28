// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/** Steady's speed rules ({@link SteadyRules}). Plain Java, no game classes (tools/test_effect_rules.sh). */
public final class SteadyMath {

	private SteadyMath() {}

	/** A block's speed or jump factor for a steady walker: slowdowns gone, gains kept. */
	public static float factor(float blockFactor) {
		return Math.max(1.0F, blockFactor);
	}

	/**
	 * True when a run speed modifier counts for a steady holder: every gain, the Slowness effect ({@code slowness}) and
	 * what holds in place (a multiplier of -1 or less: a thrown pitchfork's Pinned). Any other loss does not.
	 */
	public static boolean counts(double amount, boolean multiplies, boolean slowness) {
		return amount >= 0.0 || slowness || multiplies && amount <= -1.0;
	}

	/** Upward speed after the jump event for a steady jumper: a weakened jump is put back, a stopped one (0) stays stopped. */
	public static double jump(double before, double after) {
		return after > 0.0 && after < before ? before : after;
	}

	/** True when the horizontal motion after a block's {@code stepOn} is less than before it. */
	public static boolean slowed(double beforeX, double beforeZ, double afterX, double afterZ) {
		return afterX * afterX + afterZ * afterZ < beforeX * beforeX + beforeZ * beforeZ;
	}
}
