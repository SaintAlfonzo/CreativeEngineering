// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.CueRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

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

	/** A thunderstorm pours on the player: twice the drops (row temperature #131). */
	public static boolean pouring() {
		Minecraft mc = Minecraft.getInstance();
		return mc.level != null && mc.player != null && mc.level.getThunderLevel(1) > 0.5f
				&& mc.level.isRainingAt(mc.player.blockPosition().above());
	}

	/** Blue ice's blue and lapis (rows temperature #149, #161; defaults of CA-20). */
	private static final int COLD = 0x74A8FD, FROZEN = 0x2E52A8;

	/** The color of water drops where it is cold or freezing, {@code own} anywhere warmer. */
	public static int color(Level surroundings, int own) {
		return surroundings == Level.FREEZING ? FROZEN : surroundings == Level.COLD ? COLD : own;
	}

	/** The surroundings an entity's drops take their color from: the player's synced value, elsewhere the place's own. */
	public static Level around(Entity e) {
		if (e == Minecraft.getInstance().player && TempClientState.known) return TempClientState.worldLevel();
		return WorldTemperature.enabled() ? WorldTemperature.level(e.level, e.blockPosition()) : Level.COMFORTABLE;
	}

	/** Opacity of the drops: the wetness, kept from the last wet moment so drops still fade out by themselves. */
	public static float opacity() {
		double wet = wetness();
		if (Double.isNaN(wet)) return 1;
		if (wet > 0) opacity = (float) wet;
		return opacity;
	}
}
