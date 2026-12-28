// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hoppers and machines put nothing into a placed Wardrobe backpack, but still take out (see WardrobeBackpackItemMixin).
 * Picking up and placing a backpack sets its slots directly, so its contents still move along. */
@Mixin(targets = {"net.mcreator.warbrode.block.entity.BackpackBlockBlockEntity", "net.mcreator.warbrode.block.entity.LargeBackpackBlockBlockEntity", "net.mcreator.warbrode.block.entity.TravelBackpackBlockBlockEntity"}, remap = false)
public abstract class WardrobeBackpackBlockEntityMixin {

	@Inject(method = "m_7013_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$nothingGoesIn(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}
}
