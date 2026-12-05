// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/**
 * The numbers behind Shocked (TODO effects #29, #30): plain Java with no game classes, checked by
 * {@code tools/test_shocked.sh}. Levels are 1 to 3 (I to III), 0 is not shocked.
 */
public final class ShockRules {

	/** Acting level from which a thing is blocked. */
	public static final int WALK = 1;
	public static final int LOOK = 2;
	public static final int USE = 3;

	public static final int MAX_LEVEL = 3;

	/** Ticks after a passed-on shock in which the receiver cannot pass one on itself. */
	public static final int PASS_COOLDOWN = 20;

	private ShockRules() {}

	/** Shocked acts one level lower while its target is in the air. */
	public static int acting(int level, boolean airborne) {
		return Math.max(0, Math.min(MAX_LEVEL, level) - (airborne ? 1 : 0));
	}

	/** The level a shocked entity gives on contact: III gives II, II gives I, I gives none. */
	public static int contactLevel(int from) {
		return Math.max(0, Math.min(MAX_LEVEL, from) - 1);
	}

	/** How long the level of {@link #contactLevel} lasts, in ticks. */
	public static int contactTicks(int given) {
		return given * 20;
	}

	/** True when a shock of level {@code given} is passed to a target whose own level is {@code target}. */
	public static boolean passes(int given, int target, long sinceReceived) {
		return given > 0 && given > target && sinceReceived >= PASS_COOLDOWN;
	}

	/** Immersive Engineering's shock source strength (0.5, 1.0, 1.5 for copper, electrum, steel wire) as a level. */
	public static int wireLevel(float strength) {
		return strength <= 0.5F ? 1 : strength <= 1.0F ? 2 : 3;
	}

	/** Random item use may change a block in place, but not fill an empty spot (a placement) or leave one (a break). */
	public static boolean changeAllowed(boolean wasReplaceable, boolean nowAir) {
		return !wasReplaceable && !nowAir;
	}

	/**
	 * Horizontal push direction: away from the source and back along the approach, as a unit vector. An approach of zero
	 * leaves "away" alone, and the reverse; both zero or canceling out gives no push.
	 */
	public static double[] pushDirection(double awayX, double awayZ, double approachX, double approachZ) {
		double[] away = unit(awayX, awayZ);
		double[] approach = unit(approachX, approachZ);
		double[] sum = unit(away[0] - approach[0], away[1] - approach[1]);
		return sum[0] == 0 && sum[1] == 0 ? away : sum;
	}

	private static double[] unit(double x, double z) {
		double length = Math.sqrt(x * x + z * z);
		return length < 1.0E-4 ? new double[] {0, 0} : new double[] {x / length, z / length};
	}
}
