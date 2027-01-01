// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.EnumMap;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Hitboxes of the train hull family (row decor-and-framed-blocks #8): Create Deco's train hulls and Design n' Decor's
 * boilers, normal and large. Their models are prisms along the facing axis, wider than the block: an octagon 2 blocks
 * wide (hulls, normal boilers) and a 16-sided one 4 blocks wide (large boilers, whose 8 structure blocks around the
 * middle each carry their part). The sloped sides are steps of 1 to 5 px, never more than 1 px off the model
 * (tools/hull_shape_test).
 */
public final class HullShapes {

	/**
	 * A block whose shape reaches into the block diagonally next to it. Vanilla asks only blocks that share a face for
	 * their collision (BlockCollisions); {@code mixin/WideBlockEdgeCollisionMixin} asks these as well.
	 */
	public interface ReachesDiagonally {}

	/** Half extents in px along the two axes across the prism; the union of these boxes is the cross section. */
	static final int[][] OCTAGON = {{16, 8}, {14, 10}, {12, 12}, {10, 14}, {8, 16}};
	static final int[][] SIXTEEN = {{32, 8}, {31, 10}, {30, 13}, {28, 18}, {26, 20}, {24, 22},
			{22, 24}, {20, 26}, {18, 28}, {13, 30}, {10, 31}, {8, 32}};

	private static final Map<Axis, VoxelShape> HULL = new EnumMap<>(Axis.class);
	/** By axis, then {@code (a + 1) * 3 + (b + 1)} for the structure block's place across the axis. */
	private static final Map<Axis, VoxelShape[]> LARGE = new EnumMap<>(Axis.class);

	static {
		for (Axis axis : Axis.values()) {
			HULL.put(axis, prism(OCTAGON, axis, null));
			VoxelShape[] parts = new VoxelShape[9];
			for (int a = -1; a <= 1; a++) {
				for (int b = -1; b <= 1; b++) parts[(a + 1) * 3 + b + 1] = prism(SIXTEEN, axis, new int[]{a, b});
			}
			LARGE.put(axis, parts);
		}
	}

	private HullShapes() {}

	/** A hull or normal boiler along {@code axis}. */
	public static VoxelShape hull(Axis axis) {
		return HULL.get(axis);
	}

	/** The part of a large boiler along {@code axis} that the structure block {@code (x, y, z)} from its middle carries. */
	public static VoxelShape largePart(Axis axis, int x, int y, int z) {
		int a = axis == Axis.X ? y : x;
		int b = axis == Axis.Z ? y : z;
		return LARGE.get(axis)[(a + 1) * 3 + b + 1];
	}

	/**
	 * The shape of a large boiler's structure block: it faces the middle block, or (at a corner) another structure block
	 * that does. A full block when the middle cannot be read (not loaded, or being built or broken).
	 */
	public static VoxelShape structure(BlockState state, BlockGetter level, BlockPos pos) {
		Direction toward = state.getValue(DirectionalBlock.FACING);
		BlockPos master = pos.relative(toward);
		BlockState at = read(level, master);
		if (at != null && at.is(state.getBlock())) {
			master = master.relative(at.getValue(DirectionalBlock.FACING));
			at = read(level, master);
		}
		if (at == null || at.is(state.getBlock()) || !at.hasProperty(DirectionalBlock.FACING)) return Shapes.block();
		Axis axis = at.getValue(DirectionalBlock.FACING).getAxis();
		int x = pos.getX() - master.getX();
		int y = pos.getY() - master.getY();
		int z = pos.getZ() - master.getZ();
		if (axis.choose(x, y, z) != 0) return Shapes.block();
		return largePart(axis, x, y, z);
	}

	private static BlockState read(BlockGetter level, BlockPos pos) {
		return level instanceof Level world && !world.isLoaded(pos) ? null : level.getBlockState(pos);
	}

	/**
	 * The cross section along {@code axis}, one block long. With {@code part}, only what the block that many places away
	 * from the middle carries: its own space plus everything beyond it on the outer side.
	 */
	private static VoxelShape prism(int[][] boxes, Axis axis, int[] part) {
		VoxelShape shape = Shapes.empty();
		for (int[] half : boxes) {
			double[] a = span(half[0], part == null ? null : part[0]);
			double[] b = span(half[1], part == null ? null : part[1]);
			if (a == null || b == null) continue;
			shape = Shapes.or(shape, switch (axis) {
				case X -> Shapes.box(0, a[0], b[0], 1, a[1], b[1]);
				case Y -> Shapes.box(a[0], 0, b[0], a[1], 1, b[1]);
				case Z -> Shapes.box(a[0], b[0], 0, a[1], b[1], 1);
			});
		}
		VoxelShape block = Shapes.block();
		return shape.bounds().equals(block.bounds()) && shape.toAabbs().size() == 1 ? block : shape.optimize();
	}

	private static double[] span(int half, Integer part) {
		double min = (8 - half) / 16.0;
		double max = (8 + half) / 16.0;
		if (part != null) {
			min -= part;
			max -= part;
			if (part >= 0) min = Math.max(min, 0);
			if (part <= 0) max = Math.min(max, 1);
		}
		return max - min > 1e-6 ? new double[]{min, max} : null;
	}
}
