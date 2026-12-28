// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * The text color of each temperature level: the background of its icon ({@code textures/gui/temperature/level_*.png};
 * row tooltips #27, plan_scratchpad_1214.md R25). Only the words that name a temperature or a clothing family take it,
 * the rest of a line stays plain. {@code kubejs/clothing_tooltips.js} repeats chilly, warm and hot.
 */
public final class TempColors {

	private TempColors() {}

	public static int rgb(Level level) {
		return switch (level) {
			case FREEZING -> 0x5A82E2;
			case COLD -> 0x8EB8FE;
			case CHILLY -> 0xBCCCE9;
			case COMFORTABLE -> 0x649832;
			case WARM -> 0xFFC100;
			case HOT -> 0xE38A1D;
			// the icon's 6B1317 is too dark to read on a tooltip: the same hue, lighter
			case BURNING -> 0xD0252D;
		};
	}
}
