// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;
import java.util.regex.Pattern;

import net.minecraft.resources.ResourceLocation;

/** Which WTHIT lines need goggles ({@link GoggleLines}, the client half). */
public final class GoggleRules {

	private GoggleRules() {}

	/** {@code bar}: energy, fluid, item or progress for WTHIT's own bars, else null. */
	public static boolean needsGoggles(String plugin, String bar, String blockMod, List<? extends String> lines, List<? extends String> bars,
			List<Pattern> mods) {
		if (lines.contains(plugin)) return true;
		return bar != null && bars.contains(bar) && mods.stream().anyMatch(mod -> mod.matcher(blockMod).matches());
	}

	/** True for a plugin id. */
	public static boolean isId(Object line) {
		return line instanceof String s && s.indexOf(':') > 0 && ResourceLocation.isValidResourceLocation(s);
	}
}
