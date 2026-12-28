// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cold Sweat's two brewing stand recipes (Awkward + soul sprout, + redstone) are gone with their potions
 * ({@link ColdSweatPotionsMixin}; row temperature #130, CA-32). The class holds nothing else. Only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.core.event.PotionRecipes", remap = false)
public abstract class ColdSweatPotionRecipesMixin {

	@Inject(method = "register", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$noRecipes(FMLCommonSetupEvent event, CallbackInfo ci) {
		ci.cancel();
	}
}
