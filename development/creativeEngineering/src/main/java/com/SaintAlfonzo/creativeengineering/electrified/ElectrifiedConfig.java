// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;

/** {@code config/creativeengineering-electrified.toml}: electrified rows and pylons. Read live. */
public final class ElectrifiedConfig {

	static final ForgeConfigSpec SPEC;
	static final ForgeConfigSpec.ConfigValue<List<? extends String>> CONDUCTIVITY;
	static final ForgeConfigSpec.IntValue MAX_LENGTH;
	static final ForgeConfigSpec.ConfigValue<List<? extends Number>> DAMAGE;
	static final ForgeConfigSpec.IntValue SHOCK_SECONDS;
	static final ForgeConfigSpec.IntValue PYLON_LENGTH;

	static {
		ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
		CONDUCTIVITY = b.comment("Metals that carry power, \"metal=conductivity\". A metal is the block tag",
						"creativeengineering:conductive/<metal>. Conductivity times maxLength is the longest row.")
				.defineList("conductivity", List.of("silver=1.0", "copper=1.0", "gold=1.0", "aluminum=1.0", "electrum=1.0", "rose_gold=1.0",
						"brass=1.0", "zinc=1.0", "iron=0.5", "steel=0.5", "lead=0.5", "nickel=0.5", "uranium=0.5", "constantan=0.5",
						"netherite=0.5", "cast_iron=0.5", "industrial_iron=0.5", "andesite_alloy=0.5"),
						o -> o instanceof String s && s.matches("[a-z0-9_]+=[0-9]+(\\.[0-9]+)?"));
		MAX_LENGTH = b.comment("Longest row of a metal with conductivity 1.").defineInRange("maxLength", 32, 1, 256);
		DAMAGE = b.comment("Damage of a touch at low, medium and high voltage when the sources hold at least the wire's transfer rate.",
						"Less energy deals less, and a shock takes the energy the sources hold, as Immersive Engineering's live wires do",
						"(their damage is 16, 40 and 120). The push of a live side is a tenth of the damage, up to 12, as theirs.")
				.defineList("damage", List.of(16.0, 40.0, 120.0), o -> o instanceof Number n && n.doubleValue() >= 0);
		SHOCK_SECONDS = b.comment("Seconds of Shocked after standing on a live top.").defineInRange("shockSeconds", 2, 1, 600);
		PYLON_LENGTH = b.comment("Blocks of one pylon; a longer pillar starts a new pylon.").defineInRange("pylonLength", 8, 1, PylonBlock.MAX);
		SPEC = b.build();
	}

	private ElectrifiedConfig() {}

	/** The metal's conductivity, 0 when it carries none. */
	static double conductivity(String metal) {
		for (String entry : CONDUCTIVITY.get()) {
			int eq = entry.indexOf('=');
			if (entry.length() > eq && entry.substring(0, eq).equals(metal)) return Double.parseDouble(entry.substring(eq + 1));
		}
		return 0;
	}

	static int maxLength(String metal) {
		return (int) (MAX_LENGTH.get() * conductivity(metal));
	}

	/** Damage of a touch at full power. */
	static double damage(int tier) {
		return DAMAGE.get().get(Math.min(tier, DAMAGE.get().size()) - 1).doubleValue();
	}
}
