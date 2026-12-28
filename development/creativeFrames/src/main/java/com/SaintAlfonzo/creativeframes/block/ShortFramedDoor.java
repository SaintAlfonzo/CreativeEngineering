// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.type.IBlockType;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.common.block.door.FramedDoorBlock;

/**
 * A framed door one block high (plan CF34, CF50), with the behavior of Dramatic Doors' short doors: needs no floor, opens together
 * with the matching door beside it, lies flat against a wall it is placed on, holds water. Takes over FramedBlocks' gates.
 */
public class ShortFramedDoor extends Block implements IFramedBlock, SimpleWaterloggedBlock {

	public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final EnumProperty<DoorHingeSide> HINGE = BlockStateProperties.DOOR_HINGE;
	private static final VoxelShape SOUTH = box(0, 0, 0, 16, 16, 3), NORTH = box(0, 0, 13, 16, 16, 16), WEST = box(13, 0, 0, 16, 16, 16),
			EAST = box(0, 0, 0, 3, 16, 16);

	private final boolean iron;

	public ShortFramedDoor(boolean iron) {
		super(IFramedBlock.createProperties(FrameType.SHORT_DOOR, iron ? FramedDoorBlock.IRON_WOOD : Material.WOOD));
		this.iron = iron;
		registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HINGE, DoorHingeSide.LEFT).setValue(OPEN, false)
				.setValue(POWERED, false).setValue(WATERLOGGED, false).setValue(FramedProperties.SOLID, false).setValue(FramedProperties.GLOWING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HINGE, OPEN, POWERED, WATERLOGGED, FramedProperties.SOLID, FramedProperties.GLOWING);
	}

	public boolean iron() {
		return iron;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		Direction front = state.getValue(FACING);
		if (state.getValue(OPEN)) front = state.getValue(HINGE) == DoorHingeSide.LEFT ? front.getClockWise() : front.getCounterClockWise();
		return switch (front) {
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			case EAST -> EAST;
			default -> NORTH;
		};
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Direction facing = context.getHorizontalDirection();
		DoorHingeSide hinge = hinge(context, facing);
		if (context.getClickedFace() == facing.getOpposite()) {
			// Flat against the wall that was clicked
			facing = facing.getOpposite();
			hinge = other(hinge);
		}
		boolean powered = level.hasNeighborSignal(pos);
		return defaultBlockState().setValue(FACING, facing).setValue(HINGE, hinge).setValue(POWERED, powered).setValue(OPEN, powered)
				.setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
	}

	private static DoorHingeSide other(DoorHingeSide hinge) {
		return hinge == DoorHingeSide.LEFT ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT;
	}

	/** The hinge goes to the side with a wall, away from a door of the same kind, else to the half that was clicked. */
	private DoorHingeSide hinge(BlockPlaceContext context, Direction facing) {
		BlockPos left = context.getClickedPos().relative(facing.getCounterClockWise()), right = context.getClickedPos().relative(facing.getClockWise());
		BlockState onLeft = context.getLevel().getBlockState(left), onRight = context.getLevel().getBlockState(right);
		boolean doorLeft = onLeft.is(this), doorRight = onRight.is(this);
		if (doorLeft != doorRight) return doorLeft ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT;
		boolean wallLeft = onLeft.isCollisionShapeFullBlock(context.getLevel(), left), wallRight = onRight.isCollisionShapeFullBlock(context.getLevel(), right);
		if (wallLeft != wallRight) return wallRight ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT;
		Vec3 spot = context.getClickLocation().subtract(Vec3.atCenterOf(context.getClickedPos()));
		Direction toRight = facing.getClockWise();
		return spot.x * toRight.getStepX() + spot.z * toRight.getStepZ() > 0 ? DoorHingeSide.RIGHT : DoorHingeSide.LEFT;
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		tryApplyCamoImmediately(level, pos, placer, stack);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		InteractionResult frame = handleUse(state, level, pos, player, hand, hit);
		if (frame.consumesAction()) return frame;
		if (iron) return InteractionResult.PASS;
		setOpen(player, level, pos, state, !state.getValue(OPEN));
		return InteractionResult.sidedSuccess(level.isClientSide);
	}

	/** Moves this door and the one that forms a double door with it. */
	public void setOpen(Entity mover, Level level, BlockPos pos, BlockState state, boolean open) {
		if (state.getValue(OPEN) == open) return;
		movePartner(level, pos, state, open);
		set(level, pos, state.setValue(OPEN, open));
		sound(mover instanceof Player player ? player : null, level, pos, open);
		level.gameEvent(mover, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
	}

	/** A partner with its own signal stays as it is. */
	private void movePartner(Level level, BlockPos pos, BlockState state, boolean open) {
		Direction facing = state.getValue(FACING);
		DoorHingeSide hinge = state.getValue(HINGE);
		BlockPos beside = pos.relative(hinge == DoorHingeSide.RIGHT ? facing.getCounterClockWise() : facing.getClockWise());
		BlockState partner = level.getBlockState(beside);
		if (partner.is(this) && partner.getValue(FACING) == facing && partner.getValue(HINGE) != hinge && !partner.getValue(POWERED)
				&& partner.getValue(OPEN) != open) {
			set(level, beside, partner.setValue(OPEN, open));
		}
	}

	private static void set(Level level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
		if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
	}

	private void sound(Player player, Level level, BlockPos pos, boolean open) {
		level.levelEvent(player, iron ? open ? 1005 : 1011 : open ? 1006 : 1012, pos, 0);
	}

	private void signal(BlockState state, Level level, BlockPos pos) {
		boolean on = level.hasNeighborSignal(pos);
		if (on == state.getValue(POWERED)) return;
		state = state.setValue(POWERED, on);
		if (state.getValue(OPEN) == on) set(level, pos, state);
		else setOpen(null, level, pos, state, on);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState next, LevelAccessor level, BlockPos pos, BlockPos nextPos) {
		if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		updateCulling(level, pos);
		return state;
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return type != PathComputationType.WATER && state.getValue(OPEN);
	}

	@Override
	public BlockPathTypes getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, Mob mob) {
		return state.getValue(OPEN) ? BlockPathTypes.DOOR_OPEN : iron ? BlockPathTypes.DOOR_IRON_CLOSED : BlockPathTypes.DOOR_WOOD_CLOSED;
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return mirror == Mirror.NONE ? state
				: state.setValue(FACING, mirror.mirror(state.getValue(FACING))).setValue(HINGE, other(state.getValue(HINGE)));
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FrameTile(pos, state);
	}

	@Override
	public IBlockType getBlockType() {
		return FrameType.SHORT_DOOR;
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
		if (block != this) signal(state, level, pos);
		updateCulling(level, pos);
	}

	@Override
	public boolean useShapeForLightOcclusion(BlockState state) {
		return useCamoOcclusionShapeForLightOcclusion(state);
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
		return getCamoOcclusionShape(state, level, pos);
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return getCamoVisualShape(state, level, pos, context);
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
		return getCamoDrops(super.getDrops(state, builder), builder);
	}
}
