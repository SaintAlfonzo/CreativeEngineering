// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.DhDimensions;
import com.seibel.distanthorizons.core.config.eventHandlers.IgnoredDimensionCsvHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No Distant Horizons in the Nether ({@link DhDimensions#hidden}), as if it stood in DH's {@code ignoredDimensionCsv}
 * (players own that file, and what they list there still counts). For such a dimension DH draws nothing, leaves the game's
 * fog alone, and stores no terrain of the chunks that load, on a dedicated server too. It does not stop DH's generator;
 * {@link DhNoGenerationMixin} does. Pseudo: DH may be removed.
 */
@Pseudo
@Mixin(value = IgnoredDimensionCsvHandler.class, remap = false)
public abstract class DhIgnoredDimensionMixin {

	@Inject(method = "dimensionNameShouldBeIgnored", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$hiddenHere(String dimension, CallbackInfoReturnable<Boolean> cir) {
		if (DhDimensions.hidden(dimension)) cir.setReturnValue(true);
	}
}
