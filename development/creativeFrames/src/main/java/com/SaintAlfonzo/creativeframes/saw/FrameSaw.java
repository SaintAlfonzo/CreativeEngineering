// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.saw;

import com.SaintAlfonzo.creativeframes.table.FrameTable;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.crafting.FramingSawRecipe;
import xfacthd.framedblocks.common.crafting.FramingSawRecipeCache;

/**
 * The Framing Saw for blocks of other mods too (plan step 4a). The recipes are in
 * kubejs/data/creativeframes/kubejs/recipes/frame_recipes.js; the mixins {@code Saw*Mixin} ask here.
 */
public final class FrameSaw {

	private static final ResourceLocation FRAMED_BLOCK = new ResourceLocation("copycats", "copycat_block");

	/** Item id -> place in the saw's list: that of JEI. */
	private static final Map<String, Integer> ORDER = new HashMap<>();
	private static final Set<String> HIDDEN = FrameTable.get().hidden();

	static {
		for (FrameTable.Row row : FrameTable.get().rows()) {
			if (row.shown()) ORDER.put(row.id(), row.order());
		}
	}

	private FrameSaw() {}

	/** On the saw's recipe serializer when {@code SawRecipeMixin} is applied. */
	public interface AnyResult {}

	/** Whether the saw takes recipes with a result outside FramedBlocks; the recipe script asks. */
	public static boolean anyResult() {
		return FBContent.recipeSerializerFramingSawRecipe.get() instanceof AnyResult;
	}

	/**
	 * The order of the saw's list. The client sends the place in the list, not the recipe, so both sides must sort alike and no
	 * two recipes may compare equal: JEI order, then item id, then recipe id.
	 */
	public static int compare(FramingSawRecipe a, FramingSawRecipe b) {
		String first = id(a), second = id(b);
		int byOrder = Integer.compare(ORDER.getOrDefault(first, Integer.MAX_VALUE), ORDER.getOrDefault(second, Integer.MAX_VALUE));
		if (byOrder != 0) return byOrder;
		int byItem = first.compareTo(second);
		return byItem != 0 ? byItem : a.getId().compareTo(b.getId());
	}

	/** The item shown as input: the Framed Block, or the old one while no recipe gives the new one a value. */
	public static Item input(Item old) {
		Item block = ForgeRegistries.ITEMS.getValue(FRAMED_BLOCK);
		return block != null && FramingSawRecipeCache.get(true).getMaterialValue(block) > 0 ? block : old;
	}

	/** The items JEI cycles through as input, without the ones that left it. */
	public static Set<Item> shownInputs(Set<Item> known) {
		Set<Item> shown = new LinkedHashSet<>();
		for (Item item : known) {
			if (!HIDDEN.contains(String.valueOf(ForgeRegistries.ITEMS.getKey(item)))) shown.add(item);
		}
		return shown;
	}

	private static String id(FramingSawRecipe recipe) {
		ItemStack result = recipe.getResultItem();
		return String.valueOf(ForgeRegistries.ITEMS.getKey(result.getItem()));
	}
}
