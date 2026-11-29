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
 * T3 deep perf hook, launch switch (perf.md 3.10): a spline coordinate holds its named density function as a plain
 * registry reference (not a HolderHolder), so DensityFunctions.Spline.Coordinate.mapAll (m_224127_) under RandomState's
 * marked visitor wraps it the same way as {@link HolderHolderPerfMixin}.
 */
@Mixin(value = DensityFunctions.Spline.Coordinate.class, remap = false)
public abstract class SplineCoordinatePerfMixin {
	@Inject(method = "m_224127_", remap = false, require = 0, cancellable = true, at = @At("HEAD"))
	private void creativecommon$perfNamedCoordinate(DensityFunction.Visitor visitor, CallbackInfoReturnable<DensityFunctions.Spline.Coordinate> cir) {
		if (!(visitor instanceof PerfDensity.NamedVisitor)) return;
		DensityFunctions.Spline.Coordinate wrapped = PerfDensity.mapCoordinate(((DensityFunctions.Spline.Coordinate) (Object) this).function(), visitor);
		if (wrapped != null) cir.setReturnValue(wrapped);
	}
}
