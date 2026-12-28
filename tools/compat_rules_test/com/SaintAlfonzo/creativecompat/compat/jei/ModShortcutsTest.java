// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat.jei;

import java.util.List;

import com.SaintAlfonzo.creativecompat.Checks;

public final class ModShortcutsTest {

	private ModShortcutsTest() {}

	public static void run() {
		ModShortcuts m = new ModShortcuts(List.of("ie=immersiveengineering, immersive*:*wire*", "both=@ie, @pc", "pc=pneumaticcraft",
				"loop=@loop, a", "no line"));
		Checks.eq("whole mod", m.names("immersiveengineering", "hammer"), List.of("[ie]", "[both]"));
		Checks.eq("item pattern", m.names("immersiveposts", "steel_wire_x"), List.of("[ie]", "[both]"));
		Checks.eq("item pattern missed", m.names("immersiveposts", "post"), List.of());
		Checks.eq("a line that names a later one", m.names("pneumaticcraft", "x"), List.of("[both]", "[pc]"));
		Checks.eq("a line that names itself", m.names("a", "x"), List.of("[loop]"));
		Checks.eq("not a part of a name", m.names("supplementaries", "x"), List.of());
		Checks.eq("search", m.search("IE"), "[ie]");
		Checks.eq("another search", m.search("supp"), "supp");
	}
}
