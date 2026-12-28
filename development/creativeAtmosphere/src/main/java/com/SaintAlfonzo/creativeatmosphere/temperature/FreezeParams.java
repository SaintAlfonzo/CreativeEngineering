// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * Numbers of the pack's water freezing (plan_cold_sweat.md 2.12 and 11.5, rows temperature #17, #84),
 * {@code [temperature.freezing]} in creativeatmosphere-common.toml ({@link FreezeConfig}). No Minecraft classes, so the
 * headless harness reads the defaults.
 */
public final class FreezeParams {

	public static final FreezeParams DEFAULTS = new FreezeParams();

	public boolean enabled = true;
	/** Water with sky access (the top block of its column) freezes at this temperature or colder and its ice thaws above it (25 = the top of cold). */
	public double openAt = 25;
	/** Covered water (below ice, a roof or leaves) freezes at this temperature or colder and its ice thaws above it (10 = the top of freezing). */
	public double coveredAt = 10;
	/** Chance per random tick of a water source (water random ticks in the pack) that it checks freezing. */
	public double freezeChance = 0.25;
	/** Chance per random tick of an ice block touching water that it checks thawing. */
	public double thawChance = 0.25;
	/** Water at this block light or brighter never freezes (vanilla: 10). */
	public int maxLight = 10;
	/** Heat sources (2.11) near the water count. */
	public boolean sources = true;
	/** Frozen ocean warm patches: share of vanilla's freeze rolls that go through (1 = vanilla rate, 0 = never). */
	public double oceanPatchChance = 0.25;
}
