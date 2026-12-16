// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.CueRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;

import net.minecraft.client.Minecraft;

/**
 * The own player's wetness for Cold Sweat's water drops on the screen (row temperature #127; mixin
 * ColdSweatDropletsMixin). Read from the player's cue, so no packet of its own. Client only.
 */
public final class ScreenDrops {

	private ScreenDrops() {}

	private static float opacity = 1;

	/** 0, 0.25, 0.5 or 1; NaN before the server sent the pack's temperature. */
	public static double wetness() {
		Minecraft mc = Minecraft.getInstance();
		if (!TempClientState.known || mc.player == null) return Double.NaN;
		return switch (CueRules.wet(TempClientState.CUES.getOrDefault(mc.player.getId(), 0))) {
			case 1 -> 0.25;
			case 2 -> 0.5;
			case 3 -> 1;
			default -> 0;
		};
	}

	/** Opacity of the drops: the wetness, kept from the last wet moment so drops still fade out by themselves. */
	public static float opacity() {
		double wet = wetness();
		if (Double.isNaN(wet)) return 1;
		if (wet > 0) opacity = (float) wet;
		return opacity;
	}
}
