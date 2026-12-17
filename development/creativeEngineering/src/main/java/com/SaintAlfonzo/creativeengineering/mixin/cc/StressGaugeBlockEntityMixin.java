// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.simibubi.create.content.kinetics.gauge.StressGaugeBlockEntity;

/** Tells computers about a stressometer's new stress (#225). */
@Mixin(value = StressGaugeBlockEntity.class, remap = false)
public abstract class StressGaugeBlockEntityMixin {
	@Inject(method = "updateFromNetwork", at = @At("TAIL"))
	private void creativeengineering$event(float maxStress, float currentStress, int networkSize, CallbackInfo ci) {
		StressGaugeBlockEntity self = (StressGaugeBlockEntity) (Object) this;
		if (self.isOverStressed()) ComputerParts.queue(self, "overstressed");
		else ComputerParts.queue(self, "stress_change", currentStress, maxStress);
	}
}
