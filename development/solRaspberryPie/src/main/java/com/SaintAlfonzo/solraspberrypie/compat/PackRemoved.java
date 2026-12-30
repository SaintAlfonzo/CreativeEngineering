// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.compat;

import dev.latvian.mods.kubejs.BuiltinKubeJSPlugin;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * Items a modpack took out of play: the KubeJS startup list {@code global.removedItems} (item ids), the one its client
 * script hides in JEI (Creative Common starts it; packs without KubeJS or without the list have none). The Food Dictionary
 * leaves such foods out of its lists and its counts, eaten ones too (food-tuning #91, mixins CarrotFoodItemsMixin,
 * CarrotStatListMixin, CarrotProgressGraphMixin). Display only: Carrot's saved list, hearts and milestones keep them.
 */
public final class PackRemoved {
	private static final String LIST = "removedItems";

	public static Set<String> ids() {
		return ModList.get().isLoaded("kubejs") ? toIds(Kube.list()) : Set.of();
	}

	/** A script array is a Java list of strings, or of script strings. */
	public static Set<String> toIds(Object list) {
		if (!(list instanceof Iterable<?> values)) return Set.of();
		Set<String> out = new HashSet<>();
		for (Object value : values) if (value != null) out.add(String.valueOf(value));
		return out;
	}

	/** Takes the removed foods out of {@code foods}. */
	public static void leaveOut(Collection<Item> foods) {
		leaveOut(foods, ids());
	}

	public static void leaveOut(Collection<Item> foods, Set<String> removed) {
		if (removed.isEmpty()) return;
		foods.removeIf(food -> {
			ResourceLocation id = ForgeRegistries.ITEMS.getKey(food);
			return id != null && removed.contains(id.toString());
		});
	}

	/** Touched only with KubeJS loaded. */
	private static final class Kube {
		static Object list() {
			return BuiltinKubeJSPlugin.GLOBAL.get(LIST);
		}
	}

	private PackRemoved() {}
}
