// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTint;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.ColorResolver;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sereneseasons.handler.season.SeasonColorHandlers;
import sereneseasons.util.SeasonColorUtil;

/** Wraps the grass and foliage resolvers Serene Seasons has just set ({@link SeasonTint}; its access transformer opens them). */
@Mixin(value = SeasonColorHandlers.class, remap = false)
public abstract class SeasonTintMixin {

	@Shadow(remap = false)
	private static ColorResolver originalGrassColorResolver;
	@Shadow(remap = false)
	private static ColorResolver originalFoliageColorResolver;

	@Inject(method = "registerGrassAndFoliageColorHandlers", at = @At("RETURN"), remap = false)
	private static void creativeatmosphere$perPosition(CallbackInfo ci) {
		try {
			ObfuscationReflectionHelper.setPrivateValue(BiomeColors.class, null, SeasonTint.wrap(BiomeColors.GRASS_COLOR_RESOLVER,
					originalGrassColorResolver, SeasonColorUtil::applySeasonalGrassColouring), "f_108789_");
			ObfuscationReflectionHelper.setPrivateValue(BiomeColors.class, null, SeasonTint.wrap(BiomeColors.FOLIAGE_COLOR_RESOLVER,
					originalFoliageColorResolver, SeasonColorUtil::applySeasonalFoliageColouring), "f_108790_");
		} catch (Throwable t) {
			HookFaults.once("SeasonTintMixin", t);
		}
	}
}
