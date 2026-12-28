// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Machines and other mods put nothing into a Wardrobe backpack item (see WardrobeBackpackItemMixin). */
@Mixin(targets = {"net.mcreator.warbrode.item.inventory.BackpackInventoryCapability$1", "net.mcreator.warbrode.item.inventory.LargeBackpackInventoryCapability$1", "net.mcreator.warbrode.item.inventory.TravelBackpackInventoryCapability$1"}, remap = false)
public abstract class WardrobeBackpackItemHandlerMixin {

	@Inject(method = "isItemValid", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$nothingGoesIn(int slot, ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}
}
