// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/**
 * When a gear effect is put back and for how long ({@link GearEffects}, TODO effects #23). Plain Java, no game classes
 * (tools/test_effect_rules.sh).
 */
public final class GearRules {

	private GearRules() {}

	/** An effect of level {@code hasAmplifier} with {@code left} ticks has to be put back at {@code amplifier}. */
	public static boolean needsRenewal(int hasAmplifier, int left, int amplifier, int renewAt) {
		return hasAmplifier < amplifier || left <= renewAt;
	}

	/** Ticks a worn armor effect is given for. {@code passInterval}: ticks between two checks of the same entity. */
	public static int wornDuration(int seconds, int passInterval) {
		return seconds * 20 + passInterval;
	}

	/**
	 * Ticks left at which a worn armor effect is given again: one second before the configured point, because the HUD icon
	 * blinks and Night Vision flickers from 10 s left on.
	 */
	public static int wornRenewAt(int seconds, int renewSeconds, int passInterval) {
		return Math.min(wornDuration(seconds, passInterval) - 1, renewSeconds * 20 + 20 + passInterval);
	}
}
