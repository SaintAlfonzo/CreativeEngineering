// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.cozy.cozysimprovedcats.classes.custom.DreamerHandler;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * With a full inventory Cozy dropped one bottle of a Dreamer's gift whatever its size, and with room for a part of it
 * nothing. What does not fit is dropped here ({@code m_36054_} is Inventory.add), so Cozy's own drop never comes.
 */
@Mixin(value = DreamerHandler.class, remap = false)
public abstract class CozyDreamerBottlesMixin {

	@Redirect(method = "tryActivateAbility", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/entity/player/Inventory;m_36054_(Lnet/minecraft/world/item/ItemStack;)Z"))
	private boolean creativecompat$wholeGift(Inventory inventory, ItemStack bottles) {
		inventory.add(bottles);
		if (!bottles.isEmpty()) inventory.player.drop(bottles, false);
		return true;
	}
}
