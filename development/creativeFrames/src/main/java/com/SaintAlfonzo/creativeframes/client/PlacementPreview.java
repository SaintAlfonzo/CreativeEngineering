// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.SaintAlfonzo.creativeframes.stack.Stacking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** One preview at a time: the second piece of a double block, else Create's row, else FramedBlocks' own. */
public final class PlacementPreview {

	/** Set by Create's helper each tick: it draws a row's next block right now. */
	public static boolean row;

	/** What to draw instead of FramedBlocks' preview; {@code state} null draws nothing. */
	public record Instead(BlockPos pos, BlockState state) {}

	private PlacementPreview() {}

	public static Stacking.Target stacking(InteractionHand hand) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || !(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
		return Stacking.target(mc.level, mc.player, hand, mc.player.getItemInHand(hand), hit);
	}

	public static Instead instead() {
		Stacking.Target target = stacking(InteractionHand.MAIN_HAND);
		if (target != null) return new Instead(((BlockHitResult) Minecraft.getInstance().hitResult).getBlockPos(), target.ghost());
		return row ? new Instead(BlockPos.ZERO, null) : null;
	}
}
