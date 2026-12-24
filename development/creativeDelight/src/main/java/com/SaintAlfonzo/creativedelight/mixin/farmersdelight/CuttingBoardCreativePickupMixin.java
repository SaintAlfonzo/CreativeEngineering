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
import vectorwing.farmersdelight.common.tag.ForgeTags;

/**
 * Taking the item off a cutting board in creative puts it in the inventory; Farmer's Delight discards it. A knife always
 * comes back, also when the hotbar still holds the same one, as placing in creative leaves it there
 * ({@code kitchen #44}); anything else only when the same stack is not there already ({@code cooking/kitchen #35}).
 * {@code m_6227_} = use; its third {@code removeItem} call is the creative branch, the first two are survival. The main
 * hand is empty there, so the inventory has a free slot.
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
		if (!taken.is(ForgeTags.TOOLS_KNIVES)) {
			for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
				if (ItemStack.isSameItemSameTags(inventory.getItem(slot), taken)) return taken;
			}
		}
		inventory.add(taken.copy());
		return taken;
	}
}
