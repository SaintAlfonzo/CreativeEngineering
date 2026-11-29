// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfDensity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 deep perf hooks (perf.md 3.10): the noise fill's cell corners (NoiseChunk.fillSlice, m_209220_) and block states
 * (NoiseChunk.getInterpolatedState, m_209247_). Creative Worldgen's NoiseChunk mixin redirects inside forChunk only.
 */
@Mixin(value = NoiseChunk.class, remap = false)
public abstract class NoiseChunkPerfMixin {
	@Inject(method = "m_209220_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfSliceStart(boolean first, int x, CallbackInfo ci) {
		PerfDensity.partStart(PerfDensity.PART_SLICE);
	}

	@Inject(method = "m_209220_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfSliceEnd(boolean first, int x, CallbackInfo ci) {
		PerfDensity.partEnd(PerfDensity.PART_SLICE);
	}

	@Inject(method = "m_209247_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfStateStart(CallbackInfoReturnable<BlockState> cir) {
		PerfDensity.partStart(PerfDensity.PART_STATE);
	}

	@Inject(method = "m_209247_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfStateEnd(CallbackInfoReturnable<BlockState> cir) {
		PerfDensity.partEnd(PerfDensity.PART_STATE);
	}
}
