// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.FanGlass;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Create fan smoking also runs every Clayworks kiln recipe when no smoking recipe matches (plan_item_physics_2.md P24). */
@Mixin(targets = "com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes$SmokingType", remap = false)
public abstract class CreateFanKilnMixin {

	@Inject(method = "canProcess", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeatmosphere$canBake(ItemStack stack, Level level, CallbackInfoReturnable<Boolean> cir) {
		try {
			if (!cir.getReturnValueZ() && FanGlass.canBake(stack, level)) cir.setReturnValue(true);
		} catch (Throwable t) {
			HookFaults.once("CreateFanKilnMixin.canProcess", t);
		}
	}

	@Inject(method = "process", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeatmosphere$bake(ItemStack stack, Level level, CallbackInfoReturnable<List<ItemStack>> cir) {
		try {
			if (cir.getReturnValue() == null) {
				List<ItemStack> out = FanGlass.bake(stack, level);
				if (out != null) cir.setReturnValue(out);
			}
		} catch (Throwable t) {
			HookFaults.once("CreateFanKilnMixin.process", t);
		}
	}
}
