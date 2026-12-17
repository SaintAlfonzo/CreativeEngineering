// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.Map;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * {@code creativeengineering:item_copying} (mod-integration #220): one written item and one or more blank ones of the same
 * item, in any order, give that many plus one written ones, without enchantments. After Create 6's ItemCopyingRecipe (MIT,
 * The Create Team), with the table {@link #WRITTEN} in place of its item interface.
 */
public class ItemCopyingRecipe extends CustomRecipe {
	/** Item -> the key its data holds once something is written on it. */
	private static final Map<ResourceLocation, String> WRITTEN = Map.of(
			new ResourceLocation("create", "clipboard"), "Pages",
			new ResourceLocation("create", "filter"), "Items",
			new ResourceLocation("create", "attribute_filter"), "MatchedAttributes",
			new ResourceLocation("create", "schedule"), "Schedule");

	public ItemCopyingRecipe(ResourceLocation id) {
		super(id);
	}

	@Override
	public boolean matches(CraftingContainer grid, Level level) {
		return Create6Config.ITEM_COPYING.get() && !copies(grid).isEmpty();
	}

	@Override
	public ItemStack assemble(CraftingContainer grid) {
		return copies(grid);
	}

	/** The result of the grid, empty when it is not one written item and blank ones of its kind. */
	private static ItemStack copies(CraftingContainer grid) {
		Item item = null;
		String key = null;
		ItemStack written = ItemStack.EMPTY;
		int count = 0;
		for (int slot = 0; slot < grid.getContainerSize(); slot++) {
			ItemStack stack = grid.getItem(slot);
			if (stack.isEmpty()) continue;
			if (item == null) {
				item = stack.getItem();
				key = key(item);
				if (key == null) return ItemStack.EMPTY;
			}
			if (!stack.is(item)) return ItemStack.EMPTY;
			count++;
			if (stack.getTag() == null || !stack.getTag().contains(key)) continue;
			if (!written.isEmpty()) return ItemStack.EMPTY;
			written = stack;
		}
		if (written.isEmpty() || count < 2) return ItemStack.EMPTY;
		ItemStack out = written.copy();
		out.setCount(count);
		out.removeTagKey("Enchantments");
		out.removeTagKey("StoredEnchantments");
		return out;
	}

	@Nullable
	private static String key(Item item) {
		return WRITTEN.get(ForgeRegistries.ITEMS.getKey(item));
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return Create6Parts.ITEM_COPYING.get();
	}
}
