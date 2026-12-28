// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.dyeing;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** The positions one block of more than one part takes up; they change color together ({@link BlockSwap}). */
public final class BlockParts {

	private BlockParts() {}

	/**
	 * Every part of the block at {@code pos}, {@code pos} first. A part whose place holds another block (half a door left
	 * by a command) is left out.
	 */
	public static List<BlockPos> of(BlockGetter level, BlockPos pos, BlockState state) {
		List<BlockPos> out = new ArrayList<>(4);
		out.add(pos.immutable());
		for (BlockPos other : others(pos, state)) {
			if (level.getBlockState(other).is(state.getBlock())) out.add(other.immutable());
		}
		return out;
	}

	private static List<BlockPos> others(BlockPos pos, BlockState state) {
		Block block = state.getBlock();
		String ns = ForgeRegistries.BLOCKS.getKey(block).getNamespace();
		List<BlockPos> out = new ArrayList<>(3);
		if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
			boolean up = state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER;
			// a hanging well has its tank half on top
			if (flag(state, "upside_down")) up = !up;
			out.add(up ? pos.above() : pos.below());
		} else if (value(state, "third") instanceof Enum<?> third) {
			// Dramatic Doors' tall doors
			int at = switch (third.name()) {
				case "LOWER" -> 0;
				case "MIDDLE" -> 1;
				default -> 2;
			};
			for (int i = 0; i < 3; i++) {
				if (i != at) out.add(pos.above(i - at));
			}
		} else if (ns.equals("lightmanscurrency") && state.hasProperty(BlockStateProperties.BOTTOM)) {
			BlockPos height = state.getValue(BlockStateProperties.BOTTOM) ? pos.above() : pos.below();
			out.add(height);
			if (state.hasProperty(BlockStateProperties.ATTACHED)) {
				// attached = the left half; right is clockwise of the way it faces
				Direction right = state.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise();
				Direction side = state.getValue(BlockStateProperties.ATTACHED) ? right : right.getOpposite();
				out.add(pos.relative(side));
				out.add(height.relative(side));
			}
		} else if (ns.equals("creativecompat") && property(state, "part") instanceof IntegerProperty part) {
			// the 2x2 pet bed (pets.MountBedBlock): part 1 is +x, part 2 is +z of the first
			int at = state.getValue(part);
			BlockPos main = pos.offset(-(at & 1), 0, -(at >> 1));
			for (int i = 0; i < 4; i++) {
				if (i != at) out.add(main.offset(i & 1, 0, i >> 1));
			}
		}
		return out;
	}

	private static Property<?> property(BlockState state, String name) {
		return state.getBlock().getStateDefinition().getProperty(name);
	}

	private static Object value(BlockState state, String name) {
		Property<?> p = property(state, name);
		return p == null ? null : state.getValue(p);
	}

	private static boolean flag(BlockState state, String name) {
		return Boolean.TRUE.equals(value(state, name));
	}
}
