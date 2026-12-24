// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.Precipitation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sereneseasons.season.SeasonHooks;

/**
 * Rain or snow (CS-197, row temperature #117; {@link Precipitation}), both sides:
 * <ul>
 *   <li>{@code getBiomeTemperature(Level, ...)} at RETURN: every rain-or-snow read (renderer, Pretty Rain and Cool Rain
 *       through Creative Atmosphere's precipitationAt, snow layers, ice, melting) takes the pack's one bool. Creative
 *       Calendar's HEAD inject has already swapped a river or beach for its land (the inner call lands here).</li>
 *   <li>{@code isRainingAtHook} (Level.isRainingAt: fire, cauldrons, endermen, lightning) at HEAD: no rain below the pit
 *       floor (precipFloorY); at RETURN: no rain where the pack's bool says snow (a pit through a cave biome).</li>
 * </ul>
 * Replaces Creative Atmosphere's snow line, y80 rule and per-biome snow seasons, and the height snow hook it called.
 */
@Mixin(value = SeasonHooks.class, remap = false)
public abstract class SereneSeasonsPrecipitationMixin {

	@Inject(method = "getBiomeTemperature(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/Holder;Lnet/minecraft/core/BlockPos;)F",
			at = @At("RETURN"), cancellable = true, remap = false)
	private static void creativeatmosphere$precipitation(Level level, Holder<Biome> biome, BlockPos pos,
			CallbackInfoReturnable<Float> cir) {
		float t = cir.getReturnValueF();
		float ruled = Precipitation.temperature(level, biome, pos, t);
		if (ruled != t) cir.setReturnValue(ruled);
	}

	@Inject(method = "isRainingAtHook", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$pitFloor(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (!Precipitation.reaches(level, pos)) cir.setReturnValue(false);
	}

	@Inject(method = "isRainingAtHook", at = @At("RETURN"), cancellable = true, remap = false)
	private static void creativeatmosphere$snowIsNoRain(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && Precipitation.snowsHere(level, pos)) cir.setReturnValue(false);
	}
}
