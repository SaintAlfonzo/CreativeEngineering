package com.SaintAlfonzo.creativecompat;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Per-client settings of Creative Compat, {@code config/creativecompat-client.toml}. Each player keeps their own values;
 * a dedicated server never reads the file.
 */
public final class CompatClientConfig {

	public static final ForgeConfigSpec SPEC;
	public static final Jei JEI;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		JEI = new Jei(builder);
		SPEC = builder.build();
	}

	private CompatClientConfig() {}

	/** Player options of the pack's JEI order ({@code compat.jei.PackIngredientOrder}, feature_writeup/jei_ordering.md 14). */
	public static final class Jei {
		public final ForgeConfigSpec.EnumValue<WoodGrouping> woodGrouping;
		public final ForgeConfigSpec.EnumValue<ColorGrouping> colorGrouping;

		public enum WoodGrouping { FORM, WOOD }

		public enum ColorGrouping { COLOR, MATERIAL }

		private Jei(ForgeConfigSpec.Builder b) {
			b.comment("Order of JEI's item list. Used only while the pack's order is on (packOrder in creativecompat-common.toml).",
					"A saved change applies at once.").push("jei");

			woodGrouping = b.comment("FORM: all planks together, then all stairs, and so on. WOOD: everything of oak, then everything of spruce, and so on.")
					.defineEnum("woodGrouping", WoodGrouping.FORM);
			colorGrouping = b.comment("COLOR: every white block, then every light gray block, and so on. MATERIAL: all wool, then all concrete, and so on.")
					.defineEnum("colorGrouping", ColorGrouping.COLOR);

			b.pop(); // jei
		}
	}
}
