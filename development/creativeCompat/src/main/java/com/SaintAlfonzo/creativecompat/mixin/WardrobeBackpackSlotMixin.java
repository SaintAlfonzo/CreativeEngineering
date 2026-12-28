// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every slot of Wardrobe's backpack screens asks this: nothing goes in (see WardrobeBackpackItemMixin). */
@Mixin(targets = {"net.mcreator.warbrode.procedures.CantPlaceItemInBackpackProcedure"}, remap = false)
public abstract class WardrobeBackpackSlotMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private static void creativeengineering$nothingGoesIn(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(true);
	}
}
