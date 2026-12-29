// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat.art;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Wood textures made on the client from the installed mods' own art (plan_wood_kitchen.md): Quark's Blossom and Ancient sets
 * in their new colors, the racks and fruit baskets of every wood, and the kitchen blocks, ladder and bookshelf of
 * Vinery's cherry. The same recipes as texturetools/specs/wood_kit_kitchen.json, checked pixel for pixel by
 * {@code tools/test_wood_art.sh}. Plain data and java.awt, no Minecraft classes; every method returns file path -> PNG.
 */
public final class WoodArt {

	/** The resource pack of {@link #quarkSets}. */
	public static final String PACK = "creativedelight_wood_art";
	/** The resource pack of {@link CropArt}, placed the same way. */
	public static final String CROP_PACK = "creativedelight_crop_art";

	private static final String BLOSSOM_PLANKS = "quark:block/blossom_planks", ANCIENT_PLANKS = "quark:block/ancient_planks";

	/** The pixels of a set's texture that stay as drawn. */
	private interface Keep {
		boolean kept(BufferedImage image, int x, int y);
	}

	private static final Keep NOTHING = (image, x, y) -> false;
	private static final Keep BARK_RING = (image, x, y) -> x == 0 || y == 0 || x == image.getWidth() - 1 || y == image.getHeight() - 1;
	private static final Keep SIGN_POST = rows(11, 15), PLACED_SIGN_POST = rows(16, 31), BOAT_CHEST = rows(59, 127);
	private static final Keep BOOKS = (image, x, y) -> x >= 1 && x <= 14 && (y >= 2 && y <= 6 || y >= 9 && y <= 14)
			&& WoodRules.hsv(image.getRGB(x, y))[2] > 0.45;

	private static Keep rows(int from, int to) {
		return (image, x, y) -> y >= from && y <= to;
	}

	/** Texture of a Quark wood set ({@code %} = the wood) -> what stays as drawn. */
	private static final Map<String, Keep> SET = new LinkedHashMap<>();
	/** The chests with a frame or mark drawn over the wood: in the Ancient set every color the plain chest lacks stays. */
	private static final List<String> MARKED_CHESTS = List.of("trap", "trap_left", "trap_right", "lootr_normal", "lootr_trap", "lootr_opened", "lootr_trap_opened");

	static {
		SET.put("block/%_planks", NOTHING);
		SET.put("block/stripped_%_log", NOTHING);
		SET.put("block/stripped_%_log_top", NOTHING);
		SET.put("block/%_log_top", BARK_RING);
		SET.put("block/%_door_top", NOTHING);
		SET.put("block/%_door_bottom", NOTHING);
		SET.put("item/%_door", NOTHING);
		SET.put("block/%_trapdoor", NOTHING);
		SET.put("block/%_ladder", NOTHING);
		SET.put("block/%_bookshelf", BOOKS);
		SET.put("item/%_sign", SIGN_POST);
		SET.put("entity/signs/%", PLACED_SIGN_POST);
		SET.put("item/%_boat", NOTHING);
		SET.put("item/%_chest_boat", NOTHING);
		SET.put("model/entity/boat/%", NOTHING);
		SET.put("model/entity/chest_boat/%", BOAT_CHEST);
		for (String chest : List.of("normal", "left", "right")) SET.put("model/chest/%/" + chest, NOTHING);
		for (String chest : MARKED_CHESTS) SET.put("model/chest/%/" + chest, NOTHING);
	}

	private final Function<String, byte[]> source;
	private final List<String> missing;
	private final Map<String, BufferedImage> planks = new HashMap<>();

	/**
	 * @param source  a file ({@code assets/<namespace>/...}) as its own mod ships it, or null
	 * @param missing takes the textures that were not found
	 */
	public WoodArt(Function<String, byte[]> source, List<String> missing) {
		this.source = source;
		this.missing = missing;
	}

	/** The selected packs, lowest first, with ours moved right above the mods' own files; a list without them as it is. */
	public static <P> List<P> place(List<P> packs, Function<P, String> id) {
		return place(place(packs, id, CROP_PACK), id, PACK);
	}

	private static <P> List<P> place(List<P> packs, Function<P, String> id, String ours) {
		List<String> ids = packs.stream().map(id).toList();
		int art = ids.indexOf(ours), mods = ids.indexOf("mod_resources");
		if (art < 0 || mods < 0 || art == mods + 1) return packs;
		List<P> out = new ArrayList<>(packs);
		P pack = out.remove(art);
		out.add(art < mods ? mods : mods + 1, pack);
		return List.copyOf(out);
	}

	/** Quark's Blossom and Ancient textures in their new colors, under Quark's own paths. */
	public Map<String, byte[]> quarkSets() throws IOException {
		Map<String, byte[]> out = new LinkedHashMap<>();
		BufferedImage blossom = image(BLOSSOM_PLANKS), ancient = image(ANCIENT_PLANKS);
		if (blossom == null || ancient == null) return out;
		set(out, "blossom", WoodRules.blossom(blossom, ancient));
		set(out, "ancient", WoodRules.ancient());
		return out;
	}

