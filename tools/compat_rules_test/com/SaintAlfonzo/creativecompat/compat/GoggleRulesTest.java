// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.List;
import java.util.regex.Pattern;

import com.SaintAlfonzo.creativecommon.util.Globs;
import com.SaintAlfonzo.creativecompat.Checks;

public final class GoggleRulesTest {

	private GoggleRulesTest() {}

	public static void run() {
		Checks.eq("voltage of a row", needs("creativeengineering:electrified", null, "minecraft"), true);
		Checks.eq("energy of a machine", needs("waila:extra", "energy", "create_dd"), true);
		Checks.eq("fluid of an engineering tank", needs("waila:extra", "fluid", "immersiveengineering"), true);
		Checks.eq("items of an engineering crate", needs("waila:extra", "item", "immersiveengineering"), false);
		Checks.eq("a furnace's progress", needs("waila:extra", "progress", "minecraft"), false);
		Checks.eq("another plugin on a machine", needs("waila:harvest", null, "create"), false);
		Checks.eq("a plugin id", GoggleRules.isId("creativecompat:hive"), true);
		Checks.eq("no plugin id", GoggleRules.isId("energy"), false);
	}

	private static boolean needs(String plugin, String bar, String mod) {
		List<Pattern> mods = List.of(Globs.glob("create"), Globs.glob("create_*"), Globs.glob("immersiveengineering"));
		return GoggleRules.needsGoggles(plugin, bar, mod, List.of("creativeengineering:electrified"), List.of("energy", "fluid", "progress"), mods);
	}
}
