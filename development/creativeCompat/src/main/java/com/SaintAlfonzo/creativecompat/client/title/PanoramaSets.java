// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client.title;

import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.random.RandomGenerator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The title panoramas found in the loaded resources, and the pick between them (interface #32). Any mod or resource pack
 * adds one as six pictures, numbered as vanilla's:
 * {@code assets/<modid>/textures/gui/title_panorama/<when>/<name>/panorama_0.png} to {@code panorama_5.png}, where
 * {@code <when>} is {@code always}, or {@code nether} or {@code end} for one shown only once the player has been in that
 * dimension on the world or server they last joined.
 */
public final class PanoramaSets {

	public static final String FOLDER = "textures/gui/title_panorama";
	private static final Pattern FILE = Pattern.compile(Pattern.quote(FOLDER) + "/(always|nether|end)/([^/]+)/panorama_([0-5])\\.png");

	/** One complete set; {@code base} is the path without {@code _0.png}. */
	public record Entry(ResourceLocation base, String when) {
		public ResourceLocation side(int n) {
			return new ResourceLocation(base.getNamespace(), base.getPath() + "_" + n + ".png");
		}
	}

	private PanoramaSets() {}

	/** The complete sets among {@code files}, in a fixed order; a set with a side missing is left out. */
	public static List<Entry> read(Collection<ResourceLocation> files) {
		Map<String, Integer> sides = new TreeMap<>();
		Map<String, Entry> entries = new TreeMap<>();
		for (ResourceLocation file : files) {
			Matcher m = FILE.matcher(file.getPath());
			if (!m.matches()) continue;
			ResourceLocation base = new ResourceLocation(file.getNamespace(), file.getPath().substring(0, file.getPath().length() - "_0.png".length()));
			sides.merge(base.toString(), 1 << Integer.parseInt(m.group(3)), (a, b) -> a | b);
			entries.put(base.toString(), new Entry(base, m.group(1)));
		}
		List<Entry> out = new ArrayList<>();
		entries.forEach((key, entry) -> {
			if (sides.get(key) == 0b111111) out.add(entry);
		});
		return out;
	}

	/**
	 * A random set of those allowed; not the one shown at the last start while there is another. Null when none is allowed.
	 *
	 * @param visited the dimensions entered on the last world or server, as {@code minecraft:the_nether}
	 * @param last    the base of the set shown at the last start, or an empty string
	 */
	public static Entry pick(List<Entry> sets, Set<String> visited, String last, RandomGenerator random) {
		List<Entry> pool = new ArrayList<>();
		for (Entry e : sets) if (allowed(e, visited)) pool.add(e);
		if (pool.size() > 1) pool.removeIf(e -> e.base().toString().equals(last));
		return pool.isEmpty() ? null : pool.get(random.nextInt(pool.size()));
	}

	private static boolean allowed(Entry e, Set<String> visited) {
		return switch (e.when()) {
			case "nether" -> visited.contains("minecraft:the_nether");
			case "end" -> visited.contains("minecraft:the_end");
			default -> true;
		};
	}
}
