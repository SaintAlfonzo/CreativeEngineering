// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.compat;

import dev.latvian.mods.kubejs.BuiltinKubeJSPlugin;
import net.minecraft.world.item.Item;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Items a modpack took out of play: the KubeJS startup list {@code global.removedItems} (item ids), the one its client
 * script hides in JEI (Creative Common starts it; packs without KubeJS or without the list have none). The Food Dictionary
 * leaves such foods out unless the player ate them before (food-tuning #91, mixin CarrotFoodItemsMixin).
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

	/** Takes the removed foods the player never ate out of {@code foods}. */
	public static void leaveOut(List<Item> foods, Predicate<Item> eaten) {
		Set<String> removed = ids();
		if (removed.isEmpty()) return;
		foods.removeIf(food -> {
			ResourceLocation id = ForgeRegistries.ITEMS.getKey(food);
			return id != null && leftOut(id.toString(), removed, eaten.test(food));
		});
	}

	public static boolean leftOut(String id, Set<String> removed, boolean eaten) {
		return removed.contains(id) && !eaten;
	}

	/** Touched only with KubeJS loaded. */
	private static final class Kube {
		static Object list() {
			return BuiltinKubeJSPlugin.GLOBAL.get(LIST);
		}
	}

	private PackRemoved() {}
}
