// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapColor;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/creativeengineering-create6-client.toml}: a player's own choices for the Create 6 parts. Read live. */
public final class Create6ClientConfig {
	static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.BooleanValue SHOW_TRAIN_MAP;
	public static final ForgeConfigSpec.EnumValue<TrainMapColor> TRAIN_MAP_COLOR;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		SHOW_TRAIN_MAP = b.comment("Shows tracks, stations and trains on Xaero's World Map and FTB Chunks' large map. The button on the map sets this.")
				.define("showTrainMap", true);
		TRAIN_MAP_COLOR = b.comment("The color of the tracks on the map.").defineEnum("trainMapColor", TrainMapColor.RED);
		SPEC = b.build();
	}

	private Create6ClientConfig() {
	}
}
