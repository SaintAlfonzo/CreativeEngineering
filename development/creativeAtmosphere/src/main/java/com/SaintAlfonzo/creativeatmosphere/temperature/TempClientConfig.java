// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Creative Atmosphere's CLIENT config, {@code config/creativeatmosphere-client.toml}: each player's own display choices
 * (plan_cold_sweat.md 2.1, EX-12). The HUD and tooltips (phase 3) format with {@link TempScale#format} in {@link #UNIT}.
 */
public final class TempClientConfig {

	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.EnumValue<TempScale.Unit> UNIT;
	public static final ForgeConfigSpec.BooleanValue HUD;
	/** Body and surroundings icon always, one above the other (row temperature #160). */
	public static final ForgeConfigSpec.BooleanValue BOTH_ICONS;
	public static final ForgeConfigSpec.IntValue HUD_X, HUD_Y;
	/** The Thermometer widget (plan_cold_sweat.md 11.1, row temperature #69). */
	public static final ForgeConfigSpec.BooleanValue GAUGE;
	public static final ForgeConfigSpec.EnumValue<GaugeUnit> GAUGE_UNIT;
	public static final ForgeConfigSpec.EnumValue<GaugeMode> GAUGE_MODE;
	/** Visible body cues on players and mobs (row temperature #96, CS-182). */
	public static final ForgeConfigSpec.BooleanValue BODY_CUES;
	public static final ForgeConfigSpec.IntValue BODY_CUE_RANGE;
	/** Flakes and speed of Pretty Rain's snow in a blizzard (row temperature #153). */
	public static final ForgeConfigSpec.DoubleValue BLIZZARD_SNOW;
	/** The heart badge on the freezing and burning effect icons (CS-218, row temperature #26); read live. */
	public static final ForgeConfigSpec.BooleanValue EFFECT_ICON_BADGES;
	/** WTHIT's heat and mob temperature lines ask for a Thermometer ({@link #wthitReads}). */
	public static final ForgeConfigSpec.BooleanValue WTHIT_THERMOMETER;

	/** The widget's units: Celsius, Fahrenheit, Kelvin or the pack's own 0 to 100 value. */
	public enum GaugeUnit {
		CELSIUS(TempScale.Unit.CELSIUS), FAHRENHEIT(TempScale.Unit.FAHRENHEIT), KELVIN(TempScale.Unit.KELVIN), PACK(TempScale.Unit.RAW);

		public final TempScale.Unit unit;

		GaugeUnit(TempScale.Unit unit) {
			this.unit = unit;
		}
	}

	/** The widget's number: the temperature itself, or its signed distance from the middle of comfortable. */
	public enum GaugeMode { ACTUAL, DISTANCE }

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		b.comment("Temperature display (plan_cold_sweat.md 2.1).").push("temperature");
		UNIT = b.comment("How temperatures are shown: PLUS_MINUS (-50 to +50, 0 = the middle of comfortable), CELSIUS,",
				"FAHRENHEIT, KELVIN, or RAW (the 0 to 100 scale itself). Only the display changes.")
				.defineEnum("unit", TempScale.Unit.RAW);
		HUD = b.comment("Show the temperature icons between the hearts and the food bar (2.6, 11.1; hidden while body and",
				"surroundings are comfortable).")
				.define("hud", true);
		BOTH_ICONS = b.comment("Always show both icons, the body's (player head) below and the surroundings' (globe) above, also when they",
				"are the same or comfortable. The F3 screen does this too.")
				.define("bothIcons", false);
		HUD_X = b.comment("Move the icons right (negative: left), in GUI pixels.").defineInRange("hudOffsetX", 0, -2000, 2000);
		HUD_Y = b.comment("Move the icons down (negative: up), in GUI pixels.").defineInRange("hudOffsetY", 0, -2000, 2000);
		GAUGE = b.comment("Show Cold Sweat's surroundings gauge beside the hotbar while a Thermometer is in a Curios slot, the hotbar",
				"or the offhand (11.1).")
				.define("thermometerGauge", true);
		GAUGE_UNIT = b.comment("The gauge's unit: CELSIUS, FAHRENHEIT, KELVIN, or PACK (the 0 to 100 scale, 50 = comfortable).")
				.defineEnum("gaugeUnit", GaugeUnit.PACK);
		GAUGE_MODE = b.comment("The gauge's number: ACTUAL (the temperature) or DISTANCE (+/- from the middle of comfortable, 20 C).")
				.defineEnum("gaugeMode", GaugeMode.ACTUAL);
		BODY_CUES = b.comment("Show temperature signs on players and mobs around you: water drops while wet, white sweat droplets",
				"at warm and hotter, breath puffs at chilly and colder (row temperature #96). Also follows the Particles video setting.")
				.define("bodyCues", true);
		BODY_CUE_RANGE = b.comment("How far away, in blocks, those signs show.").defineInRange("bodyCueRange", 24, 4, 64);
		BLIZZARD_SNOW = b.comment("Snow in a blizzard: this many times the flakes and the speed (Pretty Rain).")
				.defineInRange("blizzardSnow", 2.0, 1.0, 4.0);
		EFFECT_ICON_BADGES = b.comment("Show the freezing and burning heart badge on effect icons (JEI effect pages).")
				.define("effectIconBadges", true);
		WTHIT_THERMOMETER = b.comment("WTHIT shows the heat of blocks and the temperature of mobs only while you carry or wear a Thermometer. A",
				"Thermometer on a wall can be read by anyone.")
				.define("wthitNeedsThermometer", true);
		b.pop();
		SPEC = b.build();
	}

	/** True while WTHIT's heat and mob temperature lines may show (the server says whether a Thermometer is carried or worn). */
	static boolean wthitReads() {
		return !WTHIT_THERMOMETER.get() || TempClientState.thermometer;
	}

	private TempClientConfig() {}
}
