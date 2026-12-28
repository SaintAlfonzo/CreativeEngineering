// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import com.copycatsplus.copycats.content.copycat.fence_gate.CopycatFenceGateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** The copycat fence gate that only redstone opens (plan CF49). */
public class IronFenceGate extends CopycatFenceGateBlock implements CopycatClick {

	public IronFenceGate(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return copycatClick(state, level, pos, player, hand, hit);
	}
}
