// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.mixin;

import com.SaintAlfonzo.creativeloot.treasure.UnreadMap;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.MapCloningRecipe;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** An unread treasure map can't be copied with empty maps: every copy would find another treasure. */
@Mixin(value = MapCloningRecipe.class, remap = false)
public abstract class MapCloningRecipeMixin {

	@Inject(method = "m_5818_(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z",
			at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeloot$notUnread(CraftingContainer grid, Level level, CallbackInfoReturnable<Boolean> cir) {
		for (int i = 0; i < grid.getContainerSize(); i++) {
			if (UnreadMap.isUnread(grid.getItem(i))) {
				cir.setReturnValue(false);
				return;
			}
		}
	}
}
