// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat.ColdSweatVisuals;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Cold Sweat's temperature effects (shivering, ice overlay, view sway, heat blur) read the pack's body temperature for
 * players (plan_cold_sweat.md 2.6, CS-58; temperature/coldsweat/ColdSweatVisuals): HEAD of
 * {@code TempEffect#getTemperature(LivingEntity)}, a Cold Sweat method (own name). Applies only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.api.temperature.effect.TempEffect", remap = false)
public abstract class ColdSweatTempEffectMixin {

	@Inject(method = "getTemperature", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$packBody(LivingEntity entity, CallbackInfoReturnable<Double> cir) {
		try {
			double v = ColdSweatVisuals.body(entity);
			if (!Double.isNaN(v)) cir.setReturnValue(v);
		} catch (Throwable t) {
			HookFaults.once("ColdSweatTempEffectMixin", t);
		}
	}
}
