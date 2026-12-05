// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativebrewing.potion;

import com.mojang.logging.LogUtils;

import java.util.function.Predicate;
import java.util.stream.Stream;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.common.brewing.BrewingRecipe;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import org.slf4j.Logger;

/**
 * Luck -> strong Luck takes a Hearth and Harvest horseshoe enchanted with Fortune, any level (plan_serious_fixes.md
 * DF7, potions/potions #5; it replaces glowstone, removed in kubejs_startup/creativebrewing/potions.js). The reagent
 * test reads the enchantment, so no plain or NBT-exact ingredient fits: each bottle type gets a Forge BrewingRecipe with
 * predicate ingredients. They list Fortune I to III horseshoes and Luck bottles for JEI, and the brewing stand tests the
 * predicates. Registered from FMLCommonSetupEvent only with Hearth and Harvest and Buzzier Bees (owner of strong Luck)
 * loaded; the horseshoe is Creative Loot chest loot.
 */
public final class FortuneHorseshoeBrewing {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final ResourceLocation HORSESHOE = new ResourceLocation("hearthandharvest", "horseshoe");
	private static final ResourceLocation STRONG_LUCK = new ResourceLocation("buzzier_bees", "strong_luck");

	private FortuneHorseshoeBrewing() {
	}

	public static void register() {
		ModList mods = ModList.get();
		if (!mods.isLoaded("hearthandharvest") || !mods.isLoaded("buzzier_bees")) return;
		Item horseshoe = ForgeRegistries.ITEMS.containsKey(HORSESHOE) ? ForgeRegistries.ITEMS.getValue(HORSESHOE) : null;
		Potion strongLuck = ForgeRegistries.POTIONS.containsKey(STRONG_LUCK) ? ForgeRegistries.POTIONS.getValue(STRONG_LUCK) : null;
		if (horseshoe == null || horseshoe == Items.AIR || strongLuck == null) {
			LOGGER.warn("[creativebrewing] {} or {} missing: Fortune horseshoe Luck brewing off", HORSESHOE, STRONG_LUCK);
			return;
		}
		Ingredient reagent = new PredicateIngredient(
			Stream.of(1, 2, 3).map(level -> {
				ItemStack shown = new ItemStack(horseshoe);
				shown.enchant(Enchantments.BLOCK_FORTUNE, level);
				return shown;
			}),
			stack -> stack.is(horseshoe) && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE, stack) > 0);
		for (Item bottle : new Item[] {Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION}) {
			Ingredient luck = new PredicateIngredient(Stream.of(PotionUtils.setPotion(new ItemStack(bottle), Potions.LUCK)),
				stack -> stack.is(bottle) && PotionUtils.getPotion(stack) == Potions.LUCK);
			BrewingRecipeRegistry.addRecipe(new BrewingRecipe(luck, reagent, PotionUtils.setPotion(new ItemStack(bottle), strongLuck)));
		}
		LOGGER.info("[creativebrewing] Fortune horseshoe brews Luck -> strong Luck");
	}

	/** Matches by predicate; the shown stacks are only for display (JEI). Never serialized: brewing is not synced. */
	private static final class PredicateIngredient extends Ingredient {
		private final Predicate<ItemStack> test;

		PredicateIngredient(Stream<ItemStack> shown, Predicate<ItemStack> test) {
			super(shown.map(Ingredient.ItemValue::new));
			this.test = test;
		}

		@Override
		public boolean test(@Nullable ItemStack stack) {
			return stack != null && !stack.isEmpty() && test.test(stack);
		}

		@Override
		public boolean isSimple() {
			return false;
		}
	}
}
