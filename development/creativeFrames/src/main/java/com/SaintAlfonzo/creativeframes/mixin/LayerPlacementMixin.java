// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.block.HorizontalLayerItem;
import com.copycatsplus.copycats.content.copycat.layer.CopycatLayerBlock;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Layer goes on floors and ceilings, Horizontal Layer on walls; both add to a layer of either kind. m_5573_ = getStateForPlacement, m_6864_ = canBeReplaced. */
@Mixin(value = CopycatLayerBlock.class, remap = false)
public abstract class LayerPlacementMixin {

	@Inject(method = "m_5573_", at = @At("RETURN"), cancellable = true)
	private void creativeframes$side(BlockPlaceContext context, CallbackInfoReturnable<BlockState> cir) {
		BlockState placed = cir.getReturnValue();
		if (placed == null || context.getLevel().getBlockState(context.getClickedPos()).is(placed.getBlock())) return;
		cir.setReturnValue(placed.setValue(CopycatLayerBlock.FACING, HorizontalLayerItem.growth(context)));
	}

	@Inject(method = "m_6864_", at = @At("HEAD"), cancellable = true)
	private void creativeframes$add(BlockState state, BlockPlaceContext context, CallbackInfoReturnable<Boolean> cir) {
		if (context.getItemInHand().getItem() instanceof HorizontalLayerItem) {
			cir.setReturnValue(state.getValue(CopycatLayerBlock.LAYERS) < 8 && state.getValue(CopycatLayerBlock.FACING) == context.getClickedFace());
		}
	}
}
