// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.SaintAlfonzo.creativeengineering.create6.cc.NixieSignal;
import com.simibubi.create.compat.computercraft.ComputerCraftProxy;
import com.simibubi.create.content.contraptions.chassis.StickerBlockEntity;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.trains.observer.TrackObserverBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

/** Gives the five block entities of #225 Create's computer behavior. */
@Mixin(value = {CreativeMotorBlockEntity.class, NixieTubeBlockEntity.class, SignalBlockEntity.class, StickerBlockEntity.class,
		TrackObserverBlockEntity.class}, remap = false)
public abstract class ComputerPartsMixin {
	@Inject(method = "addBehaviours", at = @At("TAIL"))
	private void creativeengineering$computer(List<BlockEntityBehaviour> behaviours, CallbackInfo ci) {
		if (!ComputerParts.enabled()) return;
		SmartBlockEntity self = (SmartBlockEntity) (Object) this;
		behaviours.add(ComputerCraftProxy.behaviour(self));
		if (self instanceof NixieTubeBlockEntity) behaviours.add(new NixieSignal(self));
	}
}
