// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.salt;

import java.util.List;

import com.SaintAlfonzo.creativedelight.food.Flavors;

import io.github.mortuusars.salt.Salting;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Seasoning #36 (seasonings.md): Salt's salting counts as an applied flavor for the first / last applied notes
 * ({@link Flavors#recordApplied}), so the seasoned overlay can pick salt. {@code Salting.setSalted} changes the stack
 * it is given; a stack already salted is left as it is (Salt's craft refuses it anyway).
 */
@Mixin(value = Salting.class, remap = false)
public abstract class SaltingAppliedMixin {

	@Inject(method = "setSalted", at = @At("HEAD"), remap = false, require = 1)
	private static void creativedelight$noteSalt(ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
		if (stack == null || stack.isEmpty() || Flavors.salted(stack)) {
			return;
		}
		Flavors.recordApplied(stack, !Flavors.of(stack).isEmpty(), List.of(Flavors.SALTED));
	}
}
