// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.cats;

import java.util.function.Predicate;

/** The order an empty-hand click takes an own cat through (D9, D10). No game types, so it runs in a plain test. */
public enum ClickModes {
	SIT, FOLLOW, WANDER, GUARD;

	/**
	 * The mode after {@code now}. Wander and Guard are skipped when {@code take} refuses them; Sit and Follow always hold.
	 * {@code take} is asked once for each mode tried and sets the one it accepts.
	 */
	public static ClickModes next(ClickModes now, Predicate<ClickModes> take) {
		ClickModes mode = now;
		do {
			mode = values()[(mode.ordinal() + 1) % values().length];
		} while (!take.test(mode) && mode != SIT && mode != FOLLOW);
		return mode;
	}
}
