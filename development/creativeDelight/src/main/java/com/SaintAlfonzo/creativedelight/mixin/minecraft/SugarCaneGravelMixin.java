// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Sugar cane also stands on gravel ({@code #creativedelight:wild_coastal_soil}) with water beside it, as on sand (owner,
 * 2026-12-27, farming/wild-crops #2). {@code canSurvive}, SRG {@code m_7898_}.
 */
@Mixin(value = SugarCaneBlock.class, remap = false)
public abstract class SugarCaneGravelMixin {
	@Unique
	private static final TagKey<Block> CREATIVEDELIGHT$SOIL = BlockTags.create(new ResourceLocation("creativedelight", "wild_coastal_soil"));

	@Inject(method = "m_7898_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativedelight$gravel(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		BlockPos below = pos.below();
		if (!level.getBlockState(below).is(CREATIVEDELIGHT$SOIL)) return;
		for (Direction side : Direction.Plane.HORIZONTAL) {
			BlockPos beside = below.relative(side);
			if (level.getFluidState(beside).is(FluidTags.WATER) || level.getBlockState(beside).is(Blocks.FROSTED_ICE)) {
				cir.setReturnValue(true);
				return;
			}
		}
	}
}
