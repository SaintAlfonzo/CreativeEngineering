// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;

/** Tells computers about a speedometer's new speed (#225). */
@Mixin(value = SpeedGaugeBlockEntity.class, remap = false)
public abstract class SpeedGaugeBlockEntityMixin {
	@Inject(method = "onSpeedChanged", at = @At("TAIL"))
	private void creativeengineering$event(float previous, CallbackInfo ci) {
		SpeedGaugeBlockEntity self = (SpeedGaugeBlockEntity) (Object) this;
		ComputerParts.queue(self, "speed_change", self.isOverStressed() ? 0F : self.getSpeed());
	}
}
