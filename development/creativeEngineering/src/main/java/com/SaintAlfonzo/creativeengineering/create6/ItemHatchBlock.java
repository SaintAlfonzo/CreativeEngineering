// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.block.ProperWaterloggedBlock;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Item hatch (#223): a door on the side of a container. Right-click puts in the held stack, sneak right-click everything
 * but the hotbar; its filter slot limits both. {@code facing} points at the container. From Create 6's ItemHatchBlock
 * and ItemHatchHandler (MIT, NOTICE-thirdparty-create6.txt).
 */
public final class ItemHatchBlock extends HorizontalDirectionalBlock implements IBE<ItemHatchBlockEntity>, IWrenchable, ProperWaterloggedBlock {
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	private static final int OPEN_TICKS = 10;
	private static final TagKey<Item> WRENCHES = ItemTags.create(new ResourceLocation("forge", "tools/wrench"));

	/** Plate and door, from the container outward: start, depth, bottom and top in pixels. */
	private static final double[][] STEPS = {{1, 2, 0, 16}, {2, 3.8, 2, 13}, {2, 5.8, 4, 11}, {2, 7.8, 6, 9}};

	public ItemHatchBlock(Properties properties) {
		super(properties);
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, false).setValue(WATERLOGGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, OPEN, WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		if (context.getClickedFace().getAxis().isVertical()) return null;
		return withWater(defaultBlockState().setValue(FACING, context.getClickedFace().getOpposite()), context);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return fluidState(state);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		updateWater(level, state, pos);
		return state;
	}

	/** Sneaking reaches the block with an item in hand too. */
	static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
		if (event.getUseItem() == Event.Result.DEFAULT && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof ItemHatchBlock) {
			event.setUseBlock(Event.Result.ALLOW);
		}
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean all = player.isShiftKeyDown();
		// the wrench picks the hatch up
		if (all && player.getItemInHand(hand).is(WRENCHES)) return InteractionResult.PASS;
		if (level.isClientSide) return InteractionResult.SUCCESS;
		if (!(player instanceof FakePlayer) && Create6Config.ITEM_HATCH.get()) deposit(state, level, pos, player, all);
		return InteractionResult.CONSUME;
	}

	private void deposit(BlockState state, Level level, BlockPos pos, Player player, boolean all) {
		BlockEntity container = level.getBlockEntity(pos.relative(state.getValue(FACING)));
		FilteringBehaviour filter = BlockEntityBehaviour.get(level, pos, FilteringBehaviour.TYPE);
		if (container == null || filter == null) return;
		IItemHandler target = container.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve()
				.or(() -> container.getCapability(ForgeCapabilities.ITEM_HANDLER, state.getValue(FACING).getOpposite()).resolve()).orElse(null);
		if (target == null) return;

		Inventory inventory = player.getInventory();
		List<ItemStack> returned = new ArrayList<>();
		boolean inserted = false;
		for (int i = 0; i < inventory.items.size(); i++) {
			if (all ? Inventory.isHotbarSlot(i) : i != inventory.selected) continue;
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems() || !filter.getFilter().isEmpty() && !filter.test(stack)) continue;
			int fits = stack.getCount() - ItemHandlerHelper.insertItemStacked(target, stack, true).getCount();
			if (fits <= 0) continue;
			ItemStack rest = ItemHandlerHelper.insertItemStacked(target, inventory.removeItem(i, fits), false);
			inserted = true;
			if (!rest.isEmpty()) returned.add(rest);
		}
		returned.forEach(inventory::placeItemBackInInventory);
		if (!inserted) return;

		level.playSound(null, pos, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, 0.25F, 1.4F);
		level.playSound(null, pos, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 0.75F, 1.15F);
		level.setBlockAndUpdate(pos, state.setValue(OPEN, true));
		level.scheduleTick(pos, this, OPEN_TICKS);
		player.displayClientMessage(Component.translatable("creativeengineering.item_hatch." + (all ? "inventory" : "held")), true);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(OPEN)) level.setBlockAndUpdate(pos, state.setValue(OPEN, false));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(FACING).get2DDataValue()];
	}

	private static final VoxelShape[] SHAPES = new VoxelShape[4];

	static {
		for (Direction facing : Direction.Plane.HORIZONTAL) {
			VoxelShape shape = Shapes.empty();
			for (double[] s : STEPS) {
				double side = s[0];
				double depth = s[1];
				shape = Shapes.or(shape, switch (facing) {
					case SOUTH -> box(side, s[2], 16 - depth, 16 - side, s[3], 16);
					case WEST -> box(0, s[2], side, depth, s[3], 16 - side);
					case EAST -> box(16 - depth, s[2], side, 16, s[3], 16 - side);
					default -> box(side, s[2], 0, 16 - side, s[3], depth);
				});
			}
			SHAPES[facing.get2DDataValue()] = shape;
		}
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
		IBE.onRemove(state, level, pos, newState);
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ItemHatchBlockEntity(pos, state);
	}

	@Override
	public Class<ItemHatchBlockEntity> getBlockEntityClass() {
		return ItemHatchBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends ItemHatchBlockEntity> getBlockEntityType() {
		return Create6Parts.ITEM_HATCH_ENTITY.get();
	}
}
