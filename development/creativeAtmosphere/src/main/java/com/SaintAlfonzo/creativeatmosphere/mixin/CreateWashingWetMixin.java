// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.Wetness;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** Create's fan washing wets players at the water's temperature (plan_cold_sweat.md 2.10, row temperature #13). */
@Mixin(targets = "com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes$SplashingType", remap = false)
public abstract class CreateWashingWetMixin {

	@Inject(method = "affectEntity", at = @At("HEAD"), remap = false)
	private void creativeatmosphere$wet(Entity entity, Level level, CallbackInfo ci) {
		try {
			Wetness.washed(entity, level);
		} catch (Throwable t) {
			HookFaults.once("CreateWashingWetMixin", t);
		}
	}
}
