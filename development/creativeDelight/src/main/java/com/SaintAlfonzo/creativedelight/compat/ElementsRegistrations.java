// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat;

import com.SaintAlfonzo.creativeatmosphere.surface.StuckInBlock;

/**
 * What this jar hands to Creative Atmosphere: powdered sugar's slowdown for the WTHIT speed line. Loaded only when
 * Creative Atmosphere is (CS-37, row {@code creative-split #6}; {@link CompatRegistrations#register}).
 */
final class ElementsRegistrations {
	private ElementsRegistrations() {}

	static void register() {
		StuckInBlock.register("com.SaintAlfonzo.creativedelight.food.PowderedSugarBlock", 0.9);
	}
}
