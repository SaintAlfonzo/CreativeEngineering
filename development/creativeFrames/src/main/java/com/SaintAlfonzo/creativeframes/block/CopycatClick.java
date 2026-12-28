// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Reaches the copycat part of a click without what the shape itself does with it. m_6227_ = use. */
interface CopycatClick extends ICopycatBlock {

	default InteractionResult copycatClick(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return ICopycatBlock.super.m_6227_(state, level, pos, player, hand, hit);
	}
}
