// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.art;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Crop looks made from the Fancy Crops resource pack: the cantaloupe stem, the ripe oats and the mini pumpkin plant
 * (plan_food_farming.md 4.17, vintage_delight.md 4.0c). The pack has no license, so nothing of it ships: textures and models
 * are built here from the player's own copy, or from vanilla's art and models without one. No Minecraft classes.
 */
public final class CropArtRecipes {

	/** The attached stem's tint in the game. */
	private static final int STEM_TINT = 0xE0C71C;
	private static final String BLOCK = "assets/minecraft/textures/block/", MODEL = "assets/minecraft/models/block/";
	private static final String FRUITS = "assets/fruitsdelight/", OATS = "assets/vintagedelight/", DELIGHTFUL = "assets/delightful/";

	private CropArtRecipes() {}

	/** Which crops are in the game. */
	public record Crops(boolean cantaloupe, boolean oats, boolean miniPumpkin) {}

	/**
	 * @param from    a file of the art the looks are made from: Fancy Crops, or vanilla
	 * @param fancy   whether {@code from} is Fancy Crops
	 * @param mods    a file of the mod whose namespace the path names
	 * @return the files of the resource pack
	 * @throws IOException a file is missing or cannot be read (another version of Fancy Crops)
	 */
	public static Map<String, byte[]> build(Crops crops, Function<String, byte[]> from, boolean fancy, Function<String, byte[]> mods)
			throws IOException {
		Map<String, byte[]> out = new HashMap<>();
		if (crops.cantaloupe()) cantaloupe(out, from, fancy);
		if (crops.oats()) oats(out, from, fancy, mods);
		if (crops.miniPumpkin()) miniPumpkin(out, from, fancy, mods);
		return out;
	}

	/** The pumpkin stem's shape in the melon stem's colors. Vanilla's stems are gray, so they take the game's stem tint. */
	private static void cantaloupe(Map<String, byte[]> out, Function<String, byte[]> from, boolean fancy) throws IOException {
		BufferedImage melon = image(from, BLOCK + "attached_melon_stem.png");
		Map<Integer, Integer> palette = fancy ? Recolour.hueShift(Recolour.counts(melon), -22) : Recolour.counts(Recolour.tint(melon, STEM_TINT));
		for (String part : List.of("", "attached_")) {
			out.put(FRUITS + "textures/block/" + part + "cantaloupe_stem.png",
					Recolour.png(Recolour.evenSwap(image(from, BLOCK + part + "pumpkin_stem.png"), palette)));
		}
		String stem = "fruitsdelight:block/cantaloupe_stem", attached = "fruitsdelight:block/attached_cantaloupe_stem";
		for (int age = 0; age < 8; age++) {
			out.put(FRUITS + "models/block/hamimelon_stem_stage" + age + ".json",
					model(from, MODEL + "stem_growth" + age + ".json", Map.of("particle", stem, "stem", stem)));
		}
		out.put(FRUITS + "models/block/attached_hamimelon_stem.json", model(from, MODEL + (fancy ? "pumpkin_stem_fruit.json" : "stem_fruit.json"),
				Map.of("particle", attached, "stem", stem, "upperstem", attached)));
	}

	/**
	 * Wheat's shape in the oat's colors. Fancy Crops' ripe wheat is two blocks tall with three looks; vanilla's fills all three.
	 * Ages 1 to 6 have vanilla's shape and ship as files.
	 */
	private static void oats(Map<String, byte[]> out, Function<String, byte[]> from, boolean fancy, Function<String, byte[]> mods)
			throws IOException {
		out.put(OATS + "textures/block/oat_stage0.png", oat(from, "0", mods, "0"));
		for (String look : List.of("7", "7a", "7b")) {
			out.put(OATS + "textures/block/oat_stage" + look + ".png", oat(from, fancy ? look : "7", mods, "7"));
		}
		out.put(OATS + "models/block/tall_oat_crop.json", fancy ? bytes(from, MODEL + "tall_wheat_crop.json")
				: "{\"parent\": \"minecraft:block/crop\"}".getBytes(StandardCharsets.UTF_8));
	}

	private static byte[] oat(Function<String, byte[]> from, String wheat, Function<String, byte[]> mods, String colors) throws IOException {
		return Recolour.png(Recolour.quantileSwap(image(from, BLOCK + "wheat_stage" + wheat + ".png"),
				image(mods, OATS + "textures/block/oat_stage" + colors + ".png")));
	}

	/** Delightful's cantaloupe plant in the pumpkin stem's colors, without the brown of the fruit's stalk. */
	private static void miniPumpkin(Map<String, byte[]> out, Function<String, byte[]> from, boolean fancy, Function<String, byte[]> mods)
			throws IOException {
		Map<Integer, Integer> palette = Recolour.counts(Recolour.tint(image(from, BLOCK + "attached_pumpkin_stem.png"), STEM_TINT));
		if (fancy) palette = Recolour.without(palette, List.of(0xC1920B, 0x926A06, 0xA07D08), 4);
		out.put(DELIGHTFUL + "textures/block/mini_pumpkin_plant.png",
				Recolour.png(Recolour.evenSwap(image(mods, DELIGHTFUL + "textures/block/cantaloupe_plant.png"), palette)));
	}

	/** A stem model with our textures, which already hold their color: without the tint. */
	private static byte[] model(Function<String, byte[]> from, String path, Map<String, String> textures) throws IOException {
		try {
			JsonObject model = JsonParser.parseString(new String(bytes(from, path), StandardCharsets.UTF_8)).getAsJsonObject();
			untint(model);
			JsonObject names = new JsonObject();
			textures.forEach(names::addProperty);
			model.add("textures", names);
			model.addProperty("render_type", "minecraft:cutout");
			return model.toString().getBytes(StandardCharsets.UTF_8);
		} catch (RuntimeException e) {
			throw new IOException(path + ": " + e);
		}
	}

	private static void untint(JsonElement json) {
		if (json.isJsonArray()) json.getAsJsonArray().forEach(CropArtRecipes::untint);
		if (!json.isJsonObject()) return;
		json.getAsJsonObject().remove("tintindex");
		json.getAsJsonObject().entrySet().forEach(e -> untint(e.getValue()));
	}

	private static BufferedImage image(Function<String, byte[]> files, String path) throws IOException {
		return Recolour.read(bytes(files, path));
	}

	private static byte[] bytes(Function<String, byte[]> files, String path) throws IOException {
		byte[] bytes = files.apply(path);
		if (bytes == null) throw new FileNotFoundException(path);
		return bytes;
	}
}
