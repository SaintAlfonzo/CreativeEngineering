// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import com.SaintAlfonzo.creativecompat.compat.HullShapes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Design n' Decor's normal boilers are as wide as their model ({@link HullShapes}); they were a full block.
 * {@code BoilerBlock} declares none of these methods, so they are added. See {@link TrainHullShapeMixin}.
 */
@Pseudo
@Mixin(targets = "com.mangomilk.design_decor.blocks.BoilerBlock", remap = false)
public abstract class DecorBoilerShapeMixin extends DirectionalBlock implements HullShapes.ReachesDiagonally {

	protected DecorBoilerShapeMixin(Properties properties) {
		super(properties);
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return HullShapes.hull(state.getValue(DirectionalBlock.FACING).getAxis());
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
		return Shapes.block();
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}
}
