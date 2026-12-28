// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat.WaterskinBridge;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Pouring a waterskin takes one of its Waterskin Uses, as drinking does (row temperature #129): HEAD of
 * {@code FilledWaterskinItem#consumeWaterskin}, which Cold Sweat calls for pours, cauldrons and the last drink and which
 * empties the skin whatever is left in it. Applies only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.common.item.FilledWaterskinItem", remap = false)
public abstract class ColdSweatWaterskinUsesMixin {

	@Inject(method = "consumeWaterskin", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$oneUse(ItemStack stack, LivingEntity entity, InteractionHand hand,
			CallbackInfoReturnable<ItemStack> cir) {
		if (WaterskinBridge.use(stack, entity)) cir.setReturnValue(stack);
	}
}
