// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/creativeengineering-create6.toml}: one switch per part taken over from Create 6. Read live. */
public final class Create6Config {
	static final ForgeConfigSpec SPEC;
	static final ForgeConfigSpec.BooleanValue ITEM_COPYING;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		ITEM_COPYING = b.comment("Crafting a written clipboard, filter, attribute filter or train schedule with blank ones of the same kind",
						"copies what is written on it.")
				.define("itemCopying", true);
		SPEC = b.build();
	}

	private Create6Config() {
	}
}
