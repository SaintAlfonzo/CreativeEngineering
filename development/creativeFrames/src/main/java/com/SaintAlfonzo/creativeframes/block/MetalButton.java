// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.common.block.interactive.FramedStoneButtonBlock;

/** A framed button that stays pressed as long as the metal button it is made with (plan CF28, CF33, CF41). */
public class MetalButton extends FramedStoneButtonBlock {

	private final int ticks;

	public MetalButton(int ticks) {
		this.ticks = ticks;
	}

	/** The first scheduled tick of a position counts, so this one goes before the stone button's. */
	@Override
	public void press(BlockState state, Level level, BlockPos pos) {
		level.scheduleTick(pos, this, ticks);
		super.press(state, level, pos);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FrameTile(pos, state);
	}
}
