// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.hostiledelight;

import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dioxide is not a brew: Hostile Delight's awkward potion + guardian fillet recipe is not registered, so the brewing
 * stand, JEI, Immersive Engineering and Create, which all read Forge's brewing registry, know none (jei-coverage #32).
 */
@Pseudo
@Mixin(targets = "net.mcreator.hostiledelight.recipes.brewing.DioxidingpotrecpBrewingRecipe", remap = false)
public abstract class DioxideBrewingMixin {

	@Inject(method = "init", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativedelight$noDioxideBrew(FMLCommonSetupEvent event, CallbackInfo ci) {
		ci.cancel();
	}
}
