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
 * The 8 invisible structure blocks around a Design n' Decor large boiler each carry their part of the model's hitbox
 * ({@link HullShapes#structure}): they were full blocks, half a block short of the model at the sides. The middle block
 * lies wholly inside the model and keeps its full block. The shape depends on the blocks around (dynamic shape);
 * light and attached blocks see the full block as before.
 */
@Pseudo
@Mixin(targets = {
		"com.mangomilk.design_decor.blocks.large_boiler.aluminum.AluminumBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.andesite.AndesiteBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.brass.BrassBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.capitalism.CapitalismBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.cast_iron.CastIronBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.copper.CopperBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.gold.GoldBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.industrial_iron.IndustrialIronBoilerStructure",
		"com.mangomilk.design_decor.blocks.large_boiler.zinc.ZincBoilerStructure"
}, remap = false)
public abstract class LargeBoilerStructureShapeMixin extends DirectionalBlock {

	protected LargeBoilerStructureShapeMixin(Properties properties) {
		super(properties);
	}

	@Override
	public boolean hasDynamicShape() {
		return true;
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return HullShapes.structure(state, level, pos);
	}

	@Override
	@SuppressWarnings("deprecation")
	public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
		return Shapes.block();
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
