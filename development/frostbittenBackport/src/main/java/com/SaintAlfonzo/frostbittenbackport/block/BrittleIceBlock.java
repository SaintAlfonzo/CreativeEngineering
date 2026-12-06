// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.block;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;

/**
 * Minecraft 26.4's brittle ice (row {@code temperature #32}, FB-2), the lid of 26.4's ice crevasses. A living mob or
 * player standing on it cracks it one stage (age 0 to 3, at most once per 24 ticks); past stage 3 it breaks into
 * nothing, and a break cracks the brittle ice beside it. Mobs crack it only with mobGriefing, players not in spawn
 * protection; {@code #frostbittenbackport:does_not_break_brittle_ice} (Frostbitten, stray) never do. It drops only
 * with Silk Touch and melts away in bright block light like ice. The pack generates Immersive Weathering's thin ice
 * instead (FB-2), so this block appears only through the ported ice caves biome or commands.
 */
public class BrittleIceBlock extends HalfTransparentBlock {
	public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

	public BrittleIceBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(AGE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(AGE);
	}

	@Override
	public PushReaction getPistonPushReaction(BlockState state) {
		return PushReaction.DESTROY;
	}

	@Override
	public boolean skipRendering(BlockState state, BlockState adjacent, Direction dir) {
		return adjacent.is(FBTags.FACE_OCCLUDING_ICE_BLOCKS) || super.skipRendering(state, adjacent, dir);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (level instanceof ServerLevel server && cracks(entity, pos, server) && !server.getBlockTicks().hasScheduledTick(pos, this)) {
			if (crack(state, server, pos)) spread(server, pos, server.getRandom());
			server.scheduleTick(pos, this, FrostbittenRules.BRITTLE_ICE_DELAY);
		}
		super.stepOn(level, pos, state, entity);
	}

	private static boolean cracks(Entity entity, BlockPos pos, ServerLevel level) {
		if (!(entity instanceof LivingEntity) || entity.getType().is(FBTags.DOES_NOT_BREAK_BRITTLE_ICE)) return false;
		if (entity instanceof Player player) return !level.getServer().isUnderSpawnProtection(level, pos, player);
		return level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
	}

	/** One crack stage; true when the block broke instead. */
	private boolean crack(BlockState state, ServerLevel level, BlockPos pos) {
		int age = state.getValue(AGE);
		if (age < 3) {
			level.setBlock(pos, state.setValue(AGE, age + 1), Block.UPDATE_CLIENTS);
			level.playSound(null, pos, FBRegistry.BRITTLE_ICE_CRACK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
			if (age == 0) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 1.0,
						pos.getZ() + 0.5, 8, 0.3, 0.05, 0.3, 0.05);
			}
			level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
			return false;
		}
		level.destroyBlock(pos, false);
		return true;
	}

	private void spread(ServerLevel level, BlockPos pos, RandomSource random) {
		BlockPos.MutableBlockPos n = new BlockPos.MutableBlockPos();
		for (Direction d : Direction.values()) {
			n.setWithOffset(pos, d);
			BlockState s = level.getBlockState(n);
			if (s.is(this) && !crack(s, level, n)) level.scheduleTick(n.immutable(), this, FrostbittenRules.BRITTLE_ICE_DELAY);
		}
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	/** Melts away (into nothing) in block light above 11 minus its opacity, as ice melts. */
	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getBrightness(LightLayer.BLOCK, pos) > 11 - state.getLightBlock(level, pos)) level.destroyBlock(pos, false);
	}
}
