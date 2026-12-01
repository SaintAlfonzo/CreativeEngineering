// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfDensity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** T3 deep perf hook (perf.md 3.10): the noise aquifer (Aquifer.NoiseBasedAquifer.computeSubstance, m_207104_). */
@Mixin(targets = "net.minecraft.world.level.levelgen.Aquifer$NoiseBasedAquifer", remap = false)
public abstract class AquiferPerfMixin {
	@Inject(method = "m_207104_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfAquiferStart(DensityFunction.FunctionContext ctx, double density, CallbackInfoReturnable<BlockState> cir) {
		PerfDensity.partStart(PerfDensity.PART_AQUIFER);
	}

	@Inject(method = "m_207104_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfAquiferEnd(DensityFunction.FunctionContext ctx, double density, CallbackInfoReturnable<BlockState> cir) {
		PerfDensity.partEnd(PerfDensity.PART_AQUIFER);
	}
}