	private void set(Map<String, byte[]> out, String wood, WoodRules.Rule rule) throws IOException {
		BufferedImage plainChest = wood.equals("ancient") ? image("quark:model/chest/ancient/normal") : null;
		for (Map.Entry<String, Keep> e : SET.entrySet()) {
			String id = "quark:" + e.getKey().replace("%", wood);
			BufferedImage image = image(id);
			if (image == null) continue;
			boolean marked = plainChest != null && MARKED_CHESTS.contains(e.getKey().substring(e.getKey().lastIndexOf('/') + 1));
			List<Integer> chestColors = marked ? Recolour.palette(plainChest) : null;
			Keep keep = marked ? (i, x, y) -> !chestColors.contains(i.getRGB(x, y)) : e.getValue();
			out.put(ArtRecipes.file(id), Recolour.png(rule.apply(image, mask(image, keep))));
		}
	}

	/** Spice rack, tool rack and fruit basket of every wood of {@link ArtRecipes#PLANKS}. */
	public Map<String, byte[]> racks() throws IOException {
		Map<String, byte[]> out = new LinkedHashMap<>();
		BufferedImage spice = image(ArtRecipes.CFB_SPICE_RACK), tool = image(ArtRecipes.CFB_TOOL_RACK);
		for (Map.Entry<String, String> e : ArtRecipes.PLANKS.entrySet()) {
			String wood = e.getKey();
			BufferedImage planks = planks(e.getValue());
			if (planks == null) continue;
			out.put(ArtRecipes.file(ArtRecipes.fruitBasket(wood)), Recolour.png(planks));
			if (spice != null) out.put(ArtRecipes.file(ArtRecipes.rack(wood, "spice_rack")), swap(spice, planks));
			if (tool != null) {
				BufferedImage rack = Recolour.paletteSwap(tool, Recolour.palette(planks), null);
				for (int[] hook : ArtRecipes.TOOL_RACK_HOOKS) rack.setRGB(hook[0], hook[1], tool.getRGB(hook[0], hook[1]));
				out.put(ArtRecipes.file(ArtRecipes.rack(wood, "tool_rack")), Recolour.png(rack));
			}
		}
		return out;
	}

	/** Cherry's composter, cutting board, tray, ladder and bookshelf. The other woods' ship in the jars; Vinery's art may not. */
	public Map<String, byte[]> cherry() throws IOException {
		Map<String, byte[]> out = new LinkedHashMap<>();
		BufferedImage planks = planks(ArtRecipes.CHERRY_PLANKS);
		if (planks == null) return out;
		for (Map.Entry<String, String> e : ArtRecipes.CHERRY_KITCHEN.entrySet()) {
			BufferedImage shape = image(e.getValue());
			if (shape != null) out.put(ArtRecipes.file(e.getKey()), swap(shape, planks));
		}
		WoodRules.Rule rule = WoodRules.cherryFromBlossom(planks);
		for (Map.Entry<String, String> e : ArtRecipes.CHERRY_FROM_BLOSSOM.entrySet()) {
			BufferedImage shape = image(e.getValue());
			if (shape != null)
				out.put(ArtRecipes.file(e.getKey()), Recolour.png(rule.apply(shape, mask(shape, e.getValue().endsWith("_bookshelf") ? BOOKS : NOTHING))));
		}
		return out;
	}

	private static byte[] swap(BufferedImage shape, BufferedImage planks) throws IOException {
		return Recolour.png(Recolour.paletteSwap(shape, Recolour.palette(planks), null));
	}

	private static boolean[][] mask(BufferedImage image, Keep keep) {
		boolean[][] mask = new boolean[image.getHeight()][image.getWidth()];
		for (int y = 0; y < image.getHeight(); y++)
			for (int x = 0; x < image.getWidth(); x++) mask[y][x] = keep.kept(image, x, y);
		return mask;
	}

	/** A wood's planks as the game shows them: Blossom and Ancient in their new colors, oak for a wood whose mod is missing. */
	private BufferedImage planks(String id) {
		return planks.computeIfAbsent(id, k -> {
			BufferedImage image = image(id);
			if (image == null) return image(ArtRecipes.FALLBACK_PLANKS);
			if (id.equals(ANCIENT_PLANKS)) return WoodRules.ancient().apply(image, null);
			if (!id.equals(BLOSSOM_PLANKS)) return image;
			BufferedImage ancient = image(ANCIENT_PLANKS);
			return ancient == null ? image : WoodRules.blossom(image, ancient).apply(image, null);
		});
	}

	private BufferedImage image(String id) {
		byte[] png = source.apply(ArtRecipes.file(id));
		try {
			if (png != null) return Recolour.read(png);
		} catch (IOException e) {
			// an unreadable file counts as missing
		}
		missing.add(id);
		return null;
	}
}
