// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.visceralheap;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Without Creative Flesh the Heap is off (plan_creative_flesh.md A3), so its Biomes O' Plenty items leave the creative
 * tabs and the creative search (R64, 2026-11-29). They stay registered: BOP's renderers and color handlers look the
 * blocks up, and saves keep them. The JEI hide and the tag strip are the pack's removed-item route
 * ({@code kubejs_startup/creativeworldgen/visceral_heap_items.js}).
 */
public final class HeapHiddenItems {

	public static final String FLESH_MOD = "creativeflesh";

	private static volatile Boolean hide;

	private HeapHiddenItems() {
	}

	/** True for every BOP item (all of them are Heap items, HeapAllowlist) while Creative Flesh is not loaded. */
	public static boolean hidden(Item item) {
		Boolean h = hide;
		if (h == null) {
			ModList mods = ModList.get();
			if (mods == null) return false;
			hide = h = !mods.isLoaded(FLESH_MOD);
		}
		if (!h) return false;
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		return id != null && HeapAllowlist.MOD_ID.equals(id.getNamespace());
	}
}
