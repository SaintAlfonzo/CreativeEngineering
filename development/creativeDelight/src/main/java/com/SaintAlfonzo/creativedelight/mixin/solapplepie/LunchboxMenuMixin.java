// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.solapplepie;

import com.SaintAlfonzo.creativedelight.lunchbox.LunchboxOrder;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainer;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** The order button on the lunchbox screen (vanilla's menu button packet; client side LunchboxClient). */
@Mixin(value = FoodContainer.class, remap = false)
public abstract class LunchboxMenuMixin extends AbstractContainerMenu {
	@Shadow
	public ItemStack containerItem;

	protected LunchboxMenuMixin(MenuType<?> type, int id) {
		super(type, id);
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (containerItem == null || !LunchboxOrder.set(containerItem, id)) return false;
		creativedelight$settle(player);
		return true;
	}

	/** Food put in or taken out: a random box gets its seed, an emptied one drops it. */
	@Override
	public void removed(Player player) {
		super.removed(player);
		if (containerItem != null) creativedelight$settle(player);
	}

	@Unique
	private void creativedelight$settle(Player player) {
		if (player.level.isClientSide) return;
		LunchboxOrder.settle(containerItem, FoodContainerItem.getInventory(containerItem), player.getRandom());
	}
}
