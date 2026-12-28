// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.IPlantable;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.type.IBlockType;
import xfacthd.framedblocks.api.util.FramedProperties;
import xfacthd.framedblocks.common.block.door.FramedDoorBlock;

/** The same for trapdoors. */
public class MetalTrapdoor extends TrapDoorBlock implements MetalFrame {

	private final Metal metal;

	public MetalTrapdoor(Metal metal) {
		super(IFramedBlock.createProperties(FrameType.TRAPDOOR, FramedDoorBlock.IRON_WOOD));
		this.metal = metal;
		registerDefaultState(defaultBlockState().setValue(FramedProperties.SOLID, false).setValue(FramedProperties.GLOWING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FramedProperties.SOLID, FramedProperties.GLOWING);
	}

	@Override
	public Metal metal() {
		return metal;
	}

	@Override
	public BlockPos lockPos(BlockState state, BlockPos pos) {
		return pos;
	}

	@Override
	public boolean hasSignal(BlockState state, Level level, BlockPos pos) {
		return level.hasNeighborSignal(pos);
	}

	@Override
	public void change(Level level, BlockPos pos, BlockState state) {
		level.setBlock(pos, state, Block.UPDATE_CLIENTS);
		if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
	}

	@Override
	public void playMove(Player player, Level level, BlockPos pos, boolean open) {
		level.levelEvent(player, open ? 1037 : 1036, pos, 0);
	}

	@Override
	public String lockName() {
		return "trapdoor";
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		return click(state, level, pos, player, hand, hit);
	}

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		timer(state, level, pos);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return placed(super.getStateForPlacement(context));
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
		tryApplyCamoImmediately(level, pos, placer, stack);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction side, BlockState next, LevelAccessor level, BlockPos pos, BlockPos nextPos) {
		BlockState result = super.updateShape(state, side, next, level, pos, nextPos);
		if (result == state) updateCulling(level, pos);
		return result;
	}

	@Override
	public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction side, IPlantable plant) {
		return canCamoSustainPlant(state, level, pos, side, plant);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new FrameTile(pos, state);
	}

	@Override
	public IBlockType getBlockType() {
		return FrameType.TRAPDOOR;
	}

	@Override
	public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
		if (!level.isClientSide) signal(state, level, pos);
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
