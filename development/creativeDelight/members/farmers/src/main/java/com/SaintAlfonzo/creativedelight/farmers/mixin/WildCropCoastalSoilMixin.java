// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.farmers.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.block.WildCropBlock;

/**
 * Wild cabbages and sea beets ({@code #creativedelight:wild_coastal_crops}) also stand on gravel
 * ({@code #creativedelight:wild_coastal_soil}; owner, 2026-12-27, farming/wild-crops #2). Farmer's Delight takes only the
 * dirt and sand tags ({@code mayPlaceOn}, SRG {@code m_6266_}); both tags are filled by the pack's farmersdelight/tags.js.
 */
@Mixin(value = WildCropBlock.class, remap = false)
public abstract class WildCropCoastalSoilMixin {
	@Unique
	private static final TagKey<Block> CE_SOIL = BlockTags.create(new ResourceLocation("creativedelight", "wild_coastal_soil"));
	@Unique
	private static final TagKey<Block> CE_CROPS = BlockTags.create(new ResourceLocation("creativedelight", "wild_coastal_crops"));

	@Inject(method = "m_6266_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativedelight$gravel(BlockState below, BlockGetter level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		if (below.is(CE_SOIL) && ((Block) (Object) this).defaultBlockState().is(CE_CROPS)) cir.setReturnValue(true);
	}
}
