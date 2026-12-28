// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One switch per mixin, default on, in the {@code [mixins]} table of creativeframes-common.toml. Read twice:
 * {@link FramesMixinPlugin} parses the file as text at mixin time (before Forge loads any config) and skips a mixin whose
 * key is false, {@link FramesConfig} declares the same keys so Forge writes them with their comments. With a switch off the
 * other mod behaves as it does alone. A change applies on the next game start. Plain Java only: the plugin loads this class
 * before the game does.
 */
public final class FramesSwitches {

	/** What a mixin needs and does: the mods that must be loaded in their tested range, and the comment of its key. */
	public record Row(List<String> mods, String comment) {}

	/** Mixin simple name -> row; the order is the file's order. */
	public static final Map<String, Row> MIXINS = new LinkedHashMap<>();

	static {
		put("TemplateOldFramesMixin", "Old framed blocks in structures and schematics convert as they are read.", "framedblocks", "copycats", "create");
		put("ContraptionOldFramesMixin", "Old framed blocks on moving contraptions convert as they are read.", "framedblocks", "copycats", "create");
	}

	private FramesSwitches() {}

	private static void put(String mixin, String comment, String... mods) {
		MIXINS.put(mixin, new Row(List.of(mods), comment));
	}

	/** The toml key of a mixin: its simple name without {@code Mixin}, first letter lower case. */
	public static String key(String mixin) {
		String base = mixin.endsWith("Mixin") ? mixin.substring(0, mixin.length() - 5) : mixin;
		return Character.toLowerCase(base.charAt(0)) + base.substring(1);
	}

	/** The mixins whose key is {@code false} in {@code file}; empty when the file or the table is missing. */
	public static Set<String> off(Path file) {
		try {
			return Files.isRegularFile(file) ? off(Files.readAllLines(file, StandardCharsets.UTF_8), MIXINS.keySet()) : Set.of();
		} catch (IOException e) {
			return Set.of();
		}
	}

	/** The names in {@code mixins} whose key is {@code false} in the {@code [mixins]} table of these toml lines. */
	public static Set<String> off(List<String> lines, Set<String> mixins) {
		Map<String, String> byKey = new LinkedHashMap<>();
		mixins.forEach(m -> byKey.put(key(m), m));
		Set<String> off = new HashSet<>();
		boolean in = false;
		for (String raw : lines) {
			String line = raw.strip();
			if (line.startsWith("[")) {
				in = line.equals("[mixins]");
				continue;
			}
			int eq = line.indexOf('=');
			if (!in || eq < 0 || line.startsWith("#")) continue;
			String value = line.substring(eq + 1).strip();
			int hash = value.indexOf('#');
			if (hash >= 0) value = value.substring(0, hash).strip();
			String mixin = byKey.get(line.substring(0, eq).strip());
			if (mixin != null && value.equals("false")) off.add(mixin);
		}
		return off;
	}
}
