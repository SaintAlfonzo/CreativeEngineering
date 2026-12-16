// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.mixin.client;

import com.SaintAlfonzo.creativeoxidation.OxidationItemData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Creative pick block gives the item with the block's stage and wax (mod-integration #203). Survival picks as before: it
 * only looks for an item the player already carries, which may be the plain one. Minecraft 1.19.2 picks in
 * {@code Minecraft.pickBlock}; Forge's {@code ForgeHooks.onPickBlock} is never called.
 */
@Mixin(value = Minecraft.class, remap = false)
public abstract class PickBlockMixin {
	/** {@code m_91280_} = {@code pickBlock}; {@code getCloneItemStack} with a hit is Forge's and keeps its name. */
	@Redirect(method = "m_91280_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;getCloneItemStack(Lnet/minecraft/world/phys/HitResult;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack creativeoxidation$pickStage(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
		ItemStack picked = state.getCloneItemStack(target, level, pos, player);
		if (player.getAbilities().instabuild && !picked.isEmpty() && OxidationItemData.isTargetItem(picked)) {
			OxidationItemData.writeFromBlockState(picked, state);
		}
		return picked;
	}
}
