// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import xfacthd.framedblocks.common.block.door.FramedDoorBlock;
import xfacthd.framedblocks.common.block.door.FramedGateBlock;
import xfacthd.framedblocks.common.block.door.FramedTrapDoorBlock;
import xfacthd.framedblocks.common.block.interactive.FramedPressurePlateBlock;
import xfacthd.framedblocks.common.block.interactive.FramedWeightedPressurePlateBlock;

/** These framed blocks need a pickaxe in FramedBlocks: broken by hand, block and inner block were lost. Now they always drop (plan CF55). */
@Mixin(value = {FramedDoorBlock.class, FramedGateBlock.class, FramedTrapDoorBlock.class, FramedPressurePlateBlock.class, FramedWeightedPressurePlateBlock.class}, remap = false)
public abstract class FramedHarvestMixin extends Block {

	private FramedHarvestMixin(Properties properties) {
		super(properties);
	}

	@Override
	public boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
		return true;
	}
}
