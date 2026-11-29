// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T5 perf hook (perf.md 3.9): JEI 11's start steps ("Starting JEI", "Building ingredient list", "Building ingredient
 * filter", "Building runtime" ...) from its LoggedTimer start(message) / stop(); JEI keeps two copies of the class.
 */
@Pseudo
@Mixin(targets = {"mezz.jei.core.util.LoggedTimer", "mezz.jei.common.util.LoggedTimer"}, remap = false)
public abstract class JeiLoggedTimerPerfMixin {
	@Inject(method = "start", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfJeiStart(String message, CallbackInfo ci) {
		PerfLoad.jeiTimerStart(this, message);
	}

	@Inject(method = "stop", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfJeiStop(CallbackInfo ci) {
		PerfLoad.jeiTimerStop(this);
	}
}
