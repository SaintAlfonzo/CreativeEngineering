// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tool salvage in fire and lava (item_physics.md 9.6.1 R28, plan_item_physics_2.md P5; TODO item-physics #12).
 * Pickaxes, axes, shovels, hoes, swords and knives (diggers and swords with a tier) below netherite (tier level 4):
 * wooden tools leave ash; diamond tools survive fire and lava salvages them; every other tier (stone, flint, iron, gold,
 * modded tier 3 such as Biomancy) is salvaged by fire and destroyed by lava. The material and its count come from the
 * tool's crafting recipe (most common non-stick ingredient); the count formula is {@link BurnMath#salvage}.
 */
public final class ToolSalvage {

	private ToolSalvage() {}

	/** Material item and its recipe count per tool, for the recipe manager in use. */
	private static final Map<Item, Object[]> MATERIAL = new IdentityHashMap<>();
	private static RecipeManager materialFor;

	/** TOOL_SALVAGE, TOOL_WOOD, TOOL_DIAMOND or NONE. */
	static ItemFireBurn.Kind kind(ItemStack stack, ResourceLocation id) {
		Item item = stack.getItem();
		if (!(item instanceof TieredItem tiered) || !(item instanceof DiggerItem || item instanceof SwordItem)) return ItemFireBurn.Kind.NONE;
		if (item.isFireResistant()) return ItemFireBurn.Kind.NONE;
		Tier tier = tiered.getTier();
		if (tier.getLevel() >= 4) return ItemFireBurn.Kind.NONE;
		if (ItemFireBurn.IdList.of(AtmosphereConfig.ITEM_PHYSICS.salvageExempt.get()).matches(stack, id)) return ItemFireBurn.Kind.NONE;
		if (tier == Tiers.DIAMOND || repairTests(tier, Items.DIAMOND)) return ItemFireBurn.Kind.TOOL_DIAMOND;
		if (tier == Tiers.WOOD || repairTests(tier, Items.OAK_PLANKS)) return ItemFireBurn.Kind.TOOL_WOOD;
		return ItemFireBurn.Kind.TOOL_SALVAGE;
	}

	private static boolean repairTests(Tier tier, Item item) {
		try {
			Ingredient repair = tier.getRepairIngredient();
			return repair != null && !repair.isEmpty() && repair.test(new ItemStack(item));
		} catch (Throwable t) {
			return false;   // a tier whose repair ingredient reads tags before they are bound
		}
	}

	/** Material, nuggets and the ash roll for a stack of tools ({@code ash}: the 10% ash of a fire salvage). */
	static List<ItemStack> salvage(ItemEntity entity, ItemStack stack, RandomSource rng, boolean ash) {
		List<ItemStack> out = new ArrayList<>();
		Object[] mat = material(entity.level, stack.getItem());
		Item material = (Item) mat[0];
		int units = (Integer) mat[1];
		Item nugget = material == null ? null : nugget(material);
		int materials = 0, nuggets = 0, ashes = 0;
		for (int n = 0; n < stack.getCount(); n++) {
			int[] got = BurnMath.salvage(units, stack.getDamageValue(), stack.getMaxDamage(), (lo, hi) -> lo + rng.nextInt(hi - lo + 1));
			materials += got[0];
			if (nugget != null) nuggets += got[1];
			if (ash && rng.nextDouble() < AtmosphereConfig.ITEM_PHYSICS.salvageAshChance.get()) ashes++;
		}
		if (material != null && materials > 0) out.add(new ItemStack(material, materials));
		if (nugget != null && nuggets > 0) out.add(new ItemStack(nugget, nuggets));
		if (ashes > 0) out.add(ItemFireBurn.stackOf("supplementaries:ash", ashes));
		return out;
	}

	/** JEI (BurnRows): the fire transform kind of a tool, and its material {item or null, units} and nugget. */
	public static ItemFireBurn.Kind kindOf(ItemStack stack) {
		return kind(stack, ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}

	public static Object[] materialOf(Level level, Item tool) {
		return material(level, tool);
	}

	public static Item nuggetOf(Item material) {
		return material == null ? null : nugget(material);
	}

	/** {material item or null, unit count}: from the crafting recipe, else the tier's repair item and the class count. */
	private static Object[] material(Level level, Item tool) {
		RecipeManager rm = level.getRecipeManager();
		synchronized (MATERIAL) {
			if (rm != materialFor) {
				MATERIAL.clear();
				materialFor = rm;
			}
			Object[] cached = MATERIAL.get(tool);
			if (cached != null) return cached;
			Object[] found = fromRecipe(rm, tool);
			if (found == null) found = fallback(tool);
			Tier tier = ((TieredItem) tool).getTier();
			if (tier == Tiers.STONE) found[0] = Items.COBBLESTONE;   // stone tools give cobblestone (R28)
			MATERIAL.put(tool, found);
			return found;
		}
	}

	private static Object[] fromRecipe(RecipeManager rm, Item tool) {
		ItemStack stick = new ItemStack(Items.STICK);
		for (Recipe<?> recipe : rm.getAllRecipesFor(RecipeType.CRAFTING)) {
			ItemStack result = recipe.getResultItem();
			if (result.isEmpty() || result.getItem() != tool) continue;
			Map<Item, Integer> counts = new LinkedHashMap<>();
			for (Ingredient ing : recipe.getIngredients()) {
				if (ing.isEmpty() || ing.test(stick)) continue;
				ItemStack[] items = ing.getItems();
				if (items.length == 0) continue;
				counts.merge(items[0].getItem(), 1, Integer::sum);
			}
			Item best = null;
			int most = 0;
			for (Map.Entry<Item, Integer> e : counts.entrySet()) {
				if (e.getValue() > most) {
					best = e.getKey();
					most = e.getValue();
				}
			}
			if (best != null) return new Object[] { best, most };
		}
		return null;
	}

	private static Object[] fallback(Item tool) {
		Item material = null;
		try {
			ItemStack[] repair = ((TieredItem) tool).getTier().getRepairIngredient().getItems();
			if (repair.length > 0) material = repair[0].getItem();
		} catch (Throwable ignored) {
			// no usable repair ingredient
		}
		String path = String.valueOf(ForgeRegistries.ITEMS.getKey(tool));
		int units = path.endsWith("pickaxe") || path.endsWith("_axe") ? 3 : path.endsWith("sword") || path.endsWith("hoe") ? 2 : 1;
		return new Object[] { material, units };
	}

	/** The nugget of a material: forge:nuggets/X for its forge:ingots/X or forge:gems/X tag, or null. */
	private static Item nugget(Item material) {
		ResourceLocation matId = ForgeRegistries.ITEMS.getKey(material);
		for (TagKey<Item> tag : material.builtInRegistryHolder().tags().toList()) {
			ResourceLocation t = tag.location();
			if (!t.getNamespace().equals("forge")) continue;
			String p = t.getPath();
			String metal = p.startsWith("ingots/") ? p.substring(7) : p.startsWith("gems/") ? p.substring(5) : null;
			if (metal == null || metal.isEmpty()) continue;
			TagKey<Item> nuggets = TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("forge", "nuggets/" + metal));
			Item first = null;
			for (var holder : Registry.ITEM.getTagOrEmpty(nuggets)) {
				Item n = holder.value();
				ResourceLocation nid = ForgeRegistries.ITEMS.getKey(n);
				if (nid != null && matId != null && nid.getNamespace().equals(matId.getNamespace())) return n;
				if (first == null) first = n;
			}
			if (first != null) return first;
		}
		return null;
	}
}
