// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview.mixin;

import com.SaintAlfonzo.creativepreview.Fields;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A named terrain formula loses its name when the game copies it; {@link Fields} gets to see it before. */
@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$HolderHolder")
public abstract class HolderHolderMixin {
	@Shadow
	@Final
	private Holder<DensityFunction> function;

	@Inject(method = "mapAll", at = @At("HEAD"), cancellable = true)
	private void creativepreview$named(DensityFunction.Visitor visitor, CallbackInfoReturnable<DensityFunction> cir) {
		if (visitor instanceof Fields f) {
			DensityFunction r = f.named(function);
			if (r != null) cir.setReturnValue(r);
		}
	}
}
