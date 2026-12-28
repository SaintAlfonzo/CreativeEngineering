// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * {@code [temperature.freezing]} in creativeatmosphere-common.toml (plan_cold_sweat.md 2.12 and 11.5, rows temperature #17, #84). Built
 * inside {@link TempConfig}'s {@code [temperature]} table; every default is the matching {@link FreezeParams#DEFAULTS}
 * field.
 */
public final class FreezeConfig {

	private final ForgeConfigSpec.BooleanValue enabled, sources;
	private final ForgeConfigSpec.DoubleValue openAt, coveredAt, freezeChance, thawChance, oceanPatchChance;
	private final ForgeConfigSpec.IntValue maxLight;

	private volatile FreezeParams snapshot;

	FreezeConfig(ForgeConfigSpec.Builder b) {
		FreezeParams d = FreezeParams.DEFAULTS;
		b.comment("Water freezing (2.12, 11.5; Cold Sweat's own freezing and ice drops stay off). Water sources random tick: water",
				"with sky access (its column's top block) freezes where the steady temperature (biome, season, height or",
				"underground, heat sources; no weather or time of day) is at openAt or colder, covered water (below ice, a roof",
				"or leaves; never below open water; oceans never) at coveredAt or colder. Ice touching water thaws above the same",
				"edge, only where the coldest season could freeze.").push("freezing");
		enabled = b.comment("false: only vanilla's (and Serene Seasons') freezing and melting.").define("enabled", d.enabled);
		openAt = dbl(b, "openAt", "Water with sky access freezes at this temperature or colder, its ice thaws above (25 = the top of cold).", d.openAt);
		coveredAt = dbl(b, "coveredAt", "Covered water freezes at this temperature or colder, its ice thaws above (10 = the top of freezing).", d.coveredAt);
		freezeChance = b.comment("Chance per water source random tick to check freezing (0.25: about 4.6 min at randomTickSpeed 3).")
				.defineInRange("freezeChance", d.freezeChance, 0, 1);
		thawChance = b.comment("Chance per random tick of ice touching water to check thawing.")
				.defineInRange("thawChance", d.thawChance, 0, 1);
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
		p.openAt = openAt.get();
		p.coveredAt = coveredAt.get();
		p.freezeChance = freezeChance.get();
		p.thawChance = thawChance.get();
		p.maxLight = maxLight.get();
		p.sources = sources.get();
		p.oceanPatchChance = oceanPatchChance.get();
		return p;
	}
}
