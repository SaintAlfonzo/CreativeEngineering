// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/frostbittenbackport-common.toml}. Defaults are Minecraft 26.4's, except the pack's icicle chance and icicle base rule (26.4's values in the comments). */
public final class FBConfig {
	private FBConfig() {}

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.DoubleValue ICE_BALL_CHANCE;
	public static final ForgeConfigSpec.DoubleValue ICICLE_CHANCE;
	public static final ForgeConfigSpec.ConfigValue<String> ICICLE_ITEM;
	public static final ForgeConfigSpec.BooleanValue POWDER_SNOW_CONVERSIONS;
	public static final ForgeConfigSpec.BooleanValue SKELETON_LEATHER;
	public static final ForgeConfigSpec.IntValue ICICLE_BASE_MIN_LENGTH;
	public static final ForgeConfigSpec.DoubleValue ICICLE_BASE_SHARE;
	public static final ForgeConfigSpec.BooleanValue ICE_CAVES;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.push("frostbitten");
		ICE_BALL_CHANCE = b.comment("Chance a Frostbitten spawns holding an ice ball (it throws only while it holds one). 26.4: 0.25.")
				.defineInRange("iceBallChance", 0.25, 0.0, 1.0);
		ICICLE_CHANCE = b.comment("Chance a Frostbitten without an ice ball spawns holding a sharp icicle (pack addition).")
				.defineInRange("icicleChance", 0.15, 0.0, 1.0);
		ICICLE_ITEM = b.comment("Item id of the icicle a Frostbitten holds; an unknown id falls back to the sharp icicle.")
				.define("icicleItem", "frostbittenbackport:sharp_icicle");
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
		b.push("icicles");
		ICICLE_BASE_MIN_LENGTH = b.comment("An icicle column shows the attached base (the frosty collar at its support) only at this "
						+ "length and longer. 26.4: 1 (every column). Pack: 4 (FB-6).")
				.defineInRange("baseMinLength", 4, 1, 16);
		ICICLE_BASE_SHARE = b.comment("Share of long enough icicle columns that show the base, picked by the column's first "
						+ "segment. 26.4: 1.0. Pack: 2/3 (FB-7; Immersive Weathering's thick icicles have no base state).")
				.defineInRange("baseShare", 0.6667, 0.0, 1.0);
		b.pop();
		b.push("iceCaves");
		ICE_CAVES = b.comment("26.4's ice caves biome in the overworld: cold, dry places under ocean-like continentalness with "
						+ "packed ice and calcite bands, large icicles and their own ores. Added to the overworld's multi-noise "
						+ "biome source when a world loads (no TerraBlender); the saved world does not depend on it. "
						+ "26.4: on. Pack: off (CS-93).")
				.define("generate", true);
		b.pop();
		SPEC = b.build();
	}
}
