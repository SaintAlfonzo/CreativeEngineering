// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.farmersdelight;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

/**
 * Taking the item off a cutting board in creative puts it in the inventory unless the same stack is there already
 * ({@code cooking/kitchen #35}). Farmer's Delight discards it, so a knife put on the board and removed from the hotbar
 * was gone. {@code m_6227_} = use; its third {@code removeItem} call is the creative branch, the first two are survival.
 */
@Mixin(value = CuttingBoardBlock.class, remap = false)
public abstract class CuttingBoardCreativePickupMixin {

	@Redirect(method = "m_6227_", at = @At(value = "INVOKE", ordinal = 2,
			target = "Lvectorwing/farmersdelight/common/block/entity/CuttingBoardBlockEntity;removeItem()Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack ce$handBack(CuttingBoardBlockEntity board, BlockState state, Level level, BlockPos pos, Player player,
			InteractionHand hand, BlockHitResult hit) {
		ItemStack taken = board.removeItem();
		if (taken.isEmpty()) return taken;
		Inventory inventory = player.getInventory();
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			if (ItemStack.isSameItemSameTags(inventory.getItem(slot), taken)) return taken;
		}
		inventory.add(taken.copy());
		return taken;
	}
}
