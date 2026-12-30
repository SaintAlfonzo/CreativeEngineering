// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

/**
 * One tip of a tip file, with the optional fields that decide when it shows (feature_writeup/loading_tips.md 2). Plain
 * Java apart from the annotation, so tools/test_loading_tips.sh runs it.
 *
 * @param weight    how often it comes compared with a tip of weight 1; 0 = never
 * @param admin     only for operators
 * @param config    config switches ({@code file:key.path}, the file without .toml) that must all be on
 * @param dimension only after the player has been in this dimension once
 * @param values    name to config value: {@code {name}} in the text shows it
 * @param fallback  the text when one of {@code values} cannot be read
 */
public record Tip(String id, String text, int weight, boolean admin, List<String> config, @Nullable String dimension,
				  Map<String, String> values, @Nullable String fallback) {

	/** Id namespace of the upstream Loading Tips list; every other tip is the pack's own. */
	private static final String UPSTREAM = "loading_tips:";

	/** What a tip asks about its reader. */
	public interface Reader {
		/** The value at {@code file:key.path}, null when it cannot be read. */
		@Nullable
		Object config(String key);

		boolean operator();

		/** Whether the player has ever been in this dimension. */
		boolean visited(String dimension);
	}

	/** Whether the pack wrote it as its own tip (chat shows only these). */
	public boolean own() {
		return !id.startsWith(UPSTREAM);
	}

	public boolean shows(Reader reader) {
		return meantFor(reader) && switchedOn(reader) && textFor(reader) != null;
	}

	/** Hidden only because a config switch is off: the Book of Tips lists these under Disabled tips. */
	public boolean switchedOff(Reader reader) {
		return meantFor(reader) && !switchedOn(reader);
	}

	private boolean meantFor(Reader reader) {
		return (!admin || reader.operator()) && (dimension == null || reader.visited(dimension));
	}

	/** A switch that cannot be read counts as on. */
	private boolean switchedOn(Reader reader) {
		for (String key : config) {
			Object value = reader.config(key);
			if (Boolean.FALSE.equals(value) || value instanceof Number n && n.doubleValue() <= 0) return false;
		}
		return true;
	}

	/** The text with its config values filled in; null when one is unreadable and there is no fallback. */
	@Nullable
	public String textFor(Reader reader) {
		String out = text;
		for (Map.Entry<String, String> e : values.entrySet()) {
			Object value = reader.config(e.getValue());
			if (value == null) return fallback;
			out = out.replace("{" + e.getKey() + "}", format(value));
		}
		return out;
	}

	private static String format(Object value) {
		if (value instanceof Number n && !(value instanceof Integer) && !(value instanceof Long)) {
			double d = n.doubleValue();
			if (d == Math.rint(d) && Math.abs(d) < 1e15) return Long.toString((long) d);
		}
		return String.valueOf(value);
	}
}
