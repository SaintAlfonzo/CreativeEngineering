// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.simibubi.create.compat.computercraft.implementation.ComputerBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraftforge.common.util.NonNullSupplier;

/** Create's list of peripherals ends in a throw; ours (#225) are asked for first. */
@Mixin(value = ComputerBehaviour.class, remap = false)
public abstract class ComputerBehaviourMixin {
	@Inject(method = "getPeripheralFor", at = @At("HEAD"), cancellable = true)
	private static void creativeengineering$peripheral(SmartBlockEntity be, CallbackInfoReturnable<NonNullSupplier<IPeripheral>> cir) {
		NonNullSupplier<IPeripheral> ours = ComputerParts.peripheralFor(be);
		if (ours != null) cir.setReturnValue(ours);
	}
}
