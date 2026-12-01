// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfTicks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** T2 perf hook (perf.md 3.8): fluid random ticks (FluidState.randomTick, m_230562_) per fluid id. */
@Mixin(value = FluidState.class, remap = false)
public abstract class FluidRandomTickPerfMixin {
	@Inject(method = "m_230562_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfFluidTickStart(Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		PerfTicks.randomTickStart(pos, true);
	}

	@Inject(method = "m_230562_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfFluidTickEnd(Level level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		PerfTicks.randomTickEnd(level, (FluidState) (Object) this, pos);
	}
}
