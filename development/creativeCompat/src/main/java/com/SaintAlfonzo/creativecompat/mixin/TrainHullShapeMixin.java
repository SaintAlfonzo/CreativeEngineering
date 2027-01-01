// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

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
 * Create Deco's train hulls (and the pack's rose gold hull, the same class) are as wide as their model ({@link HullShapes});
 * they were one block. Torches, ladders and the like still attach to the block's faces, and mobs walk around it.
 */
@Pseudo
@Mixin(targets = "com.github.talrey.createdeco.blocks.HullBlock", remap = false)
public abstract class TrainHullShapeMixin extends DirectionalBlock implements HullShapes.ReachesDiagonally {

	protected TrainHullShapeMixin(Properties properties) {
		super(properties);
	}

	@Inject(method = "m_5940_", at = @At("HEAD"), cancellable = true, remap = false) // getShape
	private void creativecompat$modelShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context,
			CallbackInfoReturnable<VoxelShape> cir) {
		cir.setReturnValue(HullShapes.hull(state.getValue(DirectionalBlock.FACING).getAxis()));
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
