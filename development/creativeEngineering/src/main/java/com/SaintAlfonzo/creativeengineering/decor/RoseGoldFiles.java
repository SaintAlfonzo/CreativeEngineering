// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.decor;

import com.SaintAlfonzo.creativecommon.recolor.PaletteSwap;

import javax.annotation.Nullable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The files of the rose gold blocks ({@link RoseGoldDecor}), made from Create Deco's gold ones out of the player's jar:
 * json with its gold names changed to ours, sprites in the colors of MCA Reborn's rose gold block. No Minecraft classes:
 * {@code tools/test_recolor_pack.sh} runs this on the installed jars.
 *
 * <p>Create Deco's own names always have {@code gold} in the last part of the path; what has no {@code gold} in its name
 * (the parent models, the lamp glass) stays Create Deco's.
 */
final class RoseGoldFiles {
	private static final String DECO = "createdeco", OURS = "creativeengineering";
	private static final Pattern NAME = Pattern.compile("\"" + DECO + ":([a-z0-9_/]*gold[a-z0-9_]*)\"");
	private static final String PALETTE = "assets/mca/textures/block/rose_gold_block.png";
	/** Sheets of the connected textures: code asks for them, no model does. */
	private static final List<String> CONNECTED = List.of("block/palettes/sheet_metal/gold_sheet_metal_connected",
			"block/palettes/catwalks/gold_catwalk_connected");

	@FunctionalInterface
	interface Jar {
		/** One file of an installed mod's jar, or null. */
		@Nullable
		byte[] read(String modId, String path) throws IOException;
	}

	/** The files made, and the paths that were not there. */
	record Made(Map<String, byte[]> files, List<String> missing) {}

	private RoseGoldFiles() {}

	/** {@code block/palettes/hull/gold_hull_side -> block/palettes/hull/rose_gold_hull_side}. */
	static String rename(String path) {
		int name = path.lastIndexOf('/') + 1;
		return path.substring(0, name) + path.substring(name).replace("gold", "rose_gold");
	}

	/** The gold block a block of ours is made from: {@code yellow_rose_gold_lamp -> yellow_gold_lamp}. */
	private static String goldId(String id) {
		return id.replace("rose_gold", "gold");
	}

	/** Blockstates and item models of {@code ids}, and every model and sprite they ask for. */
	static Made assets(Collection<String> ids, Jar jar) throws IOException {
		Made made = new Made(new LinkedHashMap<>(), new ArrayList<>());
		byte[] rose = jar.read("mca", PALETTE);
		if (rose == null) made.missing.add(PALETTE);
		List<Integer> palette = rose == null ? List.of() : PaletteSwap.palette(PaletteSwap.read(rose), 0);
		Deque<String> todo = new ArrayDeque<>();
		for (String id : ids) {
			todo.add("blockstates/" + goldId(id) + ".json");
			todo.add("models/item/" + goldId(id) + ".json");
		}
		for (String sheet : CONNECTED) todo.add("textures/" + sheet + ".png");
		Set<String> seen = new HashSet<>(todo);
		while (!todo.isEmpty()) {
			String file = todo.remove();
			byte[] bytes = jar.read(DECO, "assets/" + DECO + "/" + file);
			if (bytes == null) {
				made.missing.add(file);
				continue;
			}
			boolean sprite = file.endsWith(".png");
			if (sprite) {
				// without MCA Reborn's palette the sprite stays gold
				if (!palette.isEmpty()) bytes = PaletteSwap.png(PaletteSwap.swap(PaletteSwap.read(bytes), palette, 0));
			} else {
				String json = new String(bytes, StandardCharsets.UTF_8);
				for (Matcher name = NAME.matcher(json); name.find(); ) {
					String path = name.group(1);
					String next = path.startsWith("block/palettes/") ? "textures/" + path + ".png" : "models/" + path + ".json";
					if (seen.add(next)) todo.add(next);
				}
				bytes = renamed(json);
			}
			int dot = file.lastIndexOf('.');
			made.files.put("assets/" + OURS + "/" + rename(file.substring(0, dot)) + file.substring(dot), bytes);
		}
		return made;
	}

	/** The loot tables of {@code ids}. */
	static Made data(Collection<String> ids, Jar jar) throws IOException {
		Made made = new Made(new LinkedHashMap<>(), new ArrayList<>());
		for (String id : ids) {
			String file = "loot_tables/blocks/" + goldId(id) + ".json";
			byte[] bytes = jar.read(DECO, "data/" + DECO + "/" + file);
			if (bytes == null) made.missing.add(file);
			else made.files.put("data/" + OURS + "/loot_tables/blocks/" + id + ".json", renamed(new String(bytes, StandardCharsets.UTF_8)));
		}
		return made;
	}

	private static byte[] renamed(String json) {
		return NAME.matcher(json).replaceAll(name -> "\"" + OURS + ":" + rename(name.group(1)) + "\"").getBytes(StandardCharsets.UTF_8);
	}
}
