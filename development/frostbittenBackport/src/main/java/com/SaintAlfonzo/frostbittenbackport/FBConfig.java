// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/frostbittenbackport-common.toml}. Defaults are Minecraft 26.4's, plus the pack's icicle. */
public final class FBConfig {
	private FBConfig() {}

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.DoubleValue ICE_BALL_CHANCE;
	public static final ForgeConfigSpec.DoubleValue ICICLE_CHANCE;
	public static final ForgeConfigSpec.BooleanValue POWDER_SNOW_CONVERSIONS;
	public static final ForgeConfigSpec.BooleanValue SKELETON_LEATHER;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.push("frostbitten");
		ICE_BALL_CHANCE = b.comment("Chance a Frostbitten spawns holding an ice ball (it throws only while it holds one). 26.4: 0.25.")
				.defineInRange("iceBallChance", 0.25, 0.0, 1.0);
		ICICLE_CHANCE = b.comment("Chance a Frostbitten without an ice ball spawns holding a sharp icicle (pack addition).")
				.defineInRange("icicleChance", 0.15, 0.0, 1.0);
		b.pop();
		b.push("conversions");
		POWDER_SNOW_CONVERSIONS = b.comment("26.4 powder snow conversions: after 7 s in powder snow and 15 s more, a zombie "
						+ "turns Frostbitten, a husk or drowned turns into a zombie. Any freeze-immune armor piece "
						+ "(#minecraft:freeze_immune_wearables, leather) stops it; leaving the snow cancels it.")
				.define("powderSnow", true);
		SKELETON_LEATHER = b.comment("26.4 rule for skeletons turning into strays in powder snow (vanilla since 1.17): "
						+ "freeze-immune armor stops it and leaving the snow cancels it.")
				.define("skeletonLeather", true);
		b.pop();
		SPEC = b.build();
	}
}
