// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.barbeques.recipe;

import com.SaintAlfonzo.creativedelight.food.Flavors;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;

import java.util.List;
import java.util.Map;

/**
 * The flavor cap (food/seasoning #3, #22; plan_1.4.0_build.md B51): a plain food holds 1 flavor and a grilled one 3, salt
 * included; food seasoned under the old cap keeps its flavors. And the Grill's meats: which raw meats it takes, with
 * which result and time. Runs the pack's own classes with the config defaults.
 */
public class FlavorCapTest {
	static final ResourceLocation ONION = id("creativedelight:onion"), GARLIC = id("creativedelight:garlic"),
			PEPPER = id("barbequesdelight:pepper"), CHEESE = id("creativedelight:cheese"),
			HOT = id("barbequesdelight:buffalo"), GRILLED = id("barbequesdelight:grilled");
	static int fails = 0, checks = 0;

	static ResourceLocation id(String s) {
		return new ResourceLocation(s);
	}

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) {
			fails++;
			System.out.println("FAIL " + what);
		}
	}

	static ItemStack salt(ItemStack stack) {
		stack.getOrCreateTag().putBoolean("Salted", true);
		return stack;
	}

	static ItemStack food(ResourceLocation... flavors) {
		ItemStack stack = new ItemStack(Items.COOKED_BEEF);
		return flavors.length == 0 ? stack : Flavors.with(stack, List.of(flavors));
	}

	static boolean takes(ItemStack food, ResourceLocation... adding) {
		return Flavors.canAdd(food, List.of(adding));
	}

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Flavors.define("{\"id\":\"creativedelight:onion\",\"saturation\":2,\"combines\":[\"creativedelight:garlic\"]}");
		Flavors.define("{\"id\":\"creativedelight:garlic\",\"saturation\":2}");
		Flavors.define("{\"id\":\"creativedelight:cheese\",\"saturation\":2}");
		Flavors.define("{\"id\":\"barbequesdelight:pepper\",\"saturation\":2,\"fast\":true}");
		Flavors.define("{\"id\":\"barbequesdelight:buffalo\",\"saturation\":2,\"transform\":{\"duration\":0.5,\"amplifier\":1}}");
		Flavors.define("{\"id\":\"barbequesdelight:grilled\",\"saturation\":2,\"station\":true,\"addsSlots\":true,\"combinesAll\":true}");
		Flavors.pair("salt:salted", "barbequesdelight:pepper", 1);

		// plain: one flavor or salt
		check(takes(food(), ONION), "plain food takes a flavor");
		check(Flavors.canSalt(food()), "plain food takes salt");
		check(!takes(food(), ONION, GARLIC), "plain food refuses a pair at once");
		check(!takes(food(ONION), GARLIC), "flavored food refuses a second flavor that combines");
		check(!Flavors.canSalt(food(ONION)), "flavored food refuses salt");
		check(!takes(salt(food()), PEPPER), "salted food refuses a flavor");
		check(!Flavors.canSalt(salt(food())), "salted food refuses salt");

		// the Grill: Grilled takes no slot
		ItemStack g = salt(food());
		check(Flavors.addFromStation(g, GRILLED) && Flavors.of(g).contains(GRILLED), "salted food gets Grilled");
		check(takes(g, PEPPER), "grilled salted food takes a second flavor");
		check(Flavors.pairsOn(Flavors.with(g.copy(), List.of(PEPPER))).size() == 1, "salt and pepper pair on it");

		// grilled: three, salt included
		check(takes(food(GRILLED), ONION, GARLIC), "grilled food takes a pair at once");
		check(!takes(food(GRILLED), ONION, CHEESE), "flavors that do not combine stay apart on grilled food");
		check(Flavors.canSalt(food(GRILLED, ONION, GARLIC)), "grilled food with 2 flavors takes salt as the third");
		check(!takes(salt(food(GRILLED, ONION)), CHEESE), "salted grilled food: combines still decides");
		check(takes(salt(food(GRILLED, ONION)), GARLIC), "salted grilled food takes a third");
		Flavors.define("{\"id\":\"test:any\",\"combinesAll\":true}");
		check(!takes(salt(food(GRILLED, ONION, GARLIC)), id("test:any")), "grilled food refuses a fourth");
		check(!Flavors.canSalt(food(GRILLED, ONION, GARLIC, id("test:any"))), "grilled food with 3 flavors refuses salt");

		// food of older worlds: over the cap, nothing taken off, Grilled still added
		ItemStack old = salt(food(ONION, GARLIC));
		CompoundTag before = old.getTag().copy();
		check(!takes(old, PEPPER) && old.getTag().equals(before), "old food over the cap takes no more and keeps all");
		check(Flavors.addFromStation(old, GRILLED) && Flavors.of(old).size() == 3 && Flavors.salted(old), "old food keeps its flavors on the Grill");
		ItemStack older = food(ONION, GARLIC, CHEESE, PEPPER);
		check(Flavors.addFromStation(older, GRILLED) && Flavors.of(older).size() == 5, "Grilled goes on whatever the food carries");

		// kinds that change the food
		FoodProperties base = new FoodProperties.Builder().nutrition(2)
				.effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 0), 1f).build();
		check(Flavors.foodProperties(food(ONION), base) == base, "a flavor without kinds leaves the food");
		check(Flavors.foodProperties(food(PEPPER), base).isFastFood(), "pepper: eaten fast");
		MobEffectInstance e = Flavors.foodProperties(food(HOT), base).getEffects().get(0).getFirst();
		check(e.getDuration() == 100 && e.getAmplifier() == 1, "buffalo: half the time, one level up, once");

		// the Grill's meats
		tag("meat/raw", Items.BEEF, Items.MUTTON, Items.RABBIT);
		tag("fish/raw", Items.COD);
		RecipeManager rm = new RecipeManager();
		rm.replaceRecipes(List.<Recipe<?>>of(
				new SmeltingRecipe(id("t:beef_furnace"), "", Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), 0f, 200),
				new SmokingRecipe(id("t:beef_smoker"), "", Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), 0f, 100),
				new SmeltingRecipe(id("t:cod"), "", Ingredient.of(Items.COD), new ItemStack(Items.COOKED_COD), 0f, 200),
				new SmeltingRecipe(id("t:rabbit"), "", Ingredient.of(Items.RABBIT), new ItemStack(Items.LEATHER), 0f, 200),
				new SmokingRecipe(id("t:potato"), "", Ingredient.of(Items.POTATO), new ItemStack(Items.BAKED_POTATO), 0f, 100)));
		GrillingRecipe beef = GrillMeats.cooking(rm, new ItemStack(Items.BEEF));
		check(beef != null && beef.output.is(Items.COOKED_BEEF) && beef.barbecuingTime == 100, "beef: the smoker's result and time");
		GrillingRecipe cod = GrillMeats.cooking(rm, new ItemStack(Items.COD));
		check(cod != null && cod.output.is(Items.COOKED_COD) && cod.barbecuingTime == 200, "cod: the furnace's when there is no smoking recipe");
		check(GrillMeats.cooking(rm, new ItemStack(Items.MUTTON)) == null, "a meat without a recipe is refused");
		check(GrillMeats.cooking(rm, new ItemStack(Items.RABBIT)) == null, "a meat that cooks into no food is refused");
		check(GrillMeats.isRaw(new ItemStack(Items.BEEF)) && GrillMeats.isRaw(new ItemStack(Items.COD)), "raw meat and fish families");
		check(!GrillMeats.isRaw(new ItemStack(Items.POTATO)), "a potato is no meat");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}

	@SuppressWarnings("deprecation")
	static void tag(String family, Item... items) {
		TagKey<Item> key = TagKey.create(Registry.ITEM_REGISTRY, id("creativedelight:food_family/" + family));
		for (Item item : items) {
			Holder.Reference<Item> holder = item.builtInRegistryHolder();
			bind(holder, key);
		}
	}

	/** Holder.Reference.bindTags is package-private. */
	static void bind(Holder.Reference<Item> holder, TagKey<Item> key) {
		try {
			var m = Holder.Reference.class.getDeclaredMethod("bindTags", java.util.Collection.class);
			m.setAccessible(true);
			m.invoke(holder, List.of(key));
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}
}
