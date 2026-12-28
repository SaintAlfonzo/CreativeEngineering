// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/**
 * Numbers of the phantom rules ({@link PhantomFear}, TODO mob-and-block-tweaks #14). Plain Java, no game classes
 * (tools/test_effect_rules.sh).
 */
public final class PhantomRules {

	/** Vanilla: phantoms can come for a player who has not slept for 72000 ticks (3 vanilla days, one hour of play). */
	public static final int VANILLA_LIMIT_TICKS = 72000;

	private PhantomRules() {}

	/** Ticks without sleep after which phantoms come. */
	public static long limitTicks(double multiplier) {
		return Math.round(VANILLA_LIMIT_TICKS * multiplier);
	}

	/** Time since rest as the spawner is given it: divided, so its fixed 72000 stands for {@link #limitTicks}. */
	public static int spawnerRest(int ticksSinceRest, double multiplier) {
		return multiplier <= 0 ? ticksSinceRest : (int) Math.min(Integer.MAX_VALUE, ticksSinceRest / multiplier);
	}

	public static boolean isSleepless(int ticksSinceRest, double multiplier) {
		return ticksSinceRest >= limitTicks(multiplier);
	}

	/** Where to fly: {@code distance} blocks straight away from (fromX, fromZ), a little up. Never the same point. */
	public static double[] awayFrom(double x, double y, double z, double fromX, double fromZ, double distance) {
		double dx = x - fromX;
		double dz = z - fromZ;
		double length = Math.sqrt(dx * dx + dz * dz);
		if (length < 1.0E-3) {
			dx = 1;
			dz = 0;
			length = 1;
		}
		return new double[] {x + dx / length * distance, y + distance / 3, z + dz / length * distance};
	}
}
