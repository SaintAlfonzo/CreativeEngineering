// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tinted Campfires recolors a campfire in its own click listener, which does nothing else: it takes the dye of the main
 * hand whichever hand clicked, also a dye of the same color, asks nobody whether the player may build, and spills the
 * food. {@code dyeing.WorldDye} is the only one to dye a campfire. Food, shovel, flint and steel and fire charge are in
 * the blocks' own {@code use} and stay as they are.
 */
@Pseudo
@Mixin(targets = "com.cozary.tintedcampfires.EventHandler", remap = false)
public abstract class TintedCampfiresNoOwnDyeMixin {

	@Inject(method = "ReplaceCampfire", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$dyedElsewhere(CallbackInfo ci) {
		ci.cancel();
	}
}
