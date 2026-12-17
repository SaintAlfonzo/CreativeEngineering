// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Dramatic Doors writes the recipes of its short and tall doors for other mods in code: two static lists that its mixin
 * puts into the recipe map on every data load, after the data packs, so no pack file can replace them. It never checks that
 * the door it starts from exists, and each recipe of an absent door fails to parse at every load.
 *
 * Once, when all mods have loaded: a recipe whose door is absent leaves the lists. A short door whose tall sister names a
 * door that exists takes that one instead (Quark's blossom door: the short recipe names quark:mystical_oak_door,
 * the tall one quark:blossom_door).
 */
public final class DoorRecipes {

	private static final String LISTS = "com.fizzware.dramaticdoors.forge.compat.DDCompatRecipe";

	private DoorRecipes() {}

	public static void onLoadComplete(FMLLoadCompleteEvent event) {
		event.enqueueWork(DoorRecipes::clean);
	}

	private static void clean() {
		try {
			Class<?> holder = Class.forName(LISTS);
			List<JsonObject> tall = list(holder, "TALL_DOOR_RECIPES");
			List<JsonObject> shortDoors = list(holder, "SHORT_DOOR_RECIPES");
			Map<String, String> tallDoors = new HashMap<>();
			for (JsonObject recipe : tall) tallDoors.put(suffix(result(recipe), "tall_"), door(recipe));

			// counted by id: the mod fills its lists once per registry, so they hold each recipe several times
			Set<String> repaired = new TreeSet<>();
			for (JsonObject recipe : shortDoors) {
				String sister = tallDoors.get(suffix(result(recipe), "short_"));
				if (absent(door(recipe)) && sister != null && !absent(sister)) {
					recipe.getAsJsonObject("ingredient").addProperty("item", sister);
					repaired.add(result(recipe));
				}
			}
			Set<String> dropped = new TreeSet<>();
			for (List<JsonObject> recipes : List.of(tall, shortDoors)) {
				recipes.removeIf(recipe -> absent(door(recipe)) && (dropped.add(result(recipe)) || true));
			}
			CreativeCompat.LOGGER.info("[creativecompat/doors] Dramatic Doors: {} recipe(s) of absent doors dropped, repaired: {}",
					dropped.size(), repaired);
		} catch (ReflectiveOperationException | RuntimeException e) {
			CreativeCompat.LOGGER.warn("[creativecompat/doors] Dramatic Doors' recipe lists are not as expected, left alone", e);
		}
	}

	@SuppressWarnings("unchecked")
	private static List<JsonObject> list(Class<?> holder, String name) throws ReflectiveOperationException {
		return (List<JsonObject>) holder.getField(name).get(null);
	}

	/** The door a recipe starts from: the stonecutting ingredient, or the one key of the tall door's pattern. */
	private static String door(JsonObject recipe) {
		JsonObject ingredient = recipe.has("ingredient") ? recipe.getAsJsonObject("ingredient")
				: recipe.getAsJsonObject("key").getAsJsonObject("#");
		JsonElement item = ingredient.get("item");
		// not an item ingredient: nothing to check
		return item == null ? null : item.getAsString();
	}

	private static String result(JsonObject recipe) {
		JsonElement result = recipe.get("result");
		return result.isJsonObject() ? result.getAsJsonObject().get("item").getAsString() : result.getAsString();
	}

	/** "dramaticdoors:short_oak_door" -> "oak_door"; another shape stays whole and meets no sister. */
	private static String suffix(String id, String size) {
		String path = id.substring(id.indexOf(':') + 1);
		return path.startsWith(size) ? path.substring(size.length()) : id;
	}

	private static boolean absent(String id) {
		if (id == null) return false;
		ResourceLocation at = ResourceLocation.tryParse(id);
		return at == null || !ForgeRegistries.ITEMS.containsKey(at);
	}
}
