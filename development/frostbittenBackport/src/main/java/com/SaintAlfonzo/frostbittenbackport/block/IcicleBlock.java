// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.block;

import com.SaintAlfonzo.frostbittenbackport.FBConfig;
import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Minecraft 26.4's icicle: a speleothem like pointed dripstone
 * that hangs from (or stands on) a sturdy face or another icicle. Written for 1.19.2 from what 26.4 does:
 * <ul>
 *   <li>Columns of segments (tip, frustum, middle, base); opposing tips merge only when placed so, never by growth.</li>
 *   <li>Under packed ice, a hanging column grows down (random ticks, about 5 days a segment) until 4 long.</li>
 *   <li>It melts above block light 4, in an ultrawarm dimension, or 1 to 2 blocks above a magma block
 *       ({@code #frostbittenbackport:melts_icicle_above}): a hanging column falls, a standing one breaks.</li>
 *   <li>A hanging column falls when its support goes and hurts what it lands on (1 per block fallen and size, up to
 *       40), a trident breaks one, landing on a standing tip hurts like a stalagmite. Snow dust drips from free tips.</li>
 *   <li>The attached base (a frosty collar at the support): 26.4 shows it on every column; here only on columns of
 *       {@code [icicles] baseMinLength} and longer, on {@code baseShare} of them, picked by the seed of
 *       the first segment ({@link FrostbittenRules#baseShown}).</li>
 * </ul>
 */
public class IcicleBlock extends Block implements SimpleWaterloggedBlock, Fallable {
	public static final DirectionProperty TIP_DIRECTION = BlockStateProperties.VERTICAL_DIRECTION;
	public static final EnumProperty<DripstoneThickness> THICKNESS = BlockStateProperties.DRIPSTONE_THICKNESS;
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final BooleanProperty ATTACHED = BlockStateProperties.ATTACHED;

	private static final VoxelShape SHAPE_TIP_MERGE = Block.box(5, 0, 5, 11, 16, 11);
	private static final VoxelShape SHAPE_TIP_UP = Block.box(5, 0, 5, 11, 11, 11);
	private static final VoxelShape SHAPE_TIP_DOWN = Block.box(5, 5, 5, 11, 16, 11);
	private static final VoxelShape SHAPE_FRUSTUM = Block.box(4, 0, 4, 12, 16, 12);
	private static final VoxelShape SHAPE_MIDDLE = Block.box(3, 0, 3, 13, 16, 13);
	private static final VoxelShape SHAPE_BASE = Block.box(2, 0, 2, 14, 16, 14);
	/** How a column reads its neighbors; a mod that can put snow around a segment may replace it. */
	public static volatile java.util.function.BiFunction<BlockGetter, BlockPos, BlockState> reader = BlockGetter::getBlockState;

	/** Longest column the base rule and the column walks look at. */
	private static final int MAX_SCAN = 16;

	public IcicleBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(TIP_DIRECTION, Direction.UP).setValue(THICKNESS, DripstoneThickness.TIP)
				.setValue(WATERLOGGED, false).setValue(ATTACHED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(TIP_DIRECTION, THICKNESS, WATERLOGGED, ATTACHED);
	}

	// ---------------------------------------------------------------------------------------------------- shape, placement

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
		return switch (state.getValue(THICKNESS)) {
			case TIP_MERGE -> SHAPE_TIP_MERGE;
			case TIP -> state.getValue(TIP_DIRECTION) == Direction.DOWN ? SHAPE_TIP_DOWN : SHAPE_TIP_UP;
			case FRUSTUM -> SHAPE_FRUSTUM;
			case MIDDLE -> SHAPE_MIDDLE;
			case BASE -> SHAPE_BASE;
		};
	}

	@Override
	public boolean isCollisionShapeFullBlock(BlockState state, BlockGetter level, BlockPos pos) {
		return false;
	}

	@Override
	public boolean isPathfindable(BlockState state, BlockGetter level, BlockPos pos, PathComputationType type) {
		return false;
	}

	@Override
	public PushReaction getPistonPushReaction(BlockState state) {
		return PushReaction.DESTROY;
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return isValidPlacement(level, pos, state.getValue(TIP_DIRECTION));
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		LevelAccessor level = ctx.getLevel();
		BlockPos pos = ctx.getClickedPos();
		Direction wanted = ctx.getNearestLookingVerticalDirection().getOpposite();
		Direction tip = isValidPlacement(level, pos, wanted) ? wanted
				: isValidPlacement(level, pos, wanted.getOpposite()) ? wanted.getOpposite() : null;
		if (tip == null) return null;
		return defaultBlockState().setValue(TIP_DIRECTION, tip)
				.setValue(THICKNESS, thickness(level, pos, tip, !ctx.isSecondaryUseActive()))
				.setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
	}

	/** Behind the new segment: a sturdy face toward it, or another segment of this block pointing the same way. */
	private boolean isValidPlacement(LevelReader level, BlockPos pos, Direction tip) {
		BlockPos behind = pos.relative(tip.getOpposite());
		BlockState b = reader.apply(level, behind);
		return b.isFaceSturdy(level, behind, tip) || isThisWithDirection(b, tip);
	}

	private boolean isThisWithDirection(BlockState state, Direction tip) {
		return state.is(this) && state.getValue(TIP_DIRECTION) == tip;
	}

	/** 26.4's thickness rule: what is in front of the segment decides tip, merged tip, frustum, middle or base. */
	private DripstoneThickness thickness(LevelReader level, BlockPos pos, Direction tip, boolean merge) {
		Direction base = tip.getOpposite();
		BlockState front = reader.apply(level, pos.relative(tip));
		if (isThisWithDirection(front, base)) {
			return !merge && front.getValue(THICKNESS) != DripstoneThickness.TIP_MERGE ? DripstoneThickness.TIP : DripstoneThickness.TIP_MERGE;
		}
		if (!isThisWithDirection(front, tip)) return DripstoneThickness.TIP;
		DripstoneThickness f = front.getValue(THICKNESS);
		if (f == DripstoneThickness.TIP || f == DripstoneThickness.TIP_MERGE) return DripstoneThickness.FRUSTUM;
		return isThisWithDirection(reader.apply(level, pos.relative(base)), tip) ? DripstoneThickness.MIDDLE : DripstoneThickness.BASE;
	}

	@Override
	public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		if (dir != Direction.UP && dir != Direction.DOWN) return state;
		Direction tip = state.getValue(TIP_DIRECTION);
		if (tip == Direction.DOWN && level.getBlockTicks().hasScheduledTick(pos, this)) return state;
		if (dir == tip.getOpposite() && !canSurvive(state, level, pos)) {
			level.scheduleTick(pos, this, tip == Direction.DOWN ? 2 : 1);
			return state;
		}
		boolean merged = state.getValue(THICKNESS) == DripstoneThickness.TIP_MERGE;
		return state.setValue(THICKNESS, thickness(level, pos, tip, merged));
	}

	// ---------------------------------------------------------------------------------------------------- attached base

	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
		super.onPlace(state, level, pos, old, moving);
		if (!level.isClientSide && !old.is(this)) refreshBase(level, pos, state.getValue(TIP_DIRECTION));
	}

	@Override
	public void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
		if (!level.isClientSide && !now.is(this)) {
			Direction tip = state.getValue(TIP_DIRECTION);
			BlockPos behind = pos.relative(tip.getOpposite());
			if (isThisWithDirection(level.getBlockState(behind), tip)) refreshBase(level, behind, tip);
		}
		super.onRemove(state, level, pos, now, moving);
	}

	/** Sets {@link #ATTACHED} on the first segment of the column through {@code pos} by the base rule. */
	public void refreshBase(LevelAccessor level, BlockPos pos, Direction tip) {
		BlockPos.MutableBlockPos start = pos.mutable();
		for (int i = 0; i < MAX_SCAN; i++) {
			BlockState behind = level.getBlockState(start.move(tip.getOpposite()));
			if (!isThisWithDirection(behind, tip)) {
				start.move(tip);
				break;
			}
		}
		BlockState first = level.getBlockState(start);
		if (!isThisWithDirection(first, tip)) return;
		int length = 1;
		BlockPos.MutableBlockPos cur = start.mutable();
		while (length < MAX_SCAN && isThisWithDirection(level.getBlockState(cur.move(tip)), tip)) length++;
		boolean shown = baseShown(start, length);
		if (first.getValue(ATTACHED) != shown) level.setBlock(start, first.setValue(ATTACHED, shown), Block.UPDATE_CLIENTS);
	}

	/** The base rule for a column of {@code length} whose first segment is at {@code start}. */
	public static boolean baseShown(BlockPos start, int length) {
		return FrostbittenRules.baseShown(length, FBConfig.ICICLE_BASE_MIN_LENGTH.get(), FBConfig.ICICLE_BASE_SHARE.get(),
				Mth.getSeed(start));
	}

	// ---------------------------------------------------------------------------------------------------- ticks: falling, melting, growth

	@Override
	public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (isStanding(state) && !canSurvive(state, level, pos)) level.destroyBlock(pos, true);
		else spawnFalling(state, level, pos);
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!isStartPos(state, level, pos) && wouldMelt(level, pos)) {
			if (!isStanding(state) && (!isTip(state) || level.getBlockState(pos.below()).isAir())) spawnFalling(state, level, pos);
			else level.destroyBlock(pos, true);
			return;
		}
		if (random.nextFloat() < FrostbittenRules.ICICLE_GROWTH_CHANCE && isHanging(state) && !level.getBlockState(pos.above()).is(this)) {
			grow(state, level, pos);
		}
	}

	private void grow(BlockState start, ServerLevel level, BlockPos pos) {
		if (!level.getBlockState(pos.above()).is(Blocks.PACKED_ICE) || wouldMelt(level, pos)) return;
		BlockPos.MutableBlockPos tip = pos.mutable();
		int length = 1;
		while (!isTip(level.getBlockState(tip))) {
			if (!isThisWithDirection(level.getBlockState(tip.move(Direction.DOWN)), Direction.DOWN)) return;
			length++;
		}
		BlockState tipState = level.getBlockState(tip);
		if (length >= FrostbittenRules.ICICLE_MAX_GROWTH || tipState.getValue(THICKNESS) != DripstoneThickness.TIP
				|| tipState.getValue(WATERLOGGED)) return;
		BlockPos below = tip.below();
		BlockState there = level.getBlockState(below);
		if (!there.getFluidState().isEmpty() || !there.isAir()) return;
		level.setBlockAndUpdate(below, defaultBlockState().setValue(TIP_DIRECTION, Direction.DOWN).setValue(THICKNESS, DripstoneThickness.TIP));
	}

	private boolean wouldMelt(LevelReader level, BlockPos pos) {
		return level.dimensionType().ultraWarm() || level.getBrightness(LightLayer.BLOCK, pos) > FrostbittenRules.ICICLE_MELT_LIGHT
				|| level.getBlockState(pos.below()).is(FBTags.MELTS_ICICLE_ABOVE) || level.getBlockState(pos.below(2)).is(FBTags.MELTS_ICICLE_ABOVE);
	}

	private boolean isStartPos(BlockState state, LevelReader level, BlockPos pos) {
		Direction tip = state.getValue(TIP_DIRECTION);
		return !level.getBlockState(pos.relative(tip.getOpposite())).is(this);
	}

	private static boolean isHanging(BlockState state) {
		return state.getValue(TIP_DIRECTION) == Direction.DOWN;
	}

	private static boolean isStanding(BlockState state) {
		return state.getValue(TIP_DIRECTION) == Direction.UP;
	}

	private static boolean isTip(BlockState state) {
		if (!(state.getBlock() instanceof IcicleBlock)) return false;
		DripstoneThickness t = state.getValue(THICKNESS);
		return t == DripstoneThickness.TIP || t == DripstoneThickness.TIP_MERGE;
	}

	private void spawnFalling(BlockState state, ServerLevel level, BlockPos pos) {
		BlockPos.MutableBlockPos at = pos.mutable();
		BlockState cur = state;
		while (cur.is(this) && isHanging(cur)) {
			FallingBlockEntity falling = FallingBlockEntity.fall(level, at, cur);
			if (isTip(cur)) {
				int size = Math.max(1 + pos.getY() - at.getY(), 6);
				falling.setHurtsEntities(size, 40);
				break;
			}
			at.move(Direction.DOWN);
			cur = level.getBlockState(at);
		}
	}

	@Override
	public void onBrokenAfterFall(Level level, BlockPos pos, FallingBlockEntity entity) {
		if (!entity.isSilent()) level.playSound(null, pos, FBRegistry.ICICLE_LAND.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	@Override
	public DamageSource getFallDamageSource() {
		return DamageSource.FALLING_STALACTITE;
	}

	@Override
	public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
		if (isStanding(state) && state.getValue(THICKNESS) == DripstoneThickness.TIP) {
			entity.causeFallDamage(distance + 2.5F, 2.0F, DamageSource.STALAGMITE);
		} else {
			super.fallOn(level, state, pos, entity, distance);
		}
	}

	@Override
	public void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
		BlockPos pos = hit.getBlockPos();
		if (!level.isClientSide && projectile.mayInteract(level, pos) && projectile instanceof ThrownTrident
				&& projectile.getDeltaMovement().length() > 0.6) {
			level.destroyBlock(pos, true);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (isHanging(state) && state.getValue(THICKNESS) == DripstoneThickness.TIP && !state.getValue(WATERLOGGED)
				&& random.nextFloat() <= 0.02F) {
			level.addParticle(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SNOW.defaultBlockState()),
					pos.getX() + 0.5, pos.getY() + 5.0 / 16.0 - 1.0 / 16.0, pos.getZ() + 0.5, 0, 0, 0);
		}
	}
}
