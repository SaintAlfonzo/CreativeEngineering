// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.SaintAlfonzo.creativeengineering.create6.cc.NixieSignal;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;

/** A nixie tube with a computer ignores redstone and the train signal behind it (#225). */
@Mixin(value = NixieTubeBlockEntity.class, remap = false)
public abstract class NixieTubeBlockEntityMixin {
	@Shadow
	public SignalBlockEntity.SignalState signalState;

	@Inject(method = "reactsToRedstone", at = @At("HEAD"), cancellable = true)
	private void creativeengineering$computer(CallbackInfoReturnable<Boolean> cir) {
		if (ComputerParts.attached((NixieTubeBlockEntity) (Object) this)) cir.setReturnValue(false);
	}

	/** Client: Create draws lamps while the state is not null; NixieTubeRendererMixin then draws the program's. */
	@Inject(method = "tick", at = @At("TAIL"))
	private void creativeengineering$signal(CallbackInfo ci) {
		NixieTubeBlockEntity self = (NixieTubeBlockEntity) (Object) this;
		if (self.getLevel() == null || !self.getLevel().isClientSide || !ComputerParts.attached(self)) return;
		NixieSignal signal = self.getBehaviour(NixieSignal.TYPE);
		signalState = signal != null && signal.lamp(0) != null ? SignalBlockEntity.SignalState.INVALID : null;
	}
}
