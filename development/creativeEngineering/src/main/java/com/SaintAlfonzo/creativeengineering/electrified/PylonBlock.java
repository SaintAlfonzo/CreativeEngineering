// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;


/**
 * A pylon block (LV, MV or HV). Up to {@code pylonLength} ({@link ElectrifiedConfig}) stacked blocks of one tier are one pylon; {@link #INDEX} is the place
 * in it, counted from the bottom, and index 0 shows a gap below. Each side face can be covered with rubber.
 */
public final class PylonBlock extends Block {

	private static final int MAX = 16;
	static final IntegerProperty INDEX = IntegerProperty.create("index", 0, MAX - 1);
	static final BooleanProperty NORTH = BooleanProperty.create("insulated_north");
	static final BooleanProperty EAST = BooleanProperty.create("insulated_east");
	static final BooleanProperty SOUTH = BooleanProperty.create("insulated_south");
	static final BooleanProperty WEST = BooleanProperty.create("insulated_west");
	private static final ResourceLocation RUBBER = new ResourceLocation("create_dd", "rubber");

	private final int tier;

	PylonBlock(int tier, Properties properties) {
		super(properties);
		this.tier = tier;
		registerDefaultState(stateDefinition.any().setValue(INDEX, 0)
				.setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
	}

	int tier() {
		return tier;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(INDEX, NORTH, EAST, SOUTH, WEST);
	}

	private static final VoxelShape GAP = box(0, 1, 0, 16, 16, 16);

	/** The gap below index 0 does not hide the faces behind it. */
	@Override
	public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
		return state.getValue(INDEX) == 0 ? GAP : super.getOcclusionShape(state, level, pos);
	}

	private static BooleanProperty face(Direction side) {
		return switch (side) {
			case NORTH -> NORTH;
			case EAST -> EAST;
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			default -> null;
		};
	}

	/** True when the face carries power out to a row: not covered, and a side. */
	static boolean open(BlockState state, Direction side) {
		BooleanProperty face = face(side);
		return face != null && !state.getValue(face);
	}

	/** The pylon {@code pos} belongs to, as a vertical row, or null. */
	static Row find(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof PylonBlock pylon)) return null;
		BlockPos first = pos.below(state.getValue(INDEX));
		int length = 0;
		while (length < MAX) {
			BlockState here = level.getBlockState(first.above(length));
			if (here.getBlock() != pylon || here.getValue(INDEX) != length) break;
			length++;
		}
		return length == 0 ? null : new Row(first, Direction.UP, length, pylon.tier, Row.PYLON);
	}

	private int index(BlockGetter level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		return RowRules.pylonIndex(below.getBlock() == this ? below.getValue(INDEX) : -1, ElectrifiedConfig.PYLON_LENGTH.get());
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(INDEX, index(context.getLevel(), context.getClickedPos()));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return side == Direction.DOWN ? state.setValue(INDEX, index(level, pos)) : state;
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		BooleanProperty face = face(hit.getDirection());
		if (face == null) return InteractionResult.PASS;
		ItemStack held = player.getItemInHand(hand);
		boolean covered = state.getValue(face);
		if (!covered && held.is(rubberItem())) {
			if (!level.isClientSide) {
				level.setBlock(pos, state.setValue(face, true), 3);
				level.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 1, 1);
				if (!player.getAbilities().instabuild) held.shrink(1);
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		if (covered && held.getItem() instanceof AxeItem) {
			if (!level.isClientSide) {
				level.setBlock(pos, state.setValue(face, false), 3);
				level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1, 1);
				popResourceFromFace(level, pos, hit.getDirection(), rubber());
				if (!player.getAbilities().instabuild) held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
			}
			return InteractionResult.sidedSuccess(level.isClientSide);
		}
		return InteractionResult.PASS;
	}

	private static Item rubberItem() {
		return ForgeRegistries.ITEMS.getValue(RUBBER);
	}

	private static ItemStack rubber() {
		return new ItemStack(rubberItem());
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		List<ItemStack> drops = new ArrayList<>(List.of(new ItemStack(this)));
		for (Direction side : Direction.Plane.HORIZONTAL) if (state.getValue(face(side))) drops.add(rubber());
		return drops;
	}
}
