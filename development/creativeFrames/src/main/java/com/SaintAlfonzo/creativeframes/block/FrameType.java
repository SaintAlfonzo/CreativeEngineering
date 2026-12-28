// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.shapes.VoxelShape;
import xfacthd.framedblocks.api.type.IBlockType;
import xfacthd.framedblocks.api.util.CtmPredicate;
import xfacthd.framedblocks.api.util.SideSkipPredicate;
import xfacthd.framedblocks.common.block.door.FramedDoorBlock;
import xfacthd.framedblocks.common.block.door.FramedTrapDoorBlock;
import xfacthd.framedblocks.common.data.BlockType;

/** FramedBlocks' description of this mod's doors: that of the framed iron door and trapdoor, for own classes. */
public enum FrameType implements IBlockType {

	DOOR(BlockType.FRAMED_IRON_DOOR, false),
	TRAPDOOR(BlockType.FRAMED_IRON_TRAPDOOR, true),
	SHORT_DOOR(BlockType.FRAMED_DOOR, true);

	private final BlockType like;
	private final boolean holdsWater;

	FrameType(BlockType like, boolean holdsWater) {
		this.like = like;
		this.holdsWater = holdsWater;
	}

	/** Sides that two thin blocks in one plane hide from each other. */
	private static boolean hidden(BlockGetter level, BlockPos pos, BlockState state, BlockState next, Direction side) {
		Direction front = front(state);
		if (side == front.getOpposite()) return SideSkipPredicate.CTM.test(level, pos, state, next, side);
		return side != front && thin(next.getBlock()) && front(next) == front && SideSkipPredicate.compareState(level, pos, side, state, next);
	}

	private static boolean thin(Block block) {
		return block instanceof MetalFrame || block instanceof ShortFramedDoor || block instanceof FramedDoorBlock || block instanceof FramedTrapDoorBlock;
	}

	/** The side the block stands back from. */
	private static Direction front(BlockState state) {
		Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
		boolean open = state.getValue(BlockStateProperties.OPEN);
		if (state.getBlock() instanceof TrapDoorBlock) {
			return open ? facing : state.getValue(BlockStateProperties.HALF) == Half.BOTTOM ? Direction.UP : Direction.DOWN;
		}
		if (!open) return facing;
		return state.getValue(BlockStateProperties.DOOR_HINGE) == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
	}

	@Override
	public boolean canOccludeWithSolidCamo() {
		return like.canOccludeWithSolidCamo();
	}

	@Override
	public boolean hasSpecialHitbox() {
		return false;
	}

	@Override
	public CtmPredicate getCtmPredicate() {
		return like.getCtmPredicate();
	}

	@Override
	public SideSkipPredicate getSideSkipPredicate() {
		return FrameType::hidden;
	}

	@Override
	public ImmutableMap<BlockState, VoxelShape> generateShapes(ImmutableList<BlockState> states) {
		return like.generateShapes(states);
	}

	@Override
	public boolean hasSpecialTile() {
		return true;
	}

	@Override
	public boolean hasBlockItem() {
		return true;
	}

	@Override
	public boolean supportsWaterLogging() {
		return holdsWater;
	}

	@Override
	public String getName() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}

	@Override
	public int compareTo(IBlockType other) {
		return other instanceof FrameType type ? Integer.compare(ordinal(), type.ordinal()) : 1;
	}
}
