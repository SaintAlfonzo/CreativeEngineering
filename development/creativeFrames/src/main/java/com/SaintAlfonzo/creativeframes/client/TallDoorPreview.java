// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.fizzware.dramaticdoors.forge.blocks.TallDoorBlock;
import com.fizzware.dramaticdoors.forge.state.properties.TripleBlockPart;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import xfacthd.framedblocks.api.ghost.CamoPair;
import xfacthd.framedblocks.api.ghost.GhostRenderBehaviour;

/** The preview of a tall framed door in all three parts. Loaded only with Dramatic Doors. */
public final class TallDoorPreview implements GhostRenderBehaviour {

	/** Set while the third part is drawn, which FramedBlocks' two passes do not know. */
	public boolean top;

	@Override
	public boolean hasSecondBlock(ItemStack stack, ItemStack proxied) {
		return true;
	}

	@Override
	public BlockState getRenderState(ItemStack stack, ItemStack proxied, BlockHitResult hit, BlockPlaceContext context, BlockState hitState, boolean secondPass) {
		BlockState state = GhostRenderBehaviour.super.getRenderState(stack, proxied, hit, context, hitState, secondPass);
		return state == null || !secondPass ? state : state.setValue(TallDoorBlock.THIRD, top ? TripleBlockPart.UPPER : TripleBlockPart.MIDDLE);
	}

	@Override
	public BlockPos getRenderPos(ItemStack stack, ItemStack proxied, BlockHitResult hit, BlockPlaceContext context, BlockState hitState, BlockPos pos, boolean secondPass) {
		return secondPass ? pos.above(top ? 2 : 1) : pos;
	}

	@Override
	public boolean canRenderAt(ItemStack stack, ItemStack proxied, BlockHitResult hit, BlockPlaceContext context, BlockState hitState, BlockState state, BlockPos pos) {
		for (int part = 0; part < 3; part++) {
			if (!GhostRenderBehaviour.super.canRenderAt(stack, proxied, hit, context, hitState, state, pos.above(part))) return false;
		}
		return true;
	}

	@Override
	public CamoPair readCamo(ItemStack stack, ItemStack proxied, boolean secondPass) {
		return secondPass ? CamoPair.EMPTY : GhostRenderBehaviour.super.readCamo(stack, proxied, false);
	}
}
