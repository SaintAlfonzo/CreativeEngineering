// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/creativeengineering-create6.toml}: one switch per part taken over from Create 6. Read live. */
public final class Create6Config {
	static final ForgeConfigSpec SPEC;
	static final ForgeConfigSpec.BooleanValue ITEM_COPYING;
	static final ForgeConfigSpec.BooleanValue WRENCH_MENU;
	static final ForgeConfigSpec.BooleanValue CARDBOARD_STEALTH;
	static final ForgeConfigSpec.BooleanValue ITEM_HATCH;
	public static final ForgeConfigSpec.BooleanValue TRAIN_MAP;
	public static final ForgeConfigSpec.BooleanValue COMPUTER_PARTS;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		ITEM_COPYING = b.comment("Crafting a written clipboard, filter, attribute filter or train schedule with blank ones of the same kind",
						"copies what is written on it.")
				.define("itemCopying", true);
		WRENCH_MENU = b.comment("The key \"Open Block Rotation Menu\" (not bound by default) opens a ring with the positions of the block",
						"looked at, with a Create wrench in the main hand.")
				.define("wrenchMenu", true);
		CARDBOARD_STEALTH = b.comment("Sneaking in a full set of Dustrial Decor's cardboard armor hides the player from mobs and looks like a box.")
				.define("cardboardStealth", true);
		ITEM_HATCH = b.comment("A right-click on an item hatch puts the held stack into the container behind it, a sneak right-click everything",
						"but the hotbar. Off, the hatch is only a decoration.")
				.define("itemHatch", true);
		COMPUTER_PARTS = b.comment("With CC: Tweaked, the creative motor, nixie tube, train signal, sticker and track observer are peripherals,",
						"and the signal, the observer and the two gauges send events.")
				.define("computerParts", true);
		TRAIN_MAP = b.comment("Xaero's World Map and FTB Chunks' large map can show tracks, stations and trains. Off, the map has no button",
						"for it, and a server tells nobody where its trains are. Each player switches the overlay with that button.")
				.define("trainMap", true);
		SPEC = b.build();
	}

	private Create6Config() {
	}
}
