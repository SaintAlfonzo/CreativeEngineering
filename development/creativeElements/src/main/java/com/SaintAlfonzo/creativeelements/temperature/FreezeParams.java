// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

/**
 * Numbers of the pack's water freezing (plan_cold_sweat.md 2.12, row temperature #17), {@code [temperature.freezing]}
 * in creativeelements-common.toml ({@link FreezeConfig}). No Minecraft classes, so the headless harness reads the
 * defaults.
 */
public final class FreezeParams {

	public static final FreezeParams DEFAULTS = new FreezeParams();

	public boolean enabled = true;
	/** Covered water freezes at this temperature or colder (the top of cold, the edge height snow uses). */
	public double freezeAt = 25;
	/** Ice the rule could have made thaws at this temperature or warmer (the top of chilly): the gap is the hysteresis. */
	public double thawAt = 40;
	/** The smallest gap between freezeAt and thawAt; a config with less is widened to this. */
	public double minGap = 5;
	/** Chance per random tick of an ice block that it freezes one covered water neighbor (one random face of six). */
	public double freezeChance = 0.25;
	/** Chance per random tick of a covered ice block touching water that it thaws (one random face of six). */
	public double thawChance = 0.25;
	/** Covered water with no ice beside it: one column per chunk every this many ticks is looked at (0: never). */
	public int seedOneIn = 16;
	/** How far below the column's top block that look goes, in blocks. */
	public int seedDepth = 16;
	/** Water at this block light or brighter never freezes (vanilla: 10). */
	public int maxLight = 10;
	/** Heat sources (2.11) near the water count. */
	public boolean sources = true;
	/** Frozen ocean warm patches: share of vanilla's freeze rolls that go through (1 = vanilla rate, 0 = never). */
	public double oceanPatchChance = 0.25;
}
