// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.dust;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * 1 to 8 layers of one metal dust (row {@code misc-gameplay #17}): {@link DustLayers} lays them by right-click with the
 * dust; the ninth makes the dust pile block. Falls like sand, joins the layers it lands on, and drops its dust, one per
 * layer. No item of its own.
 */
public class DustLayerBlock extends FallingBlock {

	public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
	public static final int MAX = 8;
	private static final VoxelShape[] SHAPES = new VoxelShape[MAX + 1];

	static {
		for (int n = 1; n <= MAX; n++) SHAPES[n] = Block.box(0, 0, 0, 16, 2 * n, 16);
	}

	/** {@code copper}, {@code rose_gold}... */
	public final String metal;

	public DustLayerBlock(String metal, Properties properties) {
		super(properties);
		this.metal = metal;
		registerDefaultState(stateDefinition.any().setValue(LAYERS, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LAYERS);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return SHAPES[state.getValue(LAYERS)];
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return type == PathComputationType.LAND && state.getValue(LAYERS) < 5;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos below = pos.below();
		return Block.isFaceFull(level.getBlockState(below).getCollisionShape(level, below), Direction.UP);
	}

	/** Joins the layers it landed on ({@code pos} holds the same dust), else drops the dust. */
	@Override
	public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity falling) {
		int n = falling.getBlockState().getValue(LAYERS);
		BlockState there = level.getBlockState(pos);
		if (there.is(this)) {
			n = DustLayers.add(level, pos, there, n);
		}
		if (n > 0) popResource(level, pos, new ItemStack(DustLayers.dust(metal), n));
	}

	@Override
	@SuppressWarnings("deprecation")
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return List.of(new ItemStack(DustLayers.dust(metal), state.getValue(LAYERS)));
	}

	@Override
	public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
		return new ItemStack(DustLayers.dust(metal));
	}

	@Override
	public int getDustColor(BlockState state, BlockGetter level, BlockPos pos) {
		return state.getMapColor(level, pos).col;
	}
}
