// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Creative Elements' CLIENT config, {@code config/creativeelements-client.toml}: each player's own display choices
 * (plan_cold_sweat.md 2.1, EX-12). The HUD and tooltips (phase 3) format with {@link TempScale#format} in {@link #UNIT}.
 */
public final class TempClientConfig {

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.EnumValue<TempScale.Unit> UNIT;
	public static final ForgeConfigSpec.BooleanValue HUD;
	public static final ForgeConfigSpec.IntValue HUD_X, HUD_Y;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.comment("Temperature display (plan_cold_sweat.md 2.1).").push("temperature");
		UNIT = b.comment("How temperatures are shown: PLUS_MINUS (-50 to +50, 0 = the middle of comfortable), CELSIUS,",
				"FAHRENHEIT, KELVIN, or RAW (the 0 to 100 scale itself). Only the display changes.")
				.defineEnum("unit", TempScale.Unit.PLUS_MINUS);
		HUD = b.comment("Show the temperature icon left of the hotbar (2.6; hidden while body and surroundings are comfortable).")
				.define("hud", true);
		HUD_X = b.comment("Move the icon right (negative: left), in GUI pixels.").defineInRange("hudOffsetX", 0, -2000, 2000);
		HUD_Y = b.comment("Move the icon down (negative: up), in GUI pixels.").defineInRange("hudOffsetY", 0, -2000, 2000);
		b.pop();
		SPEC = b.build();
	}

	private TempClientConfig() {}
}
