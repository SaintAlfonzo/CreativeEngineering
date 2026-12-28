// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.cauldron;

import com.SaintAlfonzo.creativeoxidation.OxidationProperties;
import com.SaintAlfonzo.creativeoxidation.OxidationRules;
import com.SaintAlfonzo.creativeoxidation.OxidationStage;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The copper cauldron (blocks/new #16, R69, D23): water, lava or powder snow in one block, which ages, waxes and scrapes as
 * the other targets. Old copper holds less water: 3 levels clean and exposed, 2 weathered, 1 oxidized, always 3 waxed
 * ({@link OxidationRules#cauldronCapacity}); water above that is lost at the stage change. An unwaxed weathered or
 * oxidized one leaks water. Lava and powder snow are not limited and do not leak.
 *
 * <p>An empty cauldron is level 0 with content water. Hand interactions are its own ({@link CopperCauldronInteractions}):
 * vanilla's put a vanilla cauldron in place.
 */
public class CopperCauldronBlock extends AbstractCauldronBlock {
	public static final int FULL = 3;
	public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, FULL);
	public static final EnumProperty<Content> CONTENT = EnumProperty.create("content", Content.class);

	/** Vanilla cauldron's chances per precipitation tick. */
	private static final float RAIN_CHANCE = 0.05F;
	private static final float SNOW_CHANCE = 0.1F;

	public enum Content implements StringRepresentable {
		WATER("water"),
		LAVA("lava"),
		POWDER_SNOW("powder_snow");

		private final String id;

		Content(String id) {
			this.id = id;
		}

		@Override
		public String getSerializedName() {
			return id;
		}
	}

	public CopperCauldronBlock(Properties properties) {
		super(properties, CopperCauldronInteractions.MAP);
		registerDefaultState(stateDefinition.any().setValue(LEVEL, 0).setValue(CONTENT, Content.WATER));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL, CONTENT, OxidationProperties.STAGE, OxidationProperties.WAXED);
	}

	public static boolean isEmpty(BlockState state) {
		return state.getValue(LEVEL) == 0;
	}

	/** Holds this content, at least one level of it. */
	public static boolean holds(BlockState state, Content content) {
		return !isEmpty(state) && state.getValue(CONTENT) == content;
	}

	/** The levels of this content the cauldron holds at its stage. */
	public static int capacity(BlockState state, Content content) {
		return content == Content.WATER
				? OxidationRules.cauldronCapacity(state.getValue(OxidationProperties.STAGE), state.getValue(OxidationProperties.WAXED))
				: FULL;
	}

	/** The same cauldron with this content, filled no higher than its capacity; level 0 is the empty one. */
	public static BlockState with(BlockState state, Content content, int level) {
		int held = Math.min(Math.max(level, 0), capacity(state, content));
		return state.setValue(CONTENT, held == 0 ? Content.WATER : content).setValue(LEVEL, held);
	}

	/** Whether one more level of this content goes in. */
	public static boolean takes(BlockState state, Content content) {
		return isEmpty(state) || state.getValue(CONTENT) == content && state.getValue(LEVEL) < capacity(state, content);
	}

	/** One level more or less. */
	static void step(BlockState state, Level level, BlockPos pos, Content content, int by) {
		BlockState next = with(state, content, state.getValue(LEVEL) + by);
		level.setBlockAndUpdate(pos, next);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(next));
	}

	/** A stage change, scraped wax or a command can leave more water in than the cauldron holds. */
	@Override
	public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
		super.onPlace(state, level, pos, old, moving);
		BlockState fitting = with(state, state.getValue(CONTENT), state.getValue(LEVEL));
		if (fitting != state) level.setBlockAndUpdate(pos, fitting);
	}

	@Override
	public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		InteractionResult result = super.use(state, level, pos, player, hand, hit);
		return result.consumesAction() ? result : CopperCauldronInteractions.wash(state, level, pos, player, hand, player.getItemInHand(hand));
	}

	private static double leakChance(BlockState state) {
		return holds(state, Content.WATER)
				? OxidationRules.cauldronLeakChance(state.getValue(OxidationProperties.STAGE), state.getValue(OxidationProperties.WAXED)) : 0;
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return leakChance(state) > 0;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextDouble() < leakChance(state)) step(state, level, pos, Content.WATER, -1);
	}

	@Override
	public void handlePrecipitation(BlockState state, Level level, BlockPos pos, Biome.Precipitation precipitation) {
		if (precipitation == Biome.Precipitation.NONE) return;
		boolean rain = precipitation == Biome.Precipitation.RAIN;
		Content content = rain ? Content.WATER : Content.POWDER_SNOW;
		if (takes(state, content) && level.getRandom().nextFloat() < (rain ? RAIN_CHANCE : SNOW_CHANCE)) step(state, level, pos, content, 1);
	}

	@Override
	protected boolean canReceiveStalactiteDrip(Fluid fluid) {
		return fluid == Fluids.WATER || fluid == Fluids.LAVA;
	}

	@Override
	protected void receiveStalactiteDrip(BlockState state, Level level, BlockPos pos, Fluid fluid) {
		if (fluid == Fluids.WATER && takes(state, Content.WATER)) {
			step(state, level, pos, Content.WATER, 1);
			level.levelEvent(1047, pos, 0);
		} else if (fluid == Fluids.LAVA && isEmpty(state)) {
			step(state, level, pos, Content.LAVA, FULL);
			level.levelEvent(1046, pos, 0);
		}
	}

	@Override
	public boolean isFull(BlockState state) {
		return !isEmpty(state) && state.getValue(LEVEL) >= capacity(state, state.getValue(CONTENT));
	}

	@Override
	protected double getContentHeight(BlockState state) {
		if (holds(state, Content.LAVA)) return 0.9375;
		return (6 + state.getValue(LEVEL) * 3) / 16.0;
	}

	/** Water and powder snow put a burning entity out and lose a level; lava burns. */
	@Override
	public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
		if (isEmpty(state) || !isEntityInsideContent(state, pos, entity)) return;
		if (state.getValue(CONTENT) == Content.LAVA) {
			entity.lavaHurt();
		} else if (!level.isClientSide && entity.isOnFire()) {
			entity.clearFire();
			if (entity.mayInteract(level, pos)) step(state, level, pos, Content.WATER, -1);
		}
	}

	@Override
	public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
		return state.getValue(LEVEL);
	}
}
