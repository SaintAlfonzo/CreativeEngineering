// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.dyeing.BlockOwners;
import com.simibubi.create.content.contraptions.bearing.SailBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A sail clicked with a dye of its own color passes the color on to the sails beside it: Create's own feature, kept for
 * those who may build there. Every other dye click on a sail is {@code dyeing.WorldDye}'s, and what that refuses does nothing.
 */
@Mixin(value = SailBlock.class, remap = false)
public abstract class CreateSailDyeMixin {

	@Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$onlySpread(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack stack = player.getItemInHand(hand);
		if (DyeColor.getColor(stack) == null) return;
		boolean own = stack.getItem() instanceof DyeItem dye && dye.getDyeColor() == ((SailBlock) (Object) this).getColor();
		if (!own || !BlockOwners.mayEdit(level, player, hand, pos, state)) cir.setReturnValue(InteractionResult.PASS);
	}
}
