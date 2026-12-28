// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food.cheese;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import vectorwing.farmersdelight.common.tag.ForgeTags;

/** A ripe cheese wheel of four wedges, cut one at a time with a knife; same states as Brewin' and Chewin's wheels. */
public class CheeseWheelBlock extends Block {

	/** Wedges left, less one. */
	public static final IntegerProperty SERVINGS = IntegerProperty.create("servings", 0, 3);

	static final VoxelShape WHOLE = box(2, 0, 2, 14, 6, 14);
	private static final VoxelShape[] SHAPES = {
			box(2, 0, 2, 8, 6, 8),
			box(2, 0, 2, 14, 6, 8),
			Shapes.or(box(2, 0, 2, 14, 6, 8), box(2, 0, 8, 8, 6, 14)),
			WHOLE,
	};

	private final Supplier<? extends Item> wedge;

	public CheeseWheelBlock(Supplier<? extends Item> wedge, Properties properties) {
		super(properties);
		this.wedge = wedge;
		registerDefaultState(stateDefinition.any().setValue(SERVINGS, 3));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(SERVINGS);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(SERVINGS)];
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!player.getItemInHand(hand).is(ForgeTags.TOOLS_KNIVES)) {
			player.displayClientMessage(Component.translatable("brewinandchewin.block.feast.use_knife"), true);
			return InteractionResult.PASS;
		}
		if (!level.isClientSide) {
			level.playSound(null, pos, SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1, 1);
			popResource(level, pos, new ItemStack(wedge.get()));
			int servings = state.getValue(SERVINGS);
			if (servings > 0) level.setBlockAndUpdate(pos, state.setValue(SERVINGS, servings - 1));
			else level.destroyBlock(pos, false);
		}
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState()
				: super.updateShape(state, side, neighbor, level, pos, neighborPos);
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
		return state.getValue(SERVINGS);
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}
}
