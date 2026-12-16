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

/** Create fan blasting: more dirty shards from glass than a furnace gives (plan_item_physics_2.md P24). */
@Mixin(targets = "com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes$BlastingType", remap = false)
public abstract class CreateFanGlassMixin {

	@Inject(method = "process", at = @At("RETURN"), remap = false)
	private void creativeatmosphere$glassShards(ItemStack stack, Level level, CallbackInfoReturnable<List<ItemStack>> cir) {
		try {
			FanGlass.blasted(stack, cir.getReturnValue(), level.random);
		} catch (Throwable t) {
			HookFaults.once("CreateFanGlassMixin", t);
		}
	}
}
