// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei.cycling;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.UpgradeRecipe;
import net.minecraft.world.level.Level;

/**
 * Smithing pages of the lunchbox skins (lunchboxes.md): the real recipe is one special recipe, which JEI does not draw.
 * One plain page per box and skin item the real recipe takes, with the result it gives.
 */
final class LunchboxSkins {

	private LunchboxSkins() {}

	private static final String TYPE = "creativedelight:lunchbox_skin";

	static List<UpgradeRecipe> pages(Level level) {
		List<UpgradeRecipe> out = new ArrayList<>();
		for (UpgradeRecipe real : level.getRecipeManager().getAllRecipesFor(RecipeType.SMITHING)) {
			if (!TYPE.equals(String.valueOf(net.minecraftforge.registries.ForgeRegistries.RECIPE_SERIALIZERS.getKey(real.getSerializer())))) {
				continue;
			}
			int n = 0;
			for (ItemStack box : CyclingCraftingPages.lunchboxItems()) {
				for (ItemStack skin : skins(real)) {
					SimpleContainer table = new SimpleContainer(box.copy(), skin.copy(), ItemStack.EMPTY);
					if (!real.matches(table, level)) {
						continue;
					}
					out.add(new UpgradeRecipe(new ResourceLocation(real.getId().getNamespace(), real.getId().getPath() + "/jei/" + n++),
							Ingredient.of(box.copy()), Ingredient.of(skin.copy()), real.assemble(table)));
				}
			}
		}
		return out;
	}

	/** The skin items, read from the recipe's own second ingredient. */
	private static List<ItemStack> skins(UpgradeRecipe real) {
		List<ItemStack> out = new ArrayList<>();
		for (net.minecraft.world.item.Item item : net.minecraftforge.registries.ForgeRegistries.ITEMS) {
			ItemStack s = new ItemStack(item);
			if (real.isAdditionIngredient(s)) {
				out.add(s);
			}
		}
		return out;
	}
}
