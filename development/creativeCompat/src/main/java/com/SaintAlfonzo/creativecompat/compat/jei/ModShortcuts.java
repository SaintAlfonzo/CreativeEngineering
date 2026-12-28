// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Short words for JEI's {@code @mod} search ([jei] modShortcuts; {@code mixin.JeiListElementInfoMixin},
 * {@code mixin.JeiPrefixParserMixin}). A line {@code word=entry, entry} gives each item an entry matches the extra mod
 * name {@code [word]}, and a search for exactly {@code @word} asks for that name. JEI looks for the typed text anywhere
 * in a mod's name, so without the brackets {@code @ie} would also find Supplementaries.
 *
 * <p>An entry is a mod id, {@code mod:item}, both with {@code *} for any text, or {@code @word} for another line's
 * entries. No game classes, for the headless test.
 */
public final class ModShortcuts {

	private record Entry(Pattern mod, Pattern item) {}

	private final Map<String, List<Entry>> words = new LinkedHashMap<>();

	public ModShortcuts(List<? extends String> lines) {
		Map<String, String[]> raw = new LinkedHashMap<>();
		for (String line : lines) {
			if (!isLine(line)) continue;
			int eq = line.indexOf('=');
			raw.put(line.substring(0, eq).trim().toLowerCase(Locale.ROOT), line.substring(eq + 1).trim().split("\\s*,\\s*"));
		}
		for (String word : raw.keySet()) {
			List<Entry> entries = new ArrayList<>();
			collect(word, raw, entries, new HashSet<>());
			words.put(word, entries);
		}
	}

	public static boolean isLine(Object line) {
		return line instanceof String s && s.matches("\\s*[A-Za-z0-9_]+\\s*=\\s*[^=]+");
	}

	private static void collect(String word, Map<String, String[]> raw, List<Entry> out, Set<String> seen) {
		if (!seen.add(word) || !raw.containsKey(word)) return;
		for (String entry : raw.get(word)) {
			if (entry.startsWith("@")) {
				collect(entry.substring(1).toLowerCase(Locale.ROOT), raw, out, seen);
				continue;
			}
			int colon = entry.indexOf(':');
			out.add(colon < 0 ? new Entry(glob(entry), null) : new Entry(glob(entry.substring(0, colon)), glob(entry.substring(colon + 1))));
		}
	}

	private static Pattern glob(String text) {
		StringBuilder out = new StringBuilder();
		for (String part : text.split("\\*", -1)) out.append(out.length() == 0 && part.isEmpty() ? "" : Pattern.quote(part)).append(".*");
		out.setLength(out.length() - 2);
		return Pattern.compile(out.toString());
	}

	/** The extra mod names of an item. */
	public List<String> names(String namespace, String path) {
		List<String> out = new ArrayList<>();
		words.forEach((word, entries) -> {
			for (Entry e : entries) {
				if (!e.mod.matcher(namespace).matches() || e.item != null && !e.item.matcher(path).matches()) continue;
				out.add('[' + word + ']');
				break;
			}
		});
		return out;
	}

	/** What to look for in place of the text typed after {@code @}. */
	public String search(String typed) {
		String word = typed.toLowerCase(Locale.ROOT);
		return words.containsKey(word) ? '[' + word + ']' : typed;
	}

	// ---- the game's instance ----

	private static volatile List<? extends String> readFrom;
	private static volatile ModShortcuts current = new ModShortcuts(List.of());

	/** The shortcuts of the config's lines; read again when the config gives a new list. */
	public static ModShortcuts of(List<? extends String> lines) {
		if (lines != readFrom) {
			current = new ModShortcuts(lines);
			readFrom = lines;
		}
		return current;
	}
}
