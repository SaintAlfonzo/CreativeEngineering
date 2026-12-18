// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;

/**
 * The numbers of phase 5 (plan_cold_sweat.md 2.9 to 2.11; rows temperature #10 to #16, blockrunner #32): water, fluids,
 * wetness, waterskins, heat and cold sources, kegs. Plain fields, no game classes, so {@link HeatRules} runs headless
 * (tools/test_temperature.sh). {@link #DEFAULTS} are the config defaults; {@link HeatConfig} fills a copy from the file.
 * Temperatures are points on the 0 to 100 scale.
 */
public final class HeatParams {

	public static final HeatParams DEFAULTS = new HeatParams();

	// ── water (2.10) ────────────────────────────────────────────────────
	/** Water is this many levels below the biome's seasonal level, never above {@link #waterMax}. */
	public int waterLevelsBelow = 1;
	/** Warmest water (warm's middle). */
	public double waterMax = 67.5;
	/** Biomes whose water is warm (warm oceans). */
	public List<String> warmWaterBiomes = List.of("minecraft:warm_ocean", "minecraft:lukewarm_ocean",
			"minecraft:deep_lukewarm_ocean");
	/** The water a neutral waterskin holds (2.9: chilly water). */
	public double neutralSkin = 32.5;

	// ── fluids (2.10) ───────────────────────────────────────────────────
	/** Lava: the body is at least hot at once and at least burning after this many ticks in it. */
	public int lavaBurningTicks = 20;
	/** Share of a tank's or pipe's pull (a full block of fluid is 1). */
	public double pipeShare = 0.5;
	/** PneumaticCraft heat blocks count once this many kelvin off their ambient (CS-68 machines, row temperature #91). */
	public double pneumaticMinDelta = 10;

	// ── heat and cold sources (2.11) ────────────────────────────────────
	/** Reach in blocks. */
	public int reach = 5;
	/** A source right beside the target pulls this share of the way to its own temperature. */
	public double share = 0.5;
	/** Each wall (full collision block) between source and target keeps this share. */
	public double wall = 0.5;
	/** Water heated from below (2.10): sources under the water count this many times, through blocks. */
	public double belowWater = 3;
	/** Soul flames (2.11, CSD-2) pull toward this from both sides (warm's middle). */
	public double soulTarget = 67.5;
	/** At most this many sources are worked out per reading (the nearest). */
	public int maxSources = 48;
	/** A player who has not moved reuses the last source reading for this many ticks. */
	public int cacheTicks = 40;

	// ── wetness (2.9) ───────────────────────────────────────────────────
	/** Fully wet: this share of the fluid's pull is kept after leaving it (row temperature #142: all of it). */
	public double wetShare = 1;
	/** Water wets by how deep it is, after one second in it (CA-5): ankle deep, one block (waist deep), eyes under = 1. */
	public double wetShallow = 0.25, wetWaist = 0.5;
	/** Water this high on the player counts as one block deep (a full source block is 0.89). */
	public double waistDepth = 0.8;
	/** Rain (CA-5): wetness rainFirst after a second, then evenly to rainMax over rainSeconds. */
	public double rainFirst = 0.25, rainMax = 0.5, rainSeconds = 180;
	/** Seconds to dry fully at freezing (0), comfortable's middle (50) and burning's top (100); linear between. */
	public double drySecondsCold = 600, drySecondsMid = 180, drySecondsHot = 45;
	/** The Nether dries this many times as fast; the End never dries. */
	public double netherDry = 2;

	// ── sticky (blockrunner #32) ────────────────────────────────────────
	public int stickyTicks = 600;
	/** Jump speed kept while sticky (CS-164: honey's 0.5, so no full-block jump). */
	public double stickyJump = 0.5;
	/** Movement speed while sticky and grounded outside a sticky fluid (CS-164), never stacking with a block's slowdown. */
	public double stickySpeed = 0.6;
	/** Share of each tick's motion kept in a sticky fluid (CS-164: close to lava); Sugar Rush moves as in water. */
	public double stickyFluidDrag = 0.5;

	// ── waterskins (2.9) ────────────────────────────────────────────────
	/** One drink moves the body at most this far toward the water's temperature; a pour wets at it. */
	public double drinkPoints = 20;
	/** Each filled waterskin in the hotbar or offhand pulls the surroundings this share toward its water, at most heldMax. */
	public double heldShare = 0.1, heldMax = 0.2;
	/**
	 * Cooking for Blockheads fridge (CS-141, row temperature #88): skins inside cool fridgeCoolPerUpdate points at each
	 * of fridgeUpdatesPerDay fixed times of day, down to fridgeWater (chilly, not freezing); hotter water takes longer.
	 */
	public double fridgeWater = 30, fridgeCoolPerUpdate = 10;
	public int fridgeUpdatesPerDay = 8;

	// ── magma and heated floors (CA-2; rows temperature #120, #134, #146, #158) ──
	/** Magma heats the air up to this many blocks away (first hot, second warm's hot edge, the rest blend to warm's low edge). */
	public int magmaReach = 5;
	/** A floor over magma with at most this many blocks between still heats (0 hot, 1 warm, 2 comfortable). */
	public int floorBlocks = 2;

	// ── rooms (design_temperature_rooms.md, row temperature #136) ──
	public boolean rooms = true;
	/** A space of more blocks of air than this is no room (CA-30: Cold Sweat's largest, the Hearth's). */
	public int roomMaxAir = 12000;
	/** Levels toward comfortable under a roof, and in a room. */
	public double roofLevels = 0.5, roomLevels = 1.25;
	/**
	 * Blocks of air one heater or cooler fills with its whole worth (CA-36: 1000); the Hearth, Boiler and Icebox have Cold
	 * Sweat's own volumes (its config/coldsweat/world.toml).
	 */
	public double roomFullAir = 1000, hearthAir = 12000, boilerAir = 2000, iceboxAir = 2000;
	/** Share of the difference to outside that the walls let through. */
	public double roomExchange = 0.1;

	// ── kegs (2.11) ─────────────────────────────────────────────────────
	/** Fermenting speed at the cold and warm edge of the keg's step. */
	public double kegSlow = 0.75, kegFast = 1.25;
}
