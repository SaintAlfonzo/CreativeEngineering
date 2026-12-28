// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.jei;

import java.util.List;

import javax.annotation.ParametersAreNonnullByDefault;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.mojang.logging.LogUtils;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** JEI page for {@link ChopsticksCategory}. Not there without Roll Delight. */
@ParametersAreNonnullByDefault
@JeiPlugin
public class ChopsticksJEI implements IModPlugin {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ResourceLocation ID = new ResourceLocation(CreativeDelight.MOD_ID, "chopsticks");

	private static boolean absent() {
		return !ForgeRegistries.ITEMS.containsKey(ChopsticksCategory.CHOPSTICKS);
	}

	@Override
	public ResourceLocation getPluginUid() {
		return ID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		if (absent()) return;
		registration.addRecipeCategories(new ChopsticksCategory(registration.getJeiHelpers().getGuiHelper()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		if (absent()) return;
		List<ChopsticksCategory.Display> foods = ChopsticksCategory.collect();
		registration.addRecipes(ChopsticksCategory.TYPE, foods);
		LOGGER.info("[jei] Chopsticks: {} food(s)", foods.size());
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		if (absent()) return;
		registration.addRecipeCatalyst(ChopsticksCategory.chopsticks(), ChopsticksCategory.TYPE);
	}
}
