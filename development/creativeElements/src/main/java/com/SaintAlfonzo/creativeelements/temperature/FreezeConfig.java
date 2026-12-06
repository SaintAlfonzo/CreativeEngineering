// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * {@code [temperature.freezing]} in creativeelements-common.toml (plan_cold_sweat.md 2.12, row temperature #17). Built
 * inside {@link TempConfig}'s {@code [temperature]} table; every default is the matching {@link FreezeParams#DEFAULTS}
 * field.
 */
public final class FreezeConfig {

	private final ForgeConfigSpec.BooleanValue enabled, sources;
	private final ForgeConfigSpec.DoubleValue freezeAt, thawAt, freezeChance, thawChance, oceanPatchChance;
	private final ForgeConfigSpec.IntValue seedOneIn, seedDepth, maxLight;

	private volatile FreezeParams snapshot;

	FreezeConfig(ForgeConfigSpec.Builder b) {
		FreezeParams d = FreezeParams.DEFAULTS;
		b.comment("Water freezing (2.12; Cold Sweat's own freezing and ice drops stay off). Covered water (below ice, a roof or",
				"leaves, never below open water; oceans never) freezes slowly where the steady temperature (biome, season, height",
				"or underground, heat sources; no weather or time of day) is at freezeAt or colder; such ice thaws at thawAt or",
				"warmer, only where the coldest season could freeze. Ice spreads it from its own random tick; covered water with",
				"no ice beside it is found by one column look per chunk.").push("freezing");
		enabled = b.comment("false: only vanilla's (and Serene Seasons') freezing and melting.").define("enabled", d.enabled);
		freezeAt = dbl(b, "freezeAt", "Freezes at this temperature or colder (25 = the top of cold).", d.freezeAt);
		thawAt = dbl(b, "thawAt", "Thaws at this temperature or warmer (40 = the top of chilly; at least 5 above freezeAt).", d.thawAt);
		freezeChance = b.comment("Chance per ice random tick to freeze one covered water neighbor (one random face of six).")
				.defineInRange("freezeChance", d.freezeChance, 0, 1);
		thawChance = b.comment("Chance per random tick of covered ice touching water to thaw (one random face of six).")
				.defineInRange("thawChance", d.thawChance, 0, 1);
		seedOneIn = b.comment("Covered water with no ice beside it: one column per chunk every this many ticks (0: never).")
				.defineInRange("seedOneIn", d.seedOneIn, 0, 10000);
		seedDepth = b.comment("How far below the column's top block that look goes.").defineInRange("seedDepth", d.seedDepth, 1, 64);
		maxLight = b.comment("Water at this block light or brighter never freezes (vanilla: 10).").defineInRange("maxLight", d.maxLight, 1, 16);
		sources = b.comment("Heat sources (2.11) near the water count.").define("sources", d.sources);
		oceanPatchChance = b.comment("Frozen oceans: share of vanilla's freeze rolls that go through in the warm patches that keep",
				"icebergs apart (1 = vanilla rate, 0 = they stay open water).").defineInRange("oceanPatchChance", d.oceanPatchChance, 0, 1);
		b.pop();
	}

	private static ForgeConfigSpec.DoubleValue dbl(ForgeConfigSpec.Builder b, String key, String comment, double def) {
		return b.comment(comment).defineInRange(key, def, 0, 100);
	}

	/** The current numbers; the defaults before the file loads. */
	public FreezeParams params() {
		FreezeParams p = snapshot;
		if (p != null) return p;
		try {
			p = read();
		} catch (IllegalStateException notLoaded) {
			return FreezeParams.DEFAULTS;
		}
		snapshot = p;
		return p;
	}

	void drop() {
		snapshot = null;
	}

	private FreezeParams read() {
		FreezeParams p = new FreezeParams();
		p.enabled = enabled.get();
		p.freezeAt = freezeAt.get();
		p.thawAt = thawAt.get();
		p.freezeChance = freezeChance.get();
		p.thawChance = thawChance.get();
		p.seedOneIn = seedOneIn.get();
		p.seedDepth = seedDepth.get();
		p.maxLight = maxLight.get();
		p.sources = sources.get();
		p.oceanPatchChance = oceanPatchChance.get();
		return p;
	}
}
