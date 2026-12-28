// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads tip files into one tip list (feature_writeup/loading_tips.md 2), for the loading screens ({@link LoadingTips})
 * and for chat ({@link ChatTips}). The format grew from Loading Screen Tips by UltrusBot (MIT):
 * <pre>{"override": false, "priority": 0, "replace": false, "weight": 1, "remove": ["ns:id"],
 *  "tips": [{"id": "ns:slug", "text": "text or lang key"}, "a plain string"]}</pre>
 * Files are applied in ascending {@code priority}, then by file id. Tips are kept in an ordered id -> tip map.
 * A file with {@code "override": true} replaces same-id tips in place, adds new ids at the end and drops the ids in
 * its {@code remove} list; any other file never replaces (a repeated id keeps the first tip and logs a clash). A
 * plain-string tip gets a generated id from its file and text. {@code "replace": true} drops every tip read before
 * the file. The optional fields of a tip object:
 * <ul>
 * <li>{@code "weight": 3} comes three times as often (0 to {@value #MAX_WEIGHT}; the file's own {@code weight} is the default)</li>
 * <li>{@code "admin": true} only for operators</li>
 * <li>{@code "config": "file:key.path"} (or a list) hidden while that switch is false or 0; the file without .toml</li>
 * <li>{@code "dimension": "minecraft:the_nether"} only once the player has been there</li>
 * <li>{@code "values": {"rate": "file:key.path"}} puts a config value in place of {@code {rate}} in the text;
 * {@code "fallback"} is the text when it cannot be read</li>
 * </ul>
 * {@code {key:key.sneak}} in a text shows the key bound to that action ({@link TipText}).
 */
public final class TipFiles {
	private static final Logger LOGGER = LogUtils.getLogger();
	static final int MAX_WEIGHT = 100;

	/** The tips and what the log line says about them. */
	public record Result(List<Tip> tips, int files, int replaced, int removed, int clashes, int unmatched, int skipped) {
		@Override
		public String toString() {
			return String.format("%d tips from %d files (%d replaced, %d removed, %d id clashes, %d unmatched ids)",
					tips.size(), files, replaced, removed, clashes, unmatched) + (skipped == 0 ? "" : ", " + skipped + " skipped");
		}
	}

	private record TipFile(ResourceLocation id, int priority, JsonObject json) {}

	private TipFiles() {}

	public static Result read(Map<ResourceLocation, JsonElement> files) {
		int replaced = 0, removed = 0, clashes = 0, unmatched = 0, skipped = 0;
		List<TipFile> sorted = new ArrayList<>();
		for (Map.Entry<ResourceLocation, JsonElement> e : files.entrySet()) {
			try {
				JsonObject o = GsonHelper.convertToJsonObject(e.getValue(), "loading tips");
				sorted.add(new TipFile(e.getKey(), GsonHelper.getAsInt(o, "priority", 0), o));
			} catch (RuntimeException ex) {
				skipped++;
				LOGGER.warn("Loading tips: skipped {}: {}", e.getKey(), ex.getMessage());
			}
		}
		sorted.sort(Comparator.comparingInt(TipFile::priority).thenComparing(TipFile::id));

		Map<String, Tip> out = new LinkedHashMap<>();
		for (TipFile f : sorted) {
			try {
				JsonObject o = f.json();
				if (GsonHelper.getAsBoolean(o, "replace", false)) out.clear();
				boolean override = GsonHelper.getAsBoolean(o, "override", false);
				int weight = weight(o, 1);
				if (override && o.has("remove")) {
					for (JsonElement r : GsonHelper.getAsJsonArray(o, "remove")) {
						String id = GsonHelper.convertToString(r, "remove id");
						if (out.remove(id) != null) removed++;
						else {
							unmatched++;
							LOGGER.warn("Loading tips: {} removes {}, which no earlier file has", f.id(), id);
						}
					}
				}
				// A remove-only override has no tips list.
				for (JsonElement t : GsonHelper.getAsJsonArray(o, "tips", new JsonArray())) {
					Tip tip;
					try {
						tip = tip(f.id(), t, weight);
					} catch (RuntimeException ex) {
						skipped++;
						LOGGER.warn("Loading tips: {} skipped {}: {}", f.id(), t, ex.getMessage());
						continue;
					}
					if (tip.text().isEmpty()) continue;
					if (!out.containsKey(tip.id())) {
						// An override naming another pack's id that nothing defines is a typo or an upstream change.
						if (override && !tip.id().startsWith(f.id().getNamespace() + ":")) {
							unmatched++;
							LOGGER.warn("Loading tips: {} overrides {}, which no earlier file has", f.id(), tip.id());
						}
						out.put(tip.id(), tip);
					} else if (override) {
						out.put(tip.id(), tip);
						replaced++;
					} else {
						clashes++;
						LOGGER.warn("Loading tips: {} repeats id {} without override; the first tip stays", f.id(), tip.id());
					}
				}
			} catch (RuntimeException ex) {
				skipped++;
				LOGGER.warn("Loading tips: skipped {}: {}", f.id(), ex.getMessage());
			}
		}
		return new Result(List.copyOf(out.values()), files.size(), replaced, removed, clashes, unmatched, skipped);
	}

	private static Tip tip(ResourceLocation file, JsonElement t, int weight) {
		if (!t.isJsonObject()) {
			String text = GsonHelper.convertToString(t, "tip").strip();
			return new Tip(file + "/" + text, text, weight, false, List.of(), null, Map.of(), null);
		}
		JsonObject o = t.getAsJsonObject();
		List<String> config = new ArrayList<>();
		if (GsonHelper.isArrayNode(o, "config")) {
			for (JsonElement c : o.getAsJsonArray("config")) config.add(configKey(GsonHelper.convertToString(c, "config")));
		} else if (o.has("config")) {
			config.add(configKey(GsonHelper.getAsString(o, "config")));
		}
		Map<String, String> values = new LinkedHashMap<>();
		for (Map.Entry<String, JsonElement> v : GsonHelper.getAsJsonObject(o, "values", new JsonObject()).entrySet()) {
			values.put(v.getKey(), configKey(GsonHelper.convertToString(v.getValue(), v.getKey())));
		}
		return new Tip(GsonHelper.getAsString(o, "id"), GsonHelper.getAsString(o, "text").strip(), weight(o, weight),
				GsonHelper.getAsBoolean(o, "admin", false), List.copyOf(config), GsonHelper.getAsString(o, "dimension", null),
				values, GsonHelper.getAsString(o, "fallback", null));
	}

	private static int weight(JsonObject o, int fallback) {
		int weight = GsonHelper.getAsInt(o, "weight", fallback);
		return Math.max(0, Math.min(MAX_WEIGHT, weight));
	}

	private static String configKey(String key) {
		int colon = key.indexOf(':');
		if (colon <= 0 || colon == key.length() - 1) throw new IllegalArgumentException("'" + key + "' is not file:key.path");
		return key;
	}
}
