// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfSpawns;
import com.SaintAlfonzo.creativecommon.perf.PerfTicks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * T2 perf hooks on ServerLevel (perf.md 3.8): chunk ticks split at the profiler's "tickBlocks" mark into weather
 * (thunder, ice and snow, precipitation) and the random tick loop (tickChunk, m_8714_); scheduled block and fluid
 * ticks per id (tickBlock m_184112_, tickFluid m_184076_); custom spawners per class (tickCustomSpawners m_8799_
 * around each CustomSpawner.tick, m_7995_, matched to the list by position).
 */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class ServerLevelT2PerfMixin {
	@Shadow(remap = false) @Final private List<CustomSpawner> f_8558_;

	@Inject(method = "m_8714_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfChunkStart(LevelChunk chunk, int randomTicks, CallbackInfo ci) {
		PerfTicks.chunkStart((ServerLevel) (Object) this);
	}

	@Inject(method = "m_8714_", remap = false, require = 0, at = @At(value = "INVOKE_STRING",
			target = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6182_(Ljava/lang/String;)V", args = "ldc=tickBlocks"))
	private void creativecommon$perfChunkLoop(LevelChunk chunk, int randomTicks, CallbackInfo ci) {
		PerfTicks.chunkLoop();
	}

	@Inject(method = "m_8714_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfChunkEnd(LevelChunk chunk, int randomTicks, CallbackInfo ci) {
		PerfTicks.chunkEnd((ServerLevel) (Object) this);
	}

	@Inject(method = "m_184112_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfBlockTickStart(BlockPos pos, Block block, CallbackInfo ci) {
		PerfTicks.scheduledStart(pos);
	}

	@Inject(method = "m_184112_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfBlockTickEnd(BlockPos pos, Block block, CallbackInfo ci) {
		PerfTicks.scheduledEnd((ServerLevel) (Object) this, block, pos);
	}

	@Inject(method = "m_184076_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfFluidTickStart(BlockPos pos, Fluid fluid, CallbackInfo ci) {
		PerfTicks.scheduledStart(pos);
	}

	@Inject(method = "m_184076_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfFluidTickEnd(BlockPos pos, Fluid fluid, CallbackInfo ci) {
		PerfTicks.scheduledEnd((ServerLevel) (Object) this, fluid, pos);
	}

	@Inject(method = "m_8799_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfCustomSpawnersStart(boolean hostile, boolean peaceful, CallbackInfo ci) {
		PerfSpawns.customStart();
	}

	@Inject(method = "m_8799_", remap = false, require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/CustomSpawner;m_7995_(Lnet/minecraft/server/level/ServerLevel;ZZ)I"))
	private void creativecommon$perfCustomSpawnerBefore(boolean hostile, boolean peaceful, CallbackInfo ci) {
		PerfSpawns.customBefore(f_8558_);
	}

	@Inject(method = "m_8799_", remap = false, require = 0, at = @At(value = "INVOKE", shift = At.Shift.AFTER,
			target = "Lnet/minecraft/world/level/CustomSpawner;m_7995_(Lnet/minecraft/server/level/ServerLevel;ZZ)I"))
	private void creativecommon$perfCustomSpawnerAfter(boolean hostile, boolean peaceful, CallbackInfo ci) {
		PerfSpawns.customAfter((ServerLevel) (Object) this, f_8558_);
	}
}
