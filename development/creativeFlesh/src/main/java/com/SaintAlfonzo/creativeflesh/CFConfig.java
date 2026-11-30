// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Creative Flesh's COMMON config, {@code config/creativeflesh-common.toml} (plan_flesh_that_hates.md section 6, A4: every
 * number is a config value, first guesses to tune in the eval; plan_creative_flesh.md D5). Phases D6 and D7 add their
 * sections here ({@code [conversion]}, {@code [incubators]}).
 */
public final class CFConfig {

	private CFConfig() {}

	public static final ForgeConfigSpec SPEC;
	public static final FleshMobs FLESH_MOBS;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		FLESH_MOBS = new FleshMobs(builder);
		SPEC = builder.build();
	}

	/** {@code [flesh_mobs]}: the flesh mob type (FTH plan 3.2). */
	public static final class FleshMobs {
		public final ForgeConfigSpec.DoubleValue fireMultiplier;
		public final ForgeConfigSpec.DoubleValue smiteBonusPerLevel;
		public final ForgeConfigSpec.BooleanValue hazardAvoidance;
		public final ForgeConfigSpec.IntValue hazardScanRadius;
		public final ForgeConfigSpec.IntValue hazardSafeRadius;
		public final ForgeConfigSpec.IntValue hazardFleeDistance;
		public final ForgeConfigSpec.DoubleValue hazardFleeSpeed;
		public final ForgeConfigSpec.DoubleValue malusDamageFire;
		public final ForgeConfigSpec.DoubleValue malusDangerFire;
		public final ForgeConfigSpec.DoubleValue malusLava;

		FleshMobs(ForgeConfigSpec.Builder b) {
			b.comment("Flesh mobs (the 12 kept Flesh That Hates mobs, tag #creativeflesh:flesh_mobs): the flesh mob type.")
					.push("flesh_mobs");
			fireMultiplier = b.comment("Fire, burning, lava and other fire damage to a flesh mob is multiplied by this.")
					.defineInRange("fireMultiplier", 3.0, 0.0, 100.0);
			smiteBonusPerLevel = b.comment("Extra damage per Smite level against flesh mobs (vanilla undead: 2.5).")
					.defineInRange("smiteBonusPerLevel", 2.5, 0.0, 100.0);
			hazardAvoidance = b.comment("Flesh mobs flee fire and lava nearby (goal at priority 0). A restart or a",
					"reloaded mob applies a change.").define("hazardAvoidance", true);
			hazardScanRadius = b.comment("A fire or lava block within this many blocks makes a flesh mob flee.")
					.defineInRange("hazardScanRadius", 4, 1, 8);
			hazardSafeRadius = b.comment("The flee target has no fire or lava within this many blocks.")
					.defineInRange("hazardSafeRadius", 2, 0, 8);
			hazardFleeDistance = b.comment("How far a flesh mob looks for a safe spot.")
					.defineInRange("hazardFleeDistance", 8, 2, 16);
			hazardFleeSpeed = b.comment("Speed modifier while fleeing a hazard.")
					.defineInRange("hazardFleeSpeed", 1.2, 0.1, 4.0);
			malusDamageFire = b.comment("Path malus of blocks that burn (fire, campfires, magma). Vanilla: 16 for mobs",
					"that are not fire immune. Applied when the mob joins the level.")
					.defineInRange("malusDamageFire", 16.0, -1.0, 64.0);
			malusDangerFire = b.comment("Path malus next to burning blocks.")
					.defineInRange("malusDangerFire", 16.0, -1.0, 64.0);
			malusLava = b.comment("Path malus of lava; -1 = never path through it.")
					.defineInRange("malusLava", -1.0, -1.0, 64.0);
			b.pop();
		}
	}
}
