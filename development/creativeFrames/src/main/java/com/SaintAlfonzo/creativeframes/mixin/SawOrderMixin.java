// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.saw.FrameSaw;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.common.crafting.FramingSawRecipe;
import xfacthd.framedblocks.common.crafting.FramingSawRecipeCache;

/** The saw lists its recipes in the order of JEI instead of by mod and FramedBlocks' own block types. */
@Mixin(value = FramingSawRecipeCache.class, remap = false)
public abstract class SawOrderMixin {

	@Inject(method = "sortRecipes", at = @At("HEAD"), cancellable = true)
	private static void creativeframes$jeiOrder(FramingSawRecipe a, FramingSawRecipe b, CallbackInfoReturnable<Integer> cir) {
		cir.setReturnValue(FrameSaw.compare(a, b));
	}
}
