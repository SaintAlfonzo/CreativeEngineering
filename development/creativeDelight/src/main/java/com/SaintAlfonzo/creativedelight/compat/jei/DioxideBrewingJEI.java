// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.jei;

import java.util.List;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.mojang.logging.LogUtils;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.vanilla.IJeiBrewingRecipe;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.alchemy.PotionUtils;
import org.slf4j.Logger;

/**
 * Hostile Delight's Dioxide potion has no brew (DioxideBrewingMixin), but JEI derives its splash and lingering steps from the
 * potion item itself: both are hidden (jei/jei-coverage #32).
 */
@JeiPlugin
public class DioxideBrewingJEI implements IModPlugin {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ResourceLocation UID = new ResourceLocation(CreativeDelight.MOD_ID, "dioxide_brewing");
	private static final ResourceLocation POTION = new ResourceLocation("hostiledelight", "dioxiding");

	@Override
	public ResourceLocation getPluginUid() {
		return UID;
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime) {
		if (!Registry.POTION.containsKey(POTION)) return;
		IRecipeManager recipes = runtime.getRecipeManager();
		List<IJeiBrewingRecipe> hide = recipes.createRecipeLookup(RecipeTypes.BREWING).get()
				.filter(r -> POTION.equals(Registry.POTION.getKey(PotionUtils.getPotion(r.getPotionOutput()))))
				.toList();
		if (!hide.isEmpty()) recipes.hideRecipes(RecipeTypes.BREWING, hide);
		LOGGER.info("[jei] hid {} Dioxide brewing recipe(s)", hide.size());
	}
}
