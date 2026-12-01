// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfTicks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T2 perf hooks on BlockState (feature_writeup/perf.md 3.8): random ticks (randomTick, m_222972_) and neighbor
 * updates (neighborChanged, m_60690_) per block id. ServerLevel.tickChunk only calls randomTick for states that pass
 * isRandomlyTicking, which IdleRandomTickMixin answers first, so these times are what the idle rules leave.
 */
@Mixin(value = BlockBehaviour.BlockStateBase.class, remap = false)
public abstract class RandomTickPerfMixin {
	@Inject(method = "m_222972_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfRandomTickStart(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		PerfTicks.randomTickStart(pos, false);
	}

	@Inject(method = "m_222972_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfRandomTickEnd(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		PerfTicks.randomTickEnd(level, (BlockState) (Object) this, pos);
	}

	@Inject(method = "m_60690_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfNeighborStart(Level level, BlockPos pos, Block from, BlockPos fromPos, boolean moved, CallbackInfo ci) {
		PerfTicks.neighborStart(level, pos);
	}

	@Inject(method = "m_60690_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfNeighborEnd(Level level, BlockPos pos, Block from, BlockPos fromPos, boolean moved, CallbackInfo ci) {
		PerfTicks.neighborEnd(level, (BlockState) (Object) this, pos);
	}
}
