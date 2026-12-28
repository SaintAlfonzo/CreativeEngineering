// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.barbeques.recipe;

import com.SaintAlfonzo.creativedelight.barbeques.BarbequesDelight;
import com.SaintAlfonzo.creativedelight.barbeques.registry.BBQRecipes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * What a Grill slot takes (food/seasoning #22): the skewers' grilling recipes, and any raw meat or fish (whole or cut, the
 * raw meat and fish food families) that a smoker or a furnace cooks into food. Meat takes that recipe's result and
 * time, the smoker's first. No recipe files: a meat added to a family with a smoking recipe works on the Grill.
 */
public final class GrillMeats {
    /** The raw meat and fish food families (tags written by Creative Delight's flavor_tags.js). */
    private static final List<TagKey<Item>> RAW = List.of(family("meat/raw"), family("meat/raw_cut"),
            family("fish/raw"), family("fish/raw_cut"));

    private GrillMeats() {
    }

    private static TagKey<Item> family(String path) {
        return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativedelight", "food_family/" + path));
    }

    /** The grilling recipe of {@code stack}: its own, else the one made from its smoking or smelting recipe; null if none. */
    @Nullable
    public static GrillingRecipe find(RecipeManager recipes, ItemStack stack) {
        for (GrillingRecipe r : recipes.getAllRecipesFor(BBQRecipes.GRILLING.get())) {
            if (r.matches(stack)) {
                return r;
            }
        }
        return isRaw(stack) ? cooking(recipes, stack) : null;
    }

    static boolean isRaw(ItemStack stack) {
        return RAW.stream().anyMatch(stack::is);
    }

    /** {@code stack}'s smoking, else smelting recipe as a grilling recipe; null when neither gives food. */
    @Nullable
    static GrillingRecipe cooking(RecipeManager recipes, ItemStack stack) {
        GrillingRecipe smoked = first(recipes.getAllRecipesFor(RecipeType.SMOKING), stack);
        return smoked != null ? smoked : first(recipes.getAllRecipesFor(RecipeType.SMELTING), stack);
    }

    @Nullable
    private static GrillingRecipe first(List<? extends AbstractCookingRecipe> recipes, ItemStack stack) {
        for (AbstractCookingRecipe r : recipes) {
            // food only: a meat that a furnace also turns into something else (leather, dye) is not grilled into that
            if (r.getIngredients().get(0).test(stack) && r.getResultItem().isEdible()) {
                ResourceLocation item = ForgeRegistries.ITEMS.getKey(stack.getItem());
                return new GrillingRecipe(BarbequesDelight.loc("grilling/meat/" + item.getNamespace() + "/" + item.getPath()),
                        Ingredient.of(stack.getItem()), r.getResultItem().copy(), Math.max(2, r.getCookingTime()));
            }
        }
        return null;
    }

    /** Every meat's grilling recipe, for JEI. */
    public static List<GrillingRecipe> all(RecipeManager recipes) {
        List<GrillingRecipe> out = new ArrayList<>();
        List<Item> seen = new ArrayList<>();
        for (TagKey<Item> tag : RAW) {
            for (Item item : ForgeRegistries.ITEMS.tags().getTag(tag)) {
                ItemStack stack = new ItemStack(item);
                if (seen.contains(item) || recipes.getAllRecipesFor(BBQRecipes.GRILLING.get()).stream().anyMatch(r -> r.matches(stack))) {
                    continue;
                }
                seen.add(item);
                GrillingRecipe r = cooking(recipes, stack);
                if (r != null) {
                    out.add(r);
                }
            }
        }
        return out;
    }
}
