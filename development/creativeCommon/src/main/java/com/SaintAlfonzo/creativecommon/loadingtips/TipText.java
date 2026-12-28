// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** A tip's text as a chat component, each {@code {key:<action>}} given to the caller. */
public final class TipText {
	/** The action is a key mapping's name, for example {@code key.sneak}. */
	private static final Pattern KEY = Pattern.compile("\\{key:([^{}\\s]+)}");

	private TipText() {}

	/** @param text a lang key (its translation is used) or plain text; {@code key} the component of a key mapping's name */
	public static MutableComponent component(String text, Function<String, Component> key) {
		Language lang = Language.getInstance();
		String shown = lang.has(text) ? lang.getOrDefault(text) : text;
		MutableComponent out = Component.empty();
		Matcher m = KEY.matcher(shown);
		int from = 0;
		while (m.find()) {
			if (m.start() > from) out.append(Component.literal(shown.substring(from, m.start())));
			out.append(key.apply(m.group(1)));
			from = m.end();
		}
		if (from < shown.length()) out.append(Component.literal(shown.substring(from)));
		return out;
	}
}
