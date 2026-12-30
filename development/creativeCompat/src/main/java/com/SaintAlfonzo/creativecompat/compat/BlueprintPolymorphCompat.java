package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Optional;

/**
 * Polymorph recipe selection in Create's Crafting Blueprint (server half and shared recipe rule).
 * <ul>
 *   <li>The menu ({@code mixin.BlueprintMenuPolymorphMixin}) works its result icon out with the recipe picked in
 *       Polymorph.</li>
 *   <li>The hung blueprint ({@code mixin.BlueprintEntityRecipeMixin}, and its on-screen preview,
 *       {@code mixin.BlueprintOverlayRecipeMixin}) crafts the recipe whose result is the icon it shows
 *       ({@link #recipeFor}). Create took the first matching recipe there, whatever the icon said. So the icon is the
 *       stored pick: nothing new is saved, and everyone who uses the blueprint gets what it shows.</li>
 * </ul>
 * With an icon set by hand that no matching recipe makes, the first match is crafted, as before.
 */
public final class BlueprintPolymorphCompat {

	/** The result icon in a blueprint's 11 saved slots (0 to 8 are the grid, 10 the second icon). */
	public static final int RESULT_SLOT = 9;

	private BlueprintPolymorphCompat() {}

	/** Implemented on {@code BlueprintMenu} by the mixin. */
	public interface PolymorphBlueprintMenu {
		void creativeengineering$offerRecipes();

		Slot creativeengineering$resultSlot();
	}

	/** Only the list is sent on opening; the icon stays as it was saved. */
	@SubscribeEvent
	public static void onContainerOpen(PlayerContainerEvent.Open event) {
		if (event.getContainer() instanceof PolymorphBlueprintMenu menu) {
			menu.creativeengineering$offerRecipes();
		}
	}

	/** The matching recipe that makes {@code icon} (same item, then count and data as tie breakers), else the first match. */
	public static Optional<CraftingRecipe> recipeFor(RecipeManager manager, CraftingContainer grid, Level level, ItemStack icon) {
		Optional<CraftingRecipe> first = manager.getRecipeFor(RecipeType.CRAFTING, grid, level);
		if (icon.isEmpty() || first.isEmpty() || score(first.get(), grid, icon) == 3) {
			return first;
		}
		CraftingRecipe best = first.get();
		int bestScore = score(best, grid, icon);
		for (CraftingRecipe recipe : manager.getRecipesFor(RecipeType.CRAFTING, grid, level)) {
			int score = score(recipe, grid, icon);
			if (score > bestScore) {
				best = recipe;
				bestScore = score;
			}
		}
		return Optional.of(best);
	}

	private static int score(CraftingRecipe recipe, CraftingContainer grid, ItemStack icon) {
		ItemStack result = recipe.assemble(grid);
		if (result.isEmpty() || !result.is(icon.getItem())) {
			return 0;
		}
		if (result.getCount() != icon.getCount()) {
			return 1;
		}
		return ItemStack.tagMatches(result, icon) ? 3 : 2;
	}
}
