// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/creativeoxidation-client.toml */
public final class OxidationClientConfig {
	public static final ForgeConfigSpec SPEC;
	private static final ForgeConfigSpec.BooleanValue WAX_ICON;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.push("items");
		WAX_ICON = b.comment("A small honeycomb in the top left corner of every waxed item, of any mod.")
				.translation("creativeoxidation.config.waxIcon")
				.define("waxIcon", true);
		b.pop();
		SPEC = b.build();
	}

	private OxidationClientConfig() {
	}

	public static boolean waxIcon() {
		return !SPEC.isLoaded() || WAX_ICON.get();
	}
}
