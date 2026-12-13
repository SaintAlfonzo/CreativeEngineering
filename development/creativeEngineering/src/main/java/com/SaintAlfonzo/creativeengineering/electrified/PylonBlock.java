// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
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
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;


/**
 * A pylon block (LV, MV or HV), placed upward or sideways ({@link #AXIS}). Up to {@code pylonLength} ({@link ElectrifiedConfig})
 * blocks of one tier in a line on one axis are one pylon; {@link #INDEX} is the place in it, counted from the negative end,
 * and index 0 shows a gap there. The four faces around the axis of an LV or MV pylon can each be covered with rubber (an
 * HV pylon cannot, R120); the connectors on the
 * two axis ends power it.
 *
 * <p>The four rubber properties keep their names from the upright pylon; on a sideways one they stand for the faces the
 * upright pylon's faces turn to ({@link #face(Direction.Axis, Direction)}).
 */
public final class PylonBlock extends Block {

	/** Longest pylon the config allows. */
	static final int MAX = 64;
	static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
	static final IntegerProperty INDEX = IntegerProperty.create("index", 0, MAX - 1);
	static final BooleanProperty NORTH = BooleanProperty.create("insulated_north");
	static final BooleanProperty EAST = BooleanProperty.create("insulated_east");
	static final BooleanProperty SOUTH = BooleanProperty.create("insulated_south");
	static final BooleanProperty WEST = BooleanProperty.create("insulated_west");
	private static final BooleanProperty[] FACES = {NORTH, EAST, SOUTH, WEST};
	private static final ResourceLocation RUBBER = new ResourceLocation("create_dd", "rubber");

	private final int tier;

	PylonBlock(int tier, Properties properties) {
		super(properties);
		this.tier = tier;
		registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Y).setValue(INDEX, 0)
				.setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false));
	}

	int tier() {
		return tier;
	}

	/** True when rubber can cover this pylon's faces: LV and MV, not HV (R120 amends R23, R68). */
	boolean insulatable() {
		return tier < 3;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
		if (!insulatable()) tooltip.add(Component.translatable("tooltip.creativeengineering.pylon.no_rubber").withStyle(ChatFormatting.GRAY));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS, INDEX, NORTH, EAST, SOUTH, WEST);
	}

	/** The gap at index 0, per axis: it does not hide the faces behind it. */
	private static final VoxelShape GAP_Y = box(0, 1, 0, 16, 16, 16);
	private static final VoxelShape GAP_X = box(1, 0, 0, 16, 16, 16);
	private static final VoxelShape GAP_Z = box(0, 0, 1, 16, 16, 16);

	@Override
	public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
		if (state.getValue(INDEX) != 0) return super.getOcclusionShape(state, level, pos);
		return switch (state.getValue(AXIS)) {
			case X -> GAP_X;
			case Y -> GAP_Y;
			case Z -> GAP_Z;
		};
	}

	/** First block of the pylon on its axis: the negative end. */
	static Direction negative(BlockState state) {
		return Direction.get(Direction.AxisDirection.NEGATIVE, state.getValue(AXIS));
	}

	/**
	 * The face a rubber property stands for on a pylon along {@code axis}: the upright pylon's faces as they turn with it.
	 * Along X: north and south stay, east is up, west is down. Along Z: east and west stay, north is up, south is down.
	 */
	static Direction face(Direction.Axis axis, Direction upright) {
		return switch (axis) {
			case Y -> upright;
			case X -> upright == Direction.EAST ? Direction.UP : upright == Direction.WEST ? Direction.DOWN : upright;
			case Z -> upright == Direction.NORTH ? Direction.UP : upright == Direction.SOUTH ? Direction.DOWN : upright;
		};
	}

	/** The rubber property of {@code side}, or null when {@code side} is an axis end. */
	private static BooleanProperty property(BlockState state, Direction side) {
		Direction.Axis axis = state.getValue(AXIS);
		if (side.getAxis() == axis) return null;
		for (int i = 0; i < FACES.length; i++) {
			if (face(axis, Direction.from2DDataValue((i + 2) % 4)) == side) return FACES[i];
		}
		return null;
	}

	/** The four faces around the pylon's axis. */
	static List<Direction> sides(BlockState state) {
		Direction.Axis axis = state.getValue(AXIS);
		List<Direction> sides = new ArrayList<>(4);
		for (Direction side : Direction.values()) if (side.getAxis() != axis) sides.add(side);
		return sides;
	}

	/** True when the face carries power out to a row: around the axis and not covered. */
	static boolean open(BlockState state, Direction side) {
		BooleanProperty face = property(state, side);
		return face != null && !state.getValue(face);
	}

	/** True when {@code side} is a face around the axis covered with rubber. */
	static boolean covered(BlockState state, Direction side) {
		BooleanProperty face = property(state, side);
		return face != null && state.getValue(face);
	}

	/** The pylon {@code pos} belongs to, as a row along its axis, or null. */
	static Row find(Level level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof PylonBlock pylon)) return null;
		Direction.Axis axis = state.getValue(AXIS);
		Direction up = Direction.get(Direction.AxisDirection.POSITIVE, axis);
		BlockPos first = pos.relative(up, -state.getValue(INDEX));
		int length = 0;
		while (length < MAX) {
			BlockState here = level.getBlockState(first.relative(up, length));
			if (here.getBlock() != pylon || here.getValue(AXIS) != axis || here.getValue(INDEX) != length) break;
			length++;
		}
		return length == 0 ? null : new Row(first, up, length, pylon.tier, Row.PYLON);
	}

	private int index(BlockGetter level, BlockPos pos, Direction.Axis axis) {
		BlockState before = level.getBlockState(pos.relative(Direction.get(Direction.AxisDirection.NEGATIVE, axis)));
		boolean same = before.getBlock() == this && before.getValue(AXIS) == axis;
		return RowRules.pylonIndex(same ? before.getValue(INDEX) : -1, ElectrifiedConfig.PYLON_LENGTH.get());
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction.Axis axis = context.getClickedFace().getAxis();
		return defaultBlockState().setValue(AXIS, axis).setValue(INDEX, index(context.getLevel(), context.getClickedPos(), axis));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		return side == negative(state) ? state.setValue(INDEX, index(level, pos, state.getValue(AXIS))) : state;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		if (rotation == Rotation.NONE || rotation == Rotation.CLOCKWISE_180 || state.getValue(AXIS) == Direction.Axis.Y) return state;
		return state.setValue(AXIS, state.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		ItemStack held = player.getItemInHand(hand);
		// rubber on an HV pylon: only an action-bar line, the rubber stays in hand (R124)
		if (!insulatable() && !held.isEmpty() && held.is(rubberItem())) {
			if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.creativeengineering.pylon.hv_no_rubber"), true);
			return InteractionResult.CONSUME;
		}
		BooleanProperty face = property(state, hit.getDirection());
		if (face == null) return InteractionResult.PASS;
		boolean covered = state.getValue(face);
		// HV pylons cannot be insulated (R120); an axe still scrapes rubber off any face that has it
		if (!covered && insulatable() && held.is(rubberItem())) {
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
		for (BooleanProperty face : FACES) if (state.getValue(face)) drops.add(rubber());
		return drops;
	}
}
