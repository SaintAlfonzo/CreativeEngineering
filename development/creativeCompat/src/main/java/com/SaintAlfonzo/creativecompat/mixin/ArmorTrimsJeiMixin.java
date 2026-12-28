// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import gg.hipposgrumm.armor_trims.compat.jei.JEI_Armortrims;
import mezz.jei.api.registration.IRecipeRegistration;

/**
 * Armor Trims' JEI plugin adds its recipes under a type its own categories were not registered with, so its
 * {@code registerRecipes} always throws before adding anything. JEI drops a plugin that threw from its plugin list for
 * the rest of the session, so from the second JEI start on (a {@code /reload}, a rejoin) the two categories are not
 * registered at all and {@code compat.jei.SmithingTemplateJEI} has no page to fill. Skipping the call keeps the plugin
 * in the list; {@code compat.jei.ArmorTrimsSmithing} adds the recipes.
 */
@Mixin(value = JEI_Armortrims.class, remap = false)
public abstract class ArmorTrimsJeiMixin {

	@Inject(method = "registerRecipes", at = @At("HEAD"), cancellable = true)
	private void creativecompat$skipBrokenRecipes(IRecipeRegistration registration, CallbackInfo ci) {
		ci.cancel();
	}
}
