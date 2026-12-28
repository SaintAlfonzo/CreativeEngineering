// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.weather;

import codyhuh.breezy.BreezyConfig;
import codyhuh.breezy.common.network.BreezyNetworking;
import codyhuh.breezy.common.network.NewWindSavedData;
import codyhuh.breezy.common.network.WindDirectionPacket;
import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

/**
 * Breezy's wind by the weather (row {@code temperature #154}): rain doubles and thunder triples the wind that pushes a
 * hot air balloon ({@code mixin/BreezyBalloonWindMixin}), how often its direction shifts ({@link #onLevelTick}) and its
 * wind particles ({@code mixin/BreezyWindParticleMixin}). Registered only with Breezy loaded.
 */
public final class BalloonWind {

	private BalloonWind() {}

	/** 1 in clear weather, {@code [weather.wind]} rain (2) or thunder (3). */
	public static int factor(Level level) {
		if (!AtmosphereConfig.SPEC.isLoaded()) return 1;
		if (level.isThundering()) return AtmosphereConfig.WEATHER.windThunder.get();
		return level.isRaining() ? AtmosphereConfig.WEATHER.windRain.get() : 1;
	}

	/**
	 * The extra direction shifts: Breezy shifts once per {@code wind_period_length}; with factor n, n - 1 more are
	 * spread over that period. The wind is one set of directions for every dimension, so only the overworld's clock and
	 * weather count.
	 */
	public static void onLevelTick(TickEvent.LevelTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) return;
		try {
			int factor = factor(level);
			if (factor <= 1) return;
			int period = BreezyConfig.COMMON.windPeriodLength.get();
			long now = level.getGameTime();
			if (now % period == 0 || now % Math.max(1, period / factor) != 0) return;
			NewWindSavedData.resetWindDirections((int) now, BreezyConfig.COMMON.changePercentage.get());
			NewWindSavedData data = level.getDataStorage().computeIfAbsent(NewWindSavedData::new,
					() -> new NewWindSavedData(level.getSeed()), "breezy.savedata");
			data.setDirty();
			for (ServerPlayer p : level.getServer().getPlayerList().getPlayers()) {
				BreezyNetworking.sendToPlayer(new WindDirectionPacket(data), p);
			}
		} catch (Throwable t) {
			HookFaults.once("BalloonWind", t);
		}
	}
}
