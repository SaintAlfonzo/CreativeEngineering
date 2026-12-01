// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.SaintAlfonzo.creativeflesh.biomancy.BiomancyMerges;
import com.github.elenterius.biomancy.tribute.Tribute;
import com.github.elenterius.biomancy.tribute.Tributes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A Flesh Slice is a Primordial Cradle tribute with Flesh Bits' values (A9); Elastic Fibers keep their own. */
@Mixin(value = Tributes.class, remap = false)
public abstract class BiomancyTributesMixin {

	@Shadow @Final public static Tribute FLESH_BITS;

	@Inject(method = "findExistingTribute", at = @At("HEAD"), cancellable = true)
	private static void creativeflesh$fleshSlice(ItemStack stack, CallbackInfoReturnable<Tribute> cir) {
		if (!stack.isEmpty() && BiomancyMerges.FLESH_SLICE_ITEM.isPresent() && stack.is(BiomancyMerges.FLESH_SLICE_ITEM.get())) {
			cir.setReturnValue(FLESH_BITS);
		}
	}
}
