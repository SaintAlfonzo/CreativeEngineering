// SPDX-License-Identifier: GPL-3.0-only
// Port of Create: Oxidized 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/creativeoxidation-common.toml */
public final class OxidationConfig {
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue ENABLED;
	public static final ForgeConfigSpec.DoubleValue SPEED_FACTOR;
	public static final ForgeConfigSpec.EnumValue<BreakDrops> BREAK_DROPS;

	/** What a broken aged or waxed block drops (R24, replaces keepStageOnBreak of R8 and R12). */
	public enum BreakDrops {
		/** The drop keeps the stage and wax on any break. */
		ALWAYS,
		/** The drop keeps them only when the tool has Silk Touch; otherwise it is the plain item. */
		SILK_TOUCH,
		/** Always the plain item; oxidation is only visual: no staged items from spout or fan, none listed. */
		NEVER
	}

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.push("oxidation");
		ENABLED = b.comment("Copper machine aging, waxing, scraping and lightning cleaning on Create, Create Deco and Design n' Decor copper blocks.")
				.translation("creativeoxidation.config.oxidationEnabled")
				.define("enabled", true);
		SPEED_FACTOR = b.comment("Multiplier on vanilla copper's aging attempt rate. 0 stops aging; 1 is vanilla speed.")
				.translation("creativeoxidation.config.oxidationSpeedFactor")
				.defineInRange("speedFactor", 1.0, 0.0, 100.0);
		b.pop();
		// R24 (plan_creative_oxidation.md): replaces keepStageOnBreak (R12), which replaced upstream's clutterReducer3000
		BREAK_DROPS = b.comment("What a broken aged or waxed block drops. ALWAYS: an item that keeps the stage and wax, and placing it restores them.",
						"SILK_TOUCH: that item only when broken with Silk Touch, otherwise the plain item.",
						"NEVER: always the plain item; oxidation is only visual (spout and fan do not age items, aged items are not listed in the creative tab or JEI).")
				.translation("creativeoxidation.config.breakDrops")
				.defineEnum("breakDrops", BreakDrops.ALWAYS);
		SPEC = b.build();
	}

	private OxidationConfig() {
	}

	public static boolean enabled() {
		return !SPEC.isLoaded() || ENABLED.get();
	}

	public static double speedFactor() {
		return SPEC.isLoaded() ? Math.max(0.0, SPEED_FACTOR.get()) : 1.0;
	}

	public static BreakDrops breakDrops() {
		return SPEC.isLoaded() ? BREAK_DROPS.get() : BreakDrops.ALWAYS;
	}

	/** False under breakDrops NEVER: no staged item routes (spout, fan, creative tab, JEI). Read by aging.js. */
	public static boolean stagedItemsObtainable() {
		return breakDrops() != BreakDrops.NEVER;
	}
}
