// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Thunder in winter ({@code mod-integration #128}, plan_cold_sweat_decisions.md CS-127): Serene Seasons'
 * {@code RandomUpdateHandler.adjustWeatherFrequency} (with {@code change_weather_frequency} on) calls
 * {@code setThundering(false)} on every handler run in winter, so no winter storm lasts long enough to reach thunder
 * level 0.9: storm snow piling and SRM's falling snow ({@code compat/SrmSnowfall}, {@code compat/StormSnow}) never ran in
 * winter. With {@code [snow] winterThunder} on (the default) that call does nothing; its other changes (rain in
 * winter, shorter summer thunder gaps) stay. Gated on {@code sereneseasons} in {@code AtmosphereMixinPlugin};
 * {@code require = 0} so a changed Serene Seasons only loses the rule.
 */
@Pseudo
@Mixin(targets = "sereneseasons.handler.season.RandomUpdateHandler", remap = false)
public abstract class SereneSeasonsWinterThunderMixin {

	@Redirect(method = "adjustWeatherFrequency", remap = false, require = 0, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/storage/ServerLevelData;m_5557_(Z)V"))
	private static void creativeatmosphere$keepWinterThunder(ServerLevelData data, boolean thundering) {
		if (!thundering && AtmosphereConfig.SPEC.isLoaded() && AtmosphereConfig.SNOW.winterThunder.get()) return;
		data.setThundering(thundering);
	}
}
