// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.saw;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import xfacthd.framedblocks.api.type.IBlockType;
import xfacthd.framedblocks.api.util.CtmPredicate;
import xfacthd.framedblocks.api.util.SideSkipPredicate;
import xfacthd.framedblocks.common.data.BlockType;

/**
 * The block type a saw recipe holds for a result that has none. FramedBlocks only sorts recipes of one namespace with it; by
 * item id here, so that the list stays the same on both sides even without {@code SawOrderMixin}.
 */
public record SawType(String item) implements IBlockType {

	private static final BlockType LIKE = BlockType.FRAMED_CUBE;

	@Override
	public int compareTo(IBlockType other) {
		return item.compareTo(other instanceof SawType type ? type.item : other.getName());
	}

	@Override
	public String getName() {
		return item;
	}

	@Override
	public boolean hasSpecialHitbox() {
		return LIKE.hasSpecialHitbox();
	}

	@Override
	public CtmPredicate getCtmPredicate() {
		return LIKE.getCtmPredicate();
	}

	@Override
	public SideSkipPredicate getSideSkipPredicate() {
		return LIKE.getSideSkipPredicate();
	}

	@Override
	public ImmutableMap<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
		return LIKE.generateShapes(states);
	}

	@Override
	public boolean hasSpecialTile() {
		return LIKE.hasSpecialTile();
	}

	@Override
	public boolean hasBlockItem() {
		return true;
	}

	@Override
	public boolean supportsWaterLogging() {
		return LIKE.supportsWaterLogging();
	}
}
