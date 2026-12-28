// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.FlowingSplash;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Effective: opens and closes the span in which flowing water adds its splashes ({@link FlowingSplash}). */
@Pseudo
@Mixin(targets = "bottomtextdanny.effective_fg.util.EffectUtil", remap = false)
public class EffectiveFlowingSplashMixin {

	@Inject(method = "shouldSplashie", at = @At("RETURN"), remap = false)
	private static void creativecompat$open(CallbackInfoReturnable<Boolean> cir) {
		FlowingSplash.active = cir.getReturnValueZ();
	}

	@Inject(method = "shouldRipple", at = @At("HEAD"), remap = false)
	private static void creativecompat$close(CallbackInfoReturnable<Boolean> cir) {
		FlowingSplash.active = false;
	}
}
