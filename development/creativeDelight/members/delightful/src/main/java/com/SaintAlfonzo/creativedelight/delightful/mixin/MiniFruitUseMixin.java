// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.delightful.mixin;

import com.SaintAlfonzo.creativedelight.delightful.block.MiniFruitCutting;
import net.brnbrd.delightful.common.block.CantaloupeBlock;
import net.brnbrd.delightful.common.block.MiniMelonBlock;
import net.brnbrd.delightful.common.item.DelightfulItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A knife on a placed mini melon or mini cantaloupe ({@code use}, SRG {@code m_6227_}) gives its 4 slices at once in place
 * of the block with eaten levels ({@link MiniFruitCutting}, melons-and-stems #2).
 */
@Mixin(value = {MiniMelonBlock.class, CantaloupeBlock.class}, remap = false)
public abstract class MiniFruitUseMixin {

	@Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativedelight$cutWhole(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		cir.setReturnValue(MiniFruitCutting.use(level, pos, player, hand,
				(Object) this instanceof CantaloupeBlock ? DelightfulItems.CANTALOUPE_SLICE.get() : Items.MELON_SLICE));
	}
}
