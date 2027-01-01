// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview.mixin;

import com.SaintAlfonzo.creativepreview.Fields;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The same as {@link HolderHolderMixin} for a named formula that a curve reads. */
@Mixin(DensityFunctions.Spline.Coordinate.class)
public abstract class SplineCoordinateMixin {
	@Shadow
	@Final
	private Holder<DensityFunction> function;

	@Inject(method = "mapAll", at = @At("HEAD"), cancellable = true)
	private void creativepreview$named(DensityFunction.Visitor visitor, CallbackInfoReturnable<DensityFunctions.Spline.Coordinate> cir) {
		if (visitor instanceof Fields f) {
			DensityFunction r = f.named(function);
			if (r != null) cir.setReturnValue(new DensityFunctions.Spline.Coordinate(Holder.direct(r)));
		}
	}
}
