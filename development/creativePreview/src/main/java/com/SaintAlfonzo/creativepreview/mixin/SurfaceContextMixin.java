// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview.mixin;

import com.SaintAlfonzo.creativepreview.PreviewGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Grass and sand only grow near the height the formulas expect; a valley cut deeper counts as surface too. */
@Mixin(targets = "net.minecraft.world.level.levelgen.SurfaceRules$Context")
public abstract class SurfaceContextMixin {
	@Shadow
	int blockX;
	@Shadow
	int blockZ;

	@Inject(method = "getMinSurfaceLevel", at = @At("RETURN"), cancellable = true)
	private void creativepreview$valley(CallbackInfoReturnable<Integer> cir) {
		short[] top = PreviewGenerator.TOPS.get();
		if (top == null) return;
		int t = top[(blockZ & 15) << 4 | blockX & 15];
		if (t != Short.MIN_VALUE && t - 6 < cir.getReturnValue()) cir.setReturnValue(t - 6);
	}
}
