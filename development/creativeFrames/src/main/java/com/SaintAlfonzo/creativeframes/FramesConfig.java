// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/creativeframes-common.toml: the features that are not mixins, and one switch per mixin ({@link FramesSwitches}). */
public final class FramesConfig {

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue CONVERT_BLOCKS;
	public static final ForgeConfigSpec.BooleanValue CONVERT_STACKS;
	public static final ForgeConfigSpec.BooleanValue TOOLS;
	public static final ForgeConfigSpec.BooleanValue STACKING;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.comment("Old framed and copycat blocks that another block took over. What the new block cannot hold stays as it is.").push("conversion");
		CONVERT_BLOCKS = b.comment("Placed blocks change into the block that took them over when their chunk loads").define("placedBlocks", true);
		CONVERT_STACKS = b.comment("Items in inventories, containers and on the ground change too").define("items", true);
		b.pop();
		b.push("tools");
		TOOLS = b.comment("The Create wrench turns framed and copycat blocks, the Engineer's Hammer takes the inner block out, the Engineer's Screwdriver turns its texture;",
				"Framed Key, Framed Reinforcement, Framed Blueprint and glowstone dust work on copycat blocks").define("enabled", true);
		b.pop();
		b.push("stacking");
		STACKING = b.comment("Placing a second piece into the free part of a framed or copycat block makes the double block, a rail on a slope the rail slope").define("enabled", true);
		b.pop();
		b.comment("One switch per change to another mod. false = that mod behaves as it does alone. Applies on the next start.").push("mixins");
		FramesSwitches.MIXINS.forEach((mixin, row) -> b.comment(row.comment()).define(FramesSwitches.key(mixin), true));
		b.pop();
		SPEC = b.build();
	}

	private FramesConfig() {}
}
