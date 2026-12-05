// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.Arrays;
import java.util.Comparator;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The undyed look for Moonlight color sets with no base block (ruling DF2, {@code dyeing #7}, dyeing.md 2.5).
 * Supplementaries' soap (in world: {@code SoapWashableHelper}; crafting grid: {@code SoapClearRecipe}) asks Moonlight
 * for the set's member of color null, which is the base or, when the set has none, the white member. For these sets the
 * undyed look is another block, so soap gives that instead (mixins {@code SupplementariesSoapUndyedMixin},
 * {@code SupplementariesSoapRecipeUndyedMixin}):
 * <ul>
 * <li>Create toolboxes: the brown toolbox (the crafted one); valve handles: the copper valve handle.</li>
 * <li>Create Framed stained framed and tiled glass, panes, doors, trapdoors: Create's clear twin
 *     ({@code createframed:red_stained_framed_glass} -> {@code create:framed_glass}).</li>
 * <li>Create: Dreams and Desires painted asphalt: Immersive Petroleum asphalt (the 8 + soap recipe's result).</li>
 * <li>Colored Water water cauldrons: the vanilla water cauldron.</li>
 * <li>Chalk marks: washed off (air; blocks only).</li>
 * </ul>
 * A target that is not registered (its mod absent) falls back to Supplementaries' own result.
 */
public final class UndyedLook {

	private static final String[] COLORS = Arrays.stream(new String[] { "white", "orange", "magenta", "light_blue",
			"yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black" })
			.sorted(Comparator.comparingInt(String::length).reversed()).toArray(String[]::new);

	private UndyedLook() {}

	/** The undyed id for a dyed {@code id}, or null when no rule covers it. */
	@Nullable
	static ResourceLocation undyedId(ResourceLocation id) {
		String path = id.getPath();
		switch (id.getNamespace()) {
			case "create": {
				String rest = afterColor(path);
				if ("toolbox".equals(rest)) return new ResourceLocation("create", "brown_toolbox");
				if ("valve_handle".equals(rest)) return new ResourceLocation("create", "copper_valve_handle");
				return null;
			}
			case "createframed":
				for (String c : COLORS) {
					String infix = c + "_stained_";
					int at = path.indexOf(infix);
					if (at == 0 || (at > 0 && path.charAt(at - 1) == '_')) {
						return new ResourceLocation("create", path.substring(0, at) + path.substring(at + infix.length()));
					}
				}
				return null;
			case "create_dd":
				return "asphalt_block".equals(afterColor(path)) ? new ResourceLocation("immersivepetroleum", "asphalt") : null;
			case "colored_water":
				return "water_cauldron".equals(afterColor(path)) ? new ResourceLocation("minecraft", "water_cauldron") : null;
			case "chalk":
				return "chalk_mark".equals(afterColor(path)) ? new ResourceLocation("minecraft", "air") : null;
			default:
				return null;
		}
	}

	@Nullable
	private static String afterColor(String path) {
		for (String c : COLORS) {
			if (path.startsWith(c + "_")) return path.substring(c.length() + 1);
		}
		return null;
	}

	/** The undyed block for {@code block}, or null when no rule covers it or its target is not registered. */
	@Nullable
	public static Block block(Block block) {
		ResourceLocation id = ForgeRegistries.BLOCKS.getKey(block);
		ResourceLocation to = id == null ? null : undyedId(id);
		if (to == null || !ForgeRegistries.BLOCKS.containsKey(to)) return null;
		return ForgeRegistries.BLOCKS.getValue(to);
	}

	/** The undyed item for {@code item}, or null when no rule covers it or its target is not an item. */
	@Nullable
	public static Item item(Item item) {
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		ResourceLocation to = id == null ? null : undyedId(id);
		if (to == null || !ForgeRegistries.ITEMS.containsKey(to)) return null;
		Item out = ForgeRegistries.ITEMS.getValue(to);
		return out == null || out == Items.AIR ? null : out;
	}
}
