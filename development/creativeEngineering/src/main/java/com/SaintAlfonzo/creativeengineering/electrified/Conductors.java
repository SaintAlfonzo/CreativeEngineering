// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.HashMap;
import java.util.Map;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Which blocks conduct, by the tags {@code creativeengineering:conductive/<metal>} (kubejs tags/conductive_tags.js). */
final class Conductors {

	private static final Map<String, TagKey<Block>> TAGS = new HashMap<>();
	/** Fence gates and center-folding doors: when open, live only when both sides are (R102). */
	private static final TagKey<Block> DOUBLE_HINGED =
			TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation(CreativeEngineering.MODID, "double_hinged"));

	private Conductors() {}

	/** The metal of a conducting block, or null. */
	static String metal(BlockState state) {
		if (state.isAir()) return null;
		for (String entry : ElectrifiedConfig.CONDUCTIVITY.get()) {
			String metal = entry.substring(0, entry.indexOf('='));
			if (state.is(TAGS.computeIfAbsent(metal, m -> TagKey.create(Registry.BLOCK_REGISTRY,
					new ResourceLocation(CreativeEngineering.MODID, "conductive/" + m))))) return metal;
		}
		return null;
	}

	/**
	 * The metal of a block as part of a row on {@code axis}, or null: a fence gate across the row stops it, a parallel one
	 * is part of it (R104).
	 */
	static String metal(BlockState state, Direction.Axis axis) {
		if (state.getBlock() instanceof FenceGateBlock
				&& RowRules.gateAcross(axis(state.getValue(FenceGateBlock.FACING).getAxis()), axis(axis))) return null;
		return metal(state);
	}

	private static int axis(Direction.Axis axis) {
		return axis == Direction.Axis.X ? 0 : axis == Direction.Axis.Y ? 1 : 2;
	}

	/**
	 * Makeup of a row block on {@code axis} (R102, {@link RowRules#CONDUCT} and so on): a closed block conducts; an open
	 * double-hinged one (tag {@code creativeengineering:double_hinged}) joins neither side; an open door or trapdoor keeps
	 * the side its hinge is on, found where its closed and open outlines overlap.
	 */
	static byte makeup(BlockGetter level, BlockPos pos, BlockState state, Direction.Axis axis) {
		if (!state.hasProperty(BlockStateProperties.OPEN) || !state.getValue(BlockStateProperties.OPEN)) return RowRules.CONDUCT;
		if (state.is(DOUBLE_HINGED)) return RowRules.DOUBLE;
		VoxelShape closed = state.setValue(BlockStateProperties.OPEN, false).getShape(level, pos);
		VoxelShape open = state.getShape(level, pos);
		if (closed.isEmpty() || open.isEmpty()) return RowRules.DOUBLE;
		return RowRules.hinge(closed.min(axis), closed.max(axis), open.min(axis), open.max(axis));
	}
}
