// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfDensity;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 deep perf hook, launch switch (perf.md 3.10): a named density function mapped by RandomState's marked visitor
 * (DensityFunctions.HolderHolder.mapAll, m_207456_) comes back wrapped in a timer named after its registry key.
 * Under any other visitor (every NoiseChunk, or the switch off) this returns at once and vanilla runs.
 */
@Mixin(value = DensityFunctions.HolderHolder.class, remap = false)
public abstract class HolderHolderPerfMixin {
	@Inject(method = "m_207456_", remap = false, require = 0, cancellable = true, at = @At("HEAD"))
	private void creativecommon$perfNamed(DensityFunction.Visitor visitor, CallbackInfoReturnable<DensityFunction> cir) {
		if (!(visitor instanceof PerfDensity.NamedVisitor)) return;
		DensityFunction wrapped = PerfDensity.mapHolder(((DensityFunctions.HolderHolder) (Object) this).function(), visitor);
		if (wrapped != null) cir.setReturnValue(wrapped);
	}
}
