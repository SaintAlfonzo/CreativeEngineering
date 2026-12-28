// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.client;

import com.copycatsplus.copycats.CCBlockStateProperties;
import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.content.copycat.board.CopycatBoardBlock;
import com.copycatsplus.copycats.content.copycat.flat_pane.CopycatFlatPaneBlock;
import com.copycatsplus.copycats.content.copycat.slab.CopycatSlabBlock;
import com.copycatsplus.copycats.content.copycat.vertical_stairs.CopycatVerticalStairBlock;
import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraftforge.registries.RegistryObject;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.data.PropertyHolder;
import xfacthd.framedblocks.common.data.property.SlopeType;

/** The copycat blocks that look like the framed block of the same shape while they are empty (plan CF26). */
public final class FramedLook {

	private FramedLook() {}

	public static List<Block> blocks() {
		return List.of(CCBlocks.COPYCAT_SLAB.get(), CCBlocks.COPYCAT_FLAT_PANE.get(), CCBlocks.COPYCAT_PANE.get(), CCBlocks.COPYCAT_BOARD.get(),
				CCBlocks.COPYCAT_STAIRS.get(), CCBlocks.COPYCAT_VERTICAL_STAIRS.get(), CCBlocks.COPYCAT_SLOPE.get(), CCBlocks.COPYCAT_VERTICAL_SLOPE.get(),
				CCBlocks.COPYCAT_WOODEN_BUTTON.get(), CCBlocks.COPYCAT_TRAPDOOR.get(), CCBlocks.COPYCAT_DOOR.get());
	}

	/**
	 * Each part of the state (the name its inner block is stored under) with the framed block of its shape. Empty for the corner
	 * shapes of vertical stairs: FramedBlocks has other corners, so those stay in the copycat shape.
	 */
	public static Map<String, BlockState> parts(BlockState state) {
		Map<String, BlockState> parts = new LinkedHashMap<>();
		Block block = state.getBlock();
		if (block == CCBlocks.COPYCAT_SLAB.get()) {
			Direction.Axis axis = state.getValue(CopycatSlabBlock.AXIS);
			SlabType type = state.getValue(CopycatSlabBlock.SLAB_TYPE);
			for (SlabType half : List.of(SlabType.BOTTOM, SlabType.TOP)) {
				if (type != half && type != SlabType.DOUBLE) continue;
				boolean top = half == SlabType.TOP;
				parts.put(half.getSerializedName(), axis == Direction.Axis.Y ? of(FBContent.blockFramedSlab).setValue(FramedProperties.TOP, top)
						: facing(FBContent.blockFramedPanel, Direction.fromAxisAndDirection(axis, top ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE)));
			}
			return parts;
		}
		if (block == CCBlocks.COPYCAT_BOARD.get()) {
			for (Direction side : Direction.values()) {
				if (!state.getValue(CopycatBoardBlock.byDirection(side))) continue;
				parts.put(side.getSerializedName(), side.getAxis().isHorizontal() ? facing(FBContent.blockFramedWallBoard, side)
						: of(FBContent.blockFramedFloor).setValue(FramedProperties.TOP, side == Direction.UP));
			}
			return parts;
		}
		BlockState one = one(state, block);
		return one == null ? parts : Map.of(CopycatModelCore.MATERIAL_KEY, one);
	}

	private static BlockState one(BlockState state, Block block) {
		if (block == CCBlocks.COPYCAT_FLAT_PANE.get()) {
			Direction.Axis axis = state.getValue(CopycatFlatPaneBlock.AXIS);
			if (axis == Direction.Axis.Y) return of(FBContent.blockFramedHorizontalPane);
			boolean x = axis == Direction.Axis.X;
			return of(FBContent.blockFramedPane).setValue(BlockStateProperties.NORTH, x).setValue(BlockStateProperties.SOUTH, x)
					.setValue(BlockStateProperties.EAST, !x).setValue(BlockStateProperties.WEST, !x);
		}
		if (block == CCBlocks.COPYCAT_VERTICAL_STAIRS.get()) {
			if (state.getValue(CopycatVerticalStairBlock.SHAPE) != CCBlockStateProperties.VerticalStairShape.STRAIGHT) return null;
			Direction facing = state.getValue(CopycatVerticalStairBlock.FACING);
			return facing(FBContent.blockFramedVerticalStairs, state.getValue(CopycatVerticalStairBlock.SIDE).isRight() ? facing.getClockWise() : facing);
		}
		if (block == CCBlocks.COPYCAT_SLOPE.get()) {
			return facing(FBContent.blockFramedSlope, state.getValue(BlockStateProperties.HORIZONTAL_FACING))
					.setValue(PropertyHolder.SLOPE_TYPE, state.getValue(BlockStateProperties.HALF) == Half.TOP ? SlopeType.TOP : SlopeType.BOTTOM);
		}
		if (block == CCBlocks.COPYCAT_VERTICAL_SLOPE.get()) return upright(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
		if (block == CCBlocks.COPYCAT_PANE.get()) return same(state, FBContent.blockFramedPane);
		if (block == CCBlocks.COPYCAT_STAIRS.get()) return same(state, FBContent.blockFramedStairs);
		if (block == CCBlocks.COPYCAT_WOODEN_BUTTON.get()) return same(state, FBContent.blockFramedButton);
		if (block == CCBlocks.COPYCAT_TRAPDOOR.get()) return same(state, FBContent.blockFramedTrapDoor);
		return block == CCBlocks.COPYCAT_DOOR.get() ? same(state, FBContent.blockFramedDoor) : null;
	}

	/** The upright framed slope. */
	static BlockState upright(Direction facing) {
		return facing(FBContent.blockFramedSlope, facing).setValue(PropertyHolder.SLOPE_TYPE, SlopeType.HORIZONTAL);
	}

	private static BlockState of(RegistryObject<Block> block) {
		return block.get().defaultBlockState();
	}

	private static BlockState facing(RegistryObject<Block> block, Direction facing) {
		return of(block).setValue(FramedProperties.FACING_HOR, facing);
	}

	/** The other block with every value both have. */
	private static BlockState same(BlockState state, RegistryObject<Block> block) {
		BlockState out = of(block);
		for (Property<?> property : state.getProperties()) out = copy(state, out, property);
		return out;
	}

	private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
		return to.hasProperty(property) ? to.setValue(property, from.getValue(property)) : to;
	}
}
