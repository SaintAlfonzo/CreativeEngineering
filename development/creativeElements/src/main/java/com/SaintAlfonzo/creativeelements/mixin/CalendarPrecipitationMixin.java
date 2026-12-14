// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.mixin;

import com.SaintAlfonzo.creativecalendar.seasons.SeasonTypes;
import com.SaintAlfonzo.creativeelements.temperature.Precipitation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pit floor for Creative Calendar's {@link SeasonTypes#precipitationAt} (CS-197, row temperature #117): nothing falls
 * below precipFloorY, so Pretty Rain's particles and sounds, Cool Rain's sounds, the world temperature's weather factor
 * and the pack's snowfall stop there. Rain or snow above it comes from {@link Precipitation} through Serene Seasons'
 * temperature ({@code SereneSeasonsPrecipitationMixin}).
 */
@Mixin(value = SeasonTypes.class, remap = false)
public abstract class CalendarPrecipitationMixin {

	@Inject(method = "precipitationAt", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeelements$pitFloor(Level level, Holder<Biome> biome, BlockPos pos,
			CallbackInfoReturnable<Biome.Precipitation> cir) {
		if (!Precipitation.reaches(level, pos)) cir.setReturnValue(Biome.Precipitation.NONE);
	}
}
