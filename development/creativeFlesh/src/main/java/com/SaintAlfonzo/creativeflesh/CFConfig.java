// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Creative Flesh's COMMON config, {@code config/creativeflesh-common.toml} (plan_flesh_that_hates.md section 6, A4: every
 * number is a config value, first guesses to tune in the eval; plan_creative_flesh.md D5). Phases D6 and D7 add their
 * sections here ({@code [conversion]} since D6, {@code [incubators]}).
 */
public final class CFConfig {

	private CFConfig() {}

	public static final ForgeConfigSpec SPEC;
	public static final FleshMobs FLESH_MOBS;
	public static final Conversion CONVERSION;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		FLESH_MOBS = new FleshMobs(builder);
		CONVERSION = new Conversion(builder);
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

	/** {@code [conversion]}: standing and death conversions in the Visceral Heap and their effect (FTH plan 4). */
	public static final class Conversion {
		public final ForgeConfigSpec.BooleanValue standing;
		public final ForgeConfigSpec.IntValue standConvertTicks;
		public final ForgeConfigSpec.IntValue standCheckTicks;
		public final ForgeConfigSpec.BooleanValue death;
		public final ForgeConfigSpec.DoubleValue largeAnimalWidth;
		public final ForgeConfigSpec.DoubleValue dustPerBlock;
		public final ForgeConfigSpec.IntValue dustMin;
		public final ForgeConfigSpec.IntValue dustMax;
		public final ForgeConfigSpec.DoubleValue chunksPerBlock;
		public final ForgeConfigSpec.IntValue chunksMin;
		public final ForgeConfigSpec.IntValue chunksMax;
		public final ForgeConfigSpec.DoubleValue chunkScale;
		public final ForgeConfigSpec.ConfigValue<String> sound;
		public final ForgeConfigSpec.DoubleValue soundVolume;

		Conversion(ForgeConfigSpec.Builder b) {
			b.comment("Conversions in the Visceral Heap (standing on flesh, killed by a flesh mob) and their effect.")
					.push("conversion");
			standing = b.comment("Villagers, witches, wandering traders and pillagers standing on flesh in the Heap",
					"shake and turn into flesh mobs (tag #creativeflesh:flesh_converts/standing).")
					.define("standingConversion", true);
			standConvertTicks = b.comment("Ticks on flesh before a standing conversion (20 = 1 second). Leaving flesh",
					"or the Heap cancels it; back on flesh starts the full time again.")
					.defineInRange("standConvertTicks", 200, 20, 72000);
			standCheckTicks = b.comment("How often (ticks) a mob's ground and biome are checked for a standing conversion.")
					.defineInRange("standCheckTicks", 20, 1, 200);
			death = b.comment("Mobs and players killed by a flesh mob in the Heap (not while burning) come back as flesh",
					"mobs.").define("deathConversion", true);
			largeAnimalWidth = b.comment("An animal at least this wide (blocks) becomes a Flesh Animal, a narrower one a",
					"Pincher. Tags #creativeflesh:flesh_converts/large and /small override it.")
					.defineInRange("largeAnimalWidth", 0.9, 0.0, 16.0);
			dustPerBlock = b.comment("Conversion effect: red dust particles per cubic block of the old mob's hitbox.")
					.defineInRange("dustPerBlock", 40.0, 0.0, 1000.0);
			dustMin = b.comment("Fewest red dust particles per conversion.").defineInRange("dustMin", 20, 0, 4000);
			dustMax = b.comment("Most red dust particles per conversion.").defineInRange("dustMax", 400, 0, 4000);
			chunksPerBlock = b.comment("Falling flesh chunk particles per cubic block of the old mob's hitbox.")
					.defineInRange("chunksPerBlock", 8.0, 0.0, 1000.0);
			chunksMin = b.comment("Fewest flesh chunk particles per conversion.").defineInRange("chunksMin", 6, 0, 1000);
			chunksMax = b.comment("Most flesh chunk particles per conversion.").defineInRange("chunksMax", 80, 0, 1000);
			chunkScale = b.comment("Size of a flesh chunk particle against a normal item-break particle.")
					.defineInRange("chunkScale", 2.0, 0.1, 8.0);
			sound = b.comment("Sound played at a conversion (a sound event id; empty = none).")
					.define("sound", "flesh_that_hates:block.flesh_block.break");
			soundVolume = b.comment("Volume of the conversion sound.").defineInRange("soundVolume", 1.0, 0.0, 4.0);
			b.pop();
		}
	}
}
