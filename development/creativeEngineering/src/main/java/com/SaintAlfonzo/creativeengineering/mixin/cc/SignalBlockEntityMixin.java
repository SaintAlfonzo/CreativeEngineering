// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;

/** Tells computers about a train signal's new state (#225). */
@Mixin(value = SignalBlockEntity.class, remap = false)
public abstract class SignalBlockEntityMixin {
	@Inject(method = "enterState", at = @At(value = "INVOKE",
			target = "Lcom/simibubi/create/content/trains/signal/SignalBlockEntity;notifyUpdate()V"))
	private void creativeengineering$event(SignalBlockEntity.SignalState state, CallbackInfo ci) {
		ComputerParts.queue((SignalBlockEntity) (Object) this, "train_signal_state_change", state.toString());
	}
}
