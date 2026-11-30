// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.recipes.brewing.FleshInfectionPotionRecipeBrewingRecipe;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** No Flesh Infection brewing recipe: the potion is not registered (FthAllowlist). */
@Mixin(value = FleshInfectionPotionRecipeBrewingRecipe.class, remap = false)
public abstract class FthBrewingMixin {

	@Inject(method = "init", at = @At("HEAD"), cancellable = true, require = 1)
	private static void creativeflesh$noRecipe(FMLCommonSetupEvent event, CallbackInfo ci) {
		ci.cancel();
	}
}
