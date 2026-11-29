// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Plantable item tooltip line, one per item, from the family tags built in
 * {@code kubejs/server_scripts/tags/plantabletags.js} (feature_writeup/plantable.md). Moved from
 * {@code kubejs/client_scripts/plantable_tooltip.js} (plan_load_tick_perf.md Phase 2, row P4); same lines, same order,
 * dark green. The first matching family wins, and only items in {@code #creativecommon:plantable} get a line.
 *
 * <p>Tag ids are the values of the {@code global.item} keys {@code t_plantable} and {@code t_plantable_*}
 * (Creative Common's {@code _lib/item_dict.js}); keep both in step. Tags sync from the server on join, so the check
 * runs per tooltip.
 */
final class PlantableTooltip {
	private static final TagKey<Item> ANY = tag("plantable");
	private static final List<TagKey<Item>> TAGS = List.of(
		tag("plantable/seed"), tag("plantable/crop"), tag("plantable/sapling"), tag("plantable/fungi_sapling"),
		tag("plantable/water"), tag("plantable/vine"), tag("plantable/vertical"));
	private static final String[] LINES = {
		"Seed Item", "Plantable Crop", "Sapling", "Fungi Sapling", "Water Plant", "Vine", "Vertical Crop",
	};

	private PlantableTooltip() {}

	private static TagKey<Item> tag(String path) {
		return TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativecommon", path));
	}

	static void tooltip(ItemStack stack, boolean advanced, List<Component> lines) {
		if (!stack.is(ANY)) return;
		for (int n = 0; n < TAGS.size(); n++) {
			if (stack.is(TAGS.get(n))) {
				lines.add(Component.literal(LINES[n]).withStyle(ChatFormatting.DARK_GREEN));
				return;
			}
		}
	}
}
