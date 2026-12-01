// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfDensity;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 deep perf hook (perf.md 3.10): structure terrain shaping (Beardifier.compute, m_207386_). Creative Worldgen's
 * BeardifierSoftMixin modifies a variable inside the same method; its soft beard time is inside ours.
 */
@Mixin(value = Beardifier.class, remap = false)
public abstract class BeardifierPerfMixin {
	@Inject(method = "m_207386_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfBeardStart(DensityFunction.FunctionContext ctx, CallbackInfoReturnable<Double> cir) {
		PerfDensity.partStart(PerfDensity.PART_BEARD);
	}

	@Inject(method = "m_207386_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfBeardEnd(DensityFunction.FunctionContext ctx, CallbackInfoReturnable<Double> cir) {
		PerfDensity.partEnd(PerfDensity.PART_BEARD);
	}
}
