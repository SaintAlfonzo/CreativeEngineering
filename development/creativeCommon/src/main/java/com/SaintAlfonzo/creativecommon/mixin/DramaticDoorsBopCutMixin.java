// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.fizzware.dramaticdoors.forge.compat.registries.BiomesOPlentyCompat;
import com.mojang.logging.LogUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dramatic Doors 3.2.7 registers a short and a tall door, with their recipes, for each of 11 Biomes O' Plenty woods in one
 * call. The call is skipped while the doors are listed in {@link BlockCuts} (TODO {@code performance-and-server #53}).
 */
@Mixin(value = BiomesOPlentyCompat.class, remap = false)
public abstract class DramaticDoorsBopCutMixin {

	@Inject(method = "registerCompat()V", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativecommon$skipBopDoors(CallbackInfo ci) {
		if (!BlockCuts.isDramaticDoorsBopCut()) return;
		LogUtils.getLogger().info("[block cuts] Dramatic Doors Biomes O' Plenty doors left out (no blocks or items registered)");
		ci.cancel();
	}
}
