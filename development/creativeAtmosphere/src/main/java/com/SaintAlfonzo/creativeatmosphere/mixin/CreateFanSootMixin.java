// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.glass.GlassHeat;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Smoking and blasting fans dirty the glass they blow on (row temperature #148; {@link GlassHeat#fan}). */
@Mixin(value = AirCurrent.class, remap = false)
public abstract class CreateFanSootMixin {

	@Shadow @Final public IAirCurrentSource source;
	@Shadow public Direction direction;
	@Shadow public float maxDistance;

	@Shadow public abstract FanProcessingType getTypeAt(float offset);

	@Inject(method = "tick", at = @At("TAIL"), remap = false)
	private void creativeatmosphere$soot(CallbackInfo ci) {
		try {
			if (direction == null || maxDistance <= 0 || !(source.getAirCurrentWorld() instanceof ServerLevel level)) return;
			GlassHeat.fan(level, source.getAirCurrentPos(), direction, (int) Math.ceil(maxDistance) + 1, i -> {
				FanProcessingType t = getTypeAt(Math.min(i, maxDistance) - 0.5f);
				return t == AllFanProcessingTypes.SMOKING || t == AllFanProcessingTypes.BLASTING;
			});
		} catch (Throwable t) {
			HookFaults.once("CreateFanSootMixin", t);
		}
	}
}
