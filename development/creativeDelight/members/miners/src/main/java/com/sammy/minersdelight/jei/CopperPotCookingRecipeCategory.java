// SPDX-License-Identifier: GPL-3.0-only
package com.sammy.minersdelight.jei;

import mezz.jei.api.recipe.RecipeType;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;

/**
 * Upstream's category class name, kept for Create: Central Kitchen's JEI plugin, which reads {@link #COOKING} for the
 * Miner's Cooking Guide's click area and [+]. Without it that plugin throws while JEI starts, and JEI drops the whole
 * plugin (cutting board deploying pages and the other two guides included) for the session. The category itself is
 * {@link CopperPotCategory}.
 */
public final class CopperPotCookingRecipeCategory {
	public static final RecipeType<CookingPotRecipe> COOKING = CopperPotCategory.TYPE;

	private CopperPotCookingRecipeCategory() {}
}
