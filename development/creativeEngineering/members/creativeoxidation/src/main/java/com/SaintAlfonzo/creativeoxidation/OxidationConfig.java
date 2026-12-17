// SPDX-License-Identifier: GPL-3.0-only
// Port of Create: Oxidized 1.0.0 (Mr.Mulle, MIT; NOTICE-upstream-MIT.txt).
package com.SaintAlfonzo.creativeoxidation;

import net.minecraftforge.common.ForgeConfigSpec;

/** config/creativeoxidation-common.toml */
public final class OxidationConfig {
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue ENABLED;
	public static final ForgeConfigSpec.DoubleValue SPEED_FACTOR;
	public static final ForgeConfigSpec.EnumValue<Keeps> BREAK_KEEPS;
	public static final ForgeConfigSpec.EnumValue<Keeps> SILK_TOUCH_KEEPS;
	public static final ForgeConfigSpec.BooleanValue WATER_AGING;
	public static final ForgeConfigSpec.EnumValue<JeiItems> JEI;
	public static final ForgeConfigSpec.BooleanValue CREATIVE_TAB;
	public static final ForgeConfigSpec.IntValue COATING_USES;
	public static final ForgeConfigSpec.IntValue OXIDIZER_USES;

	/** What the item of a broken aged or waxed block keeps (R51). */
	public enum Keeps {
		/** The plain item. */
		NOTHING,
		/** The stage, never the wax. */
		STAGE,
		STAGE_AND_WAX
	}

	/** The aged items JEI lists (R51, R56). */
	public enum JeiItems {
		NONE,
		UNWAXED,
		ALL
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
		// R51 (plan_creative_oxidation.md): replaces breakDrops (R24)
		b.comment("Aged and waxed copper blocks as items.").push("items");
		BREAK_KEEPS = b.comment("What a block broken without Silk Touch keeps on its item. NOTHING: the plain item. STAGE: exposed, weathered or oxidized, without wax. STAGE_AND_WAX: both. Placing the item restores what it kept.")
				.translation("creativeoxidation.config.breakKeeps")
				.defineEnum("breakKeeps", Keeps.STAGE);
		SILK_TOUCH_KEEPS = b.comment("The same for a block broken with Silk Touch.")
				.translation("creativeoxidation.config.silkTouchKeeps")
				.defineEnum("silkTouchKeeps", Keeps.STAGE_AND_WAX);
		WATER_AGING = b.comment("Water ages copper machine items one stage at a time: spout (250 mB) and fan splashing. Needs /reload.")
				.translation("creativeoxidation.config.waterAging")
				.define("waterAging", true);
		JEI = b.comment("Aged items listed in JEI. NONE, UNWAXED (exposed, weathered, oxidized) or ALL (waxed too).")
				.translation("creativeoxidation.config.jei")
				.defineEnum("jei", JeiItems.UNWAXED);
		CREATIVE_TAB = b.comment("A creative tab with every aged and waxed item. Needs a restart.")
				.translation("creativeoxidation.config.creativeTab")
				.define("creativeTab", false);
		b.pop();
		b.comment("Copper Coating Spray and Oxidizer Spray.").push("sprays");
		COATING_USES = b.comment("Uses of one Copper Coating Spray.")
				.translation("creativeoxidation.config.coatingUses")
				.defineInRange("coatingUses", 128, 1, 1000000);
		OXIDIZER_USES = b.comment("Uses of one Oxidizer Spray.")
				.translation("creativeoxidation.config.oxidizerUses")
				.defineInRange("oxidizerUses", 128, 1, 1000000);
		b.pop();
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

	public static Keeps breakKeeps() {
		return SPEC.isLoaded() ? BREAK_KEEPS.get() : Keeps.STAGE;
	}

	public static Keeps silkTouchKeeps() {
		return SPEC.isLoaded() ? SILK_TOUCH_KEEPS.get() : Keeps.STAGE_AND_WAX;
	}

	/** Spout and fan splashing recipes for the staged items. Read by aging.js. */
	public static boolean waterAging() {
		return !SPEC.isLoaded() || WATER_AGING.get();
	}

	public static JeiItems jei() {
		return SPEC.isLoaded() ? JEI.get() : JeiItems.UNWAXED;
	}

	public static boolean creativeTab() {
		return SPEC.isLoaded() && CREATIVE_TAB.get();
	}

	public static int sprayUses(boolean coating) {
		return SPEC.isLoaded() ? (coating ? COATING_USES : OXIDIZER_USES).get() : 128;
	}
}
