// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.items;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Items Creative Flesh hides from the creative tabs and the creative search (plan_creative_flesh.md D3): the merged
 * Flesh Bits and Sinew (R21, R23) and Alex's Mobs' Elastic Tendon (R4, R59). They stay registered, so saves keep them.
 * The JEI hide and the tag strip are the pack's removed-item route ({@code kubejs_startup/creativeflesh/flesh_items.js}).
 */
public final class HiddenItems {

	public static final List<ResourceLocation> IDS = List.of(new ResourceLocation("biomancy", "flesh_bits"),
			new ResourceLocation("biomancy", "mob_sinew"), new ResourceLocation("alexsmobs", "elastic_tendon"));

	private static volatile Set<Item> items;

	private HiddenItems() {
	}

	public static boolean hidden(Item item) {
		Set<Item> set = items;
		if (set == null) {
			set = Collections.newSetFromMap(new IdentityHashMap<>());
			for (ResourceLocation id : IDS) {
				if (ForgeRegistries.ITEMS.containsKey(id)) set.add(ForgeRegistries.ITEMS.getValue(id));
			}
			// Kept once every id of a loaded mod is found; asked during registration it answers from a partial set.
			long expected = IDS.stream().filter(id -> ModList.get() != null && ModList.get().isLoaded(id.getNamespace())).count();
			if (set.size() >= expected) items = set;
		}
		return set.contains(item);
	}
}
