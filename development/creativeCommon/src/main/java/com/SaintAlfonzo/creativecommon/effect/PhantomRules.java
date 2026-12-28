// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/**
 * Numbers of the phantom rules ({@link PhantomFear}, TODO mob-and-block-tweaks #14). Plain Java, no game classes
 * (tools/test_effect_rules.sh).
 */
public final class PhantomRules {

	/** The spawner rolls {@code random(time since rest) >= 72000}. */
	private static final int SPAWNER_LIMIT = 72000;
	private static final int VANILLA_DAY = 24000;

	private PhantomRules() {}

	/**
	 * A player's sleepless nights in a row. {@code day}: the day count at the last look; {@code rest}: Time Since Rest then;
	 * {@code slept}: they slept during the night that is still running.
	 */
	public record Nights(int count, long day, int rest, boolean slept) {

		/** Someone looked at for the first time, or back online: a night that ended while they were away does not count. */
		public static Nights since(int count, long day, int rest, boolean slept) {
			return new Nights(count, day, rest, slept);
		}

		/** The next look. A day begins at sunrise, so a new day means a night has ended, however long it was. */
		public Nights next(long nowDay, int nowRest, boolean night) {
			if (nowRest < rest) return new Nights(0, nowDay, nowRest, night);
			if (nowDay == day) return new Nights(count, day, nowRest, slept);
			return new Nights(nowDay > day && !slept ? count + 1 : count, nowDay, nowRest, false);
		}
	}

	public static boolean isSleepless(int nights, int needed) {
		return nights >= needed;
	}

	/**
	 * Time since rest as the spawner is given it: too little before the needed nights, after them what vanilla has one
	 * day past its own limit (1 in 4 rolls), and a day more for each night after that.
	 */
	public static int spawnerRest(int nights, int needed) {
		if (!isSleepless(nights, needed)) return 1;
		return (int) Math.min(Integer.MAX_VALUE, SPAWNER_LIMIT + VANILLA_DAY * (nights - needed + 1L));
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
