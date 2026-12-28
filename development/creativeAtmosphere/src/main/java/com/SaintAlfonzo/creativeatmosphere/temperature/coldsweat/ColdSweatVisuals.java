// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.temperature.BodyTemperature;
import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules;
import com.SaintAlfonzo.creativeatmosphere.temperature.FoodTemp;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempClientState;
import com.SaintAlfonzo.creativeatmosphere.temperature.WorldTemperature;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Cold Sweat's own player visuals follow the pack's body temperature (plan_cold_sweat.md 2.6, CS-52, CS-58): its
 * shivering (cold and freezing), ice overlay (freezing), view sway (hot and burning) and heat blur (burning) read
 * {@link #body} through mixin ColdSweatTempEffectMixin instead of Cold Sweat's own body temperature, which the
 * bridge holds at 0. Which of Cold Sweat's effects run, and from which value, is the pack's override of
 * {@code data/cold_sweat/cold_sweat/entity/temp_effects/default_player.json} (kubejs/data). Plain common code: the
 * client reads the synced value ({@link TempClientState}).
 */
public final class ColdSweatVisuals {

	private ColdSweatVisuals() {}

	/** Cold Sweat's -100 to 100 body value for a player, or NaN to leave Cold Sweat's own (mobs, or switched off). */
	public static double body(LivingEntity entity) {
		if (!(entity instanceof Player player)) return Double.NaN;
		if (!AtmosphereConfig.TEMPERATURE.effects.coldSweatVisuals.get() || !AtmosphereConfig.TEMPERATURE.effects.effects.get()) {
			return Double.NaN;
		}
		double t;
		if (player.level.isClientSide) {
			if (!TempClientState.known) return Double.NaN;
			t = TempClientState.body; // the felt value (acclimation and food in)
		} else {
			t = BodyTemperature.felt(player);
		}
		double v = EffectRules.coldSweatBody(t, WorldTemperature.params());
		// spicy food cancels the heat penalties, view sway and heat blur included (2.13, row temperature #19)
		if (v > 0 && FoodTemp.spicy(player)) return 0;
		return v;
	}
}
