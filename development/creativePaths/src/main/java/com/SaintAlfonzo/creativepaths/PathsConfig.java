// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths;

import com.SaintAlfonzo.creativepaths.graph.ChartSession;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * config/creativepaths-common.toml: the addon's own values, each with a range (design section 4 "Config"). Via Romana
 * 1.1.3's own file keeps the travel rules it already has: fatigue, allowed vehicles and dimensions.
 */
public final class PathsConfig {

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.IntValue NODE_SPACING;
	public static final ForgeConfigSpec.DoubleValue PATH_QUALITY;
	public static final ForgeConfigSpec.IntValue CHECK_RADIUS;
	public static final ForgeConfigSpec.IntValue MAX_GAP;
	public static final ForgeConfigSpec.IntValue MIN_LENGTH;
	public static final ForgeConfigSpec.IntValue MAX_LENGTH;
	public static final ForgeConfigSpec.IntValue NODE_REACH;
	public static final ForgeConfigSpec.IntValue SIGN_REACH;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.comment("Charting a path with the Charting Map").push("charting");
		NODE_SPACING = b.comment("Blocks walked between two nodes placed while charting (Via Romana 2: 4 to 8)")
				.defineInRange("nodeSpacing", 6, 4, 8);
		PATH_QUALITY = b.comment("Share of path blocks (tag creativepaths:path_blocks, air never counts) needed around the player for a node,",
				"and over the whole walk for the path to be charted")
				.defineInRange("pathQuality", 0.6, 0.1, 1.0);
		CHECK_RADIUS = b.comment("Radius of the ground checked around the player: 1 = 3 x 3, 2 = 5 x 5")
				.defineInRange("checkRadius", 1, 1, 2);
		MAX_GAP = b.comment("Longest stretch in blocks without a node before the walk counts as off the path")
				.defineInRange("maxGap", 24, 8, 64);
		MIN_LENGTH = b.comment("Shortest charted path in blocks").defineInRange("minLength", 16, 4, 256);
		MAX_LENGTH = b.comment("Longest charted path in blocks, walked in one go").defineInRange("maxLength", 4096, 64, 100000);
		NODE_REACH = b.comment("A walk that starts or ends this close to an existing node joins it")
				.defineInRange("nodeReach", 4, 2, 8);
		b.pop();
		b.comment("Signs").push("signs");
		SIGN_REACH = b.comment("How close in blocks a player must stand to a sign to chart from it, add it, or travel from it")
				.defineInRange("signReach", 6, 3, 12);
		b.pop();
		SPEC = b.build();
	}

	private PathsConfig() {
	}

	public static ChartSession.Rules rules() {
		return new ChartSession.Rules(NODE_SPACING.get(), PATH_QUALITY.get(), MAX_GAP.get(), MIN_LENGTH.get(), MAX_LENGTH.get());
	}
}
