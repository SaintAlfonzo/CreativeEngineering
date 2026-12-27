// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Every number of the temperature rules (plan_cold_sweat.md 2.1 to 2.5 and EX-11), on the 0 to 100 scale unless noted.
 * The defaults here ARE the config defaults: AtmosphereConfig.Temperature defines its keys from {@link #DEFAULTS} and
 * fills a new TempParams from the file ({@code TempConfig.params()}), and the headless harness and the height graph
 * (tools/temperature_test) read the same defaults. Pure Java, no Minecraft classes.
 *
 * Level middles with the default edges: freezing 5, cold 17.5, chilly 32.5, comfortable 50, warm 67.5, hot 82.5,
 * burning 95. One level is 15 points.
 */
public final class TempParams {

	public static final double MIN = 0, MAX = 100;
	public static final TempParams DEFAULTS = new TempParams();

	// ── scale (2.1) ─────────────────────────────────────────────────────
	/** Upper edges of freezing, cold, chilly, comfortable, warm, hot (burning runs to 100). */
	public double[] edges = {10, 25, 40, 60, 75, 90};
	/** "1 level" in points. */
	public double levelPoints = 15;
	/** Celsius at scale 0 and 100 (display, and Cold Sweat's units). Default: 25 = 0 C, 50 = 20 C. */
	public double celsiusAt0 = -20, celsiusAt100 = 60;

	// ── biome and season (2.3) ──────────────────────────────────────────
	/** Temperate: per Serene Seasons sub-season, Early Spring first. Spring and autumn comfortable, summer warm, winter chilly. */
	public double[] temperate = {50, 50, 50, 67.5, 67.5, 67.5, 50, 50, 50, 32.5, 32.5, 32.5};
	/** Cold (snows Late Autumn to Early Spring): cold while it snows, comfortable in summer, chilly otherwise. */
	public double[] cold = {17.5, 32.5, 32.5, 50, 50, 50, 32.5, 32.5, 17.5, 17.5, 17.5, 17.5};
	/** Tropical, per tropical season (Early, Mid, Late Dry, then Early, Mid, Late Wet): hot, warm in the dry season. */
	public double[] tropical = {67.5, 67.5, 67.5, 82.5, 82.5, 82.5};
	/** Dry (savannas), per tropical season: warm, hot in the wet season. */
	public double[] dry = {67.5, 67.5, 67.5, 82.5, 82.5, 82.5};
	public double arid = 82.5;
	/** Frozen season type (snows all year): cold. */
	public double frozen = 17.5;
	/** Cold mountains, ice spikes and the other extreme ice and snow biomes (biome tag extremeColdTag): freezing. */
	public double extremeCold = 5;
	/** Biomes without a season type. */
	public double seasonless = 50;
	/** Permanent-season islands, by their own season. */
	public double permanentSpring = 50, permanentSummer = 67.5, permanentAutumn = 50, permanentWinter = 17.5;

	// ── dimension (2.2 factor 1) ────────────────────────────────────────
	public double nether = 82.5, netherWarm = 67.5, end = 17.5;

	// ── height (2.4) ────────────────────────────────────────────────────
	/** Height starts to cool here. */
	public double heightStartY = 64;
	/**
	 * Per height row: pairs of (y, offset in points), y rising; linear between, held above the last. Temperate: chilly
	 * at y192, cold at the build limit (320), freezing 64 above it.
	 */
	public double[] heightTemperate = {192, -15, 320, -30, 384, -45};
	/** Cold season type (the plan's "Chilly" row): cold at y192, freezing above the build limit (*reading*: +64). */
	public double[] heightCold = {192, -15, 384, -30};
	/** Frozen season type (the plan's "Cold" row): freezing at y192. */
	public double[] heightFrozen = {192, -15};
	/** Arid, dry, tropical, seasonless: chilly at the build limit, cold 128 above, freezing 256 above (EX-13). */
	public double[] heightWarm = {320, -45, 448, -60, 576, -75};

	// ── weather (2.3), only with sky access; offset and the floor it cannot push below ──
	public double rain = -15, rainFloor = 10;
	public double snow = -15, snowFloor = 0;
	public double thunderCold = -30, thunderColdFloor = 10;
	public double blizzard = -30, blizzardFloor = 0;
	public double thunderWarm = -15;

	// ── time of day (2.3) ───────────────────────────────────────────────
	/** At midnight; a quarter of the day around noon is 0, a quarter around midnight is this, smooth between. */
	public double night = -15;
	/** Half of each flat quarter, in ticks (3000 = a quarter of the 24000-tick day). */
	public double flatTicks = 3000;
	/** No time of day below this y. */
	public double timeMinY = 48;

	/**
	 * Snow line region (CS-48, CS-138, CS-174; row temperature #65): temperate and cold biomes treat regionY up to their
	 * first height snow line (the lowest y where their coldest season plus height is cold, at most regionTopY) as one
	 * region at the average height offset. In their snow season (the sub-seasons at their coldest value) the season
	 * value from regionY up is lowered to regionSnowValue, so winter snows from regionY up; height cooling stays static
	 * and adds on top. Off: the height table alone, as before.
	 */
	public boolean snowRegion = true;
	/** regionSnowValue sits just under cold's top edge (25), so a snow season reads cold on the HUD as it snows (CS-197). */
	public double regionY = 48, regionTopY = 64, regionSnowValue = 24.9;
	/**
	 * Season gradient (CS-49, CS-138; rows temperature #66, #108): temperate, cold, tropical (wet) and dry season values
	 * move to the next season's over gradientDays before and gradientDays after each change, applied once a day (the
	 * day's value is read at its middle); nights run nightLeadDays ahead, so they reach the next value earlier. 0 days:
	 * one step.
	 */
	public double gradientDays = 3, nightLeadDays = 1;
	/**
	 * Day fluctuation (CS-138, row temperature #107): a value picked at the start of each day and each night, at most
	 * fluctuationShare of the way to the nearest neighboring season value or temperature level middle (less than halfway).
	 * In a snow season it never lifts the value past regionSnowValue (winter keeps snowing from regionY).
	 */
	public boolean dayFluctuation = true;
	public double fluctuationShare = 0.25;

	// ── precipitation (CS-197, row temperature #117) ────────────────────
	/**
	 * Fixed height snowlines per height row (plan_cold_sweat.md 2.4, the "Cold at" column): from this y up precipitation
	 * is always snow, whatever the season. Temperate y320 (the build limit), cold y192, frozen everywhere, warm (arid, dry,
	 * tropical, seasonless) y448. Below it the one bool decides: the season value (gradient, day fluctuation, snow-season
	 * lowering) plus the time of day, snow under cold's top edge; height never decides.
	 */
	public double snowLineTemperate = 320, snowLineCold = 192, snowLineFrozen = -64, snowLineWarm = 448;
	/**
	 * Pits (CS-197): rain or snow below precipDecisionY is what falls at precipDecisionY in the column; it keeps
	 * falling down to precipFloorY (nothing falls below) and places snow layers down to snowLayerFloorY.
	 */
	public double precipDecisionY = 48, precipFloorY = 16, snowLayerFloorY = 32;

	/** Per climate (ordinal): the snow line y and the region's average height offset; worked out once per snapshot. */
	transient double[] regionLines, regionOffsets;

	// ── underground (2.5) ───────────────────────────────────────────────
	/** true: underground starts surfaceDepth below the chunk's surface; false: below lineY. */
	public boolean fromSurface = true;
	public double surfaceDepth = 16;
	public double lineY = 48;
	/** The depth curves start here (the surface value) ... */
	public double depthTopY = 48;
	/** ... comfortable surfaces dip to the middle of chilly at dipY ... */
	public double dipY = 32, dipValue = 32.5;
	/** ... and every curve meets at joinY: the warm edge of comfortable for warmer surfaces, its cold edge otherwise. */
	public double joinY = -16, warmJoin = 60, coolJoin = 40;
	/** Then the shared part, pairs of (y, value), y falling: the edge of warm, of hot, of burning. Held below. */
	public double[] depthShared = {-32, 60, -48, 75, -64, 90};
	/** Cave biomes that set the temperature (biome id -> value). Unlisted cave biomes go by depth. */
	public Map<String, Double> caves = defaultCaves();

	// ── body drift (EX-11) ──────────────────────────────────────────────
	/** Base speed toward the surroundings: 1 level per 15 s. */
	public double bodyPerSecond = 1.0;
	/** Multipliers that speed it up: standing in snow or a fluid, sky access, no armor at all (CS-52). */
	public double snowFactor = 1.5, skyFactor = 1.25, bareFactor = 1.25;
	/** On fire, in lava, in powder snow (row temperature #59: burning very fast, lava extremely fast, freezing fast). */
	public double fireFactor = 6.0, lavaFactor = 12.0, powderFactor = 3.0;
	/** Each worn armor piece slows it by this share (4 = 40%), a warming clothing piece more (CS-52). */
	public double armorPiece = 0.10, warmPiece = 0.15;
	/** Never slower than this share of the base. */
	public double minFactor = 0.2;

	// ── clothing (2.7, row temperature #8), in levels for a full set ────
	/** Share of a full set per piece: head, chest, legs, feet. */
	public double[] slotShares = {0.25, 0.25, 0.25, 0.25};
	/** Armor families (families doc section 3, CS-107), full-set levels; each family acts in its own range and cap. */
	public double metalLevels = 1.0, diamondLevels = 2.0, boneLevels = 0.5, shellLevels = 0.5;
	/** Netherite and epic (Botania, echo, felsic, PneumaticCraft, Thermoweave): toward comfortable's middle, never past it. */
	public double netheriteLevels = 2.0, epicLevels = 3.0;
	/** Wooden: toward the middle from chilly's cold edge down and from warm's hot edge up. */
	public double woodenLevels = 0.5;
	/** Slime: +slimeLow from mid-cold, easing in 5 steps from mid-comfortable to +slimeHigh at warm's hot edge. */
	public double slimeLow = 1.0, slimeHigh = 2.0;
	/**
	 * Comfortable equipment (CS-194: Wardrobe aprons, desert-style Simple Hats): toward comfortable's middle from either
	 * side, never past it; warm and cool clothing do 1.5x on their own side.
	 */
	public double comfortableLevels = 1.0;
	/** Warm clothing for chilly weather (robes, earmuffs; up to warm's hot edge) and for cold weather (up to hot's burning edge). */
	public double chillyClothesLevels = 1.5, coldClothesLevels = 2.5;
	/** Cool clothing: cools by this much (sun hats too, in heat only), this share of it below comfortable's middle. */
	public double warmClothesLevels = 1.5, warmClothesBelowShare = 0.5;
	/** Metal: the warming of heat source blocks is scaled by this for a full set (radiant heat reflected). */
	public double metalRadiant = 0.35;
	/** Metal in the cold never takes the surroundings below this by itself (CS-166). */
	public double metalColdFloor = 10;
	/** Prismarine: share of the water and rain effect a full set takes away (25% per piece). */
	public double prismarineWater = 1.0;
	/** Cold Sweat insulation (sewn insulators, curios, its own insulating armor list): levels per point, and the most. */
	public double insulationPerPoint = 0.04, insulationMax = 2.0;
	/** Warmth and Frigidness (Hearth, Boiler, Icebox, foods; CS-108): flat levels, capped at warm and chilly. */
	public double thermalLevels = 2.5;
	// ── acclimation (CS-59) ─────────────────────────────────────────────
	public boolean acclimation = true;
	/** Most a body's level edges move toward where it lives, in points (per-entity caps can be set through the API). */
	public double acclimationMax = 10;
	/** Share of (surroundings - comfortable middle) the edges move toward. */
	public double acclimationShare = 0.5;
	/** In-game days to move from 0 to the most (20 real minutes each). */
	public double acclimationDays = 3;

	// ── food (2.13, row temperature #19), in points ─────────────────────
	/** Warm foods: up, never past foodWarmCap; cold foods: down, never past foodColdCap (temperature #174). */
	public double foodWarm = 15, foodCold = 15, foodWarmCap = 65, foodColdCap = 35;
	/** How long a food's temperature lasts, ticks (3 minutes). */
	public int foodTicks = 3600;
	/**
	 * Spicy food (CA-15, CA-16; row temperature #130): Spicy for spicyTicks; every spicyDamageTicks of it spicyDamage health
	 * points (half a heart), past armor and shields. Fire and heat do no harm meanwhile, and the body rises to mid hot.
	 */
	public int spicyTicks = 600, spicyDamageTicks = 60;
	public double spicyDamage = 1.0;
	/** Seconds per level that Frost Immunity and Fire Resistance bring a body back with that is past their limit (CA-17). */
	public double immunitySeconds = 2.0;
	/** Cold Sweat body units (-100 to 100) to points, for its waterskins and foods. */
	public double coldSweatBodyPoints = 0.5;
	/** The soul sprout's pull toward warm's middle runs over this many seconds (CS-195; 0 = at once). */
	public int soulSproutSeconds = 15;

	static Map<String, Double> defaultCaves() {
		Map<String, Double> m = new LinkedHashMap<>();
		m.put("minecraft:lush_caves", 67.5);
		m.put("terralith:cave/underground_jungle", 67.5);
		m.put("minecraft:dripstone_caves", 32.5);
		m.put("terralith:cave/deep_caves", 32.5);
		m.put("minecraft:deep_dark", 32.5);
		m.put("terralith:cave/ice_caves", 17.5);
		m.put("terralith:cave/frostfire_caves", 17.5);
		m.put("terralith:cave/desert_caves", 82.5);
		m.put("terralith:cave/thermal_caves", 82.5);
		m.put("terralith:cave/mantle_caves", 95.0);
		// 26.4's ice caves (Frostbitten Backport) like Terralith's (CS-208)
		m.put("frostbittenbackport:ice_caves", 17.5);
		// Terralith's fungal caves are temperate (CS-214)
		m.put("terralith:cave/fungal_caves", 50.0);
		// plan 2.5: by depth; listed so rain or snow follows the cave rule, never Serene Seasons (CS-208)
		for (String id : new String[] {"andesite_caves", "diorite_caves", "granite_caves", "tuff_caves",
				"infested_caves", "crystal_caves"})
			m.put("terralith:cave/" + id, DEPTH);
		return m;
	}

	/**
	 * A cave biome whose temperature goes by depth (plan 2.5) but which is still a cave for rain or snow (CS-208): open
	 * to the sky at precipDecisionY it takes the surface season's answer, covered it rains (CS-214). Written {@code id=depth} in the config list.
	 */
	public static final double DEPTH = Double.NaN;

	/** "id=value" lines for the config list ("id=depth" for {@link #DEPTH}). */
	public static List<String> caveLines(Map<String, Double> caves) {
		return caves.entrySet().stream()
				.map(e -> e.getKey() + "=" + (Double.isNaN(e.getValue()) ? "depth" : e.getValue().toString())).toList();
	}

	/** Parses "id=value" lines; bad lines are skipped and returned in {@code bad}. */
	public static Map<String, Double> parseCaves(List<? extends String> lines, List<String> bad) {
		Map<String, Double> m = new LinkedHashMap<>();
		for (String line : lines) {
			int eq = line.indexOf('=');
			try {
				if (eq <= 0) throw new NumberFormatException();
				String v = line.substring(eq + 1).trim();
				m.put(line.substring(0, eq).trim(), v.equalsIgnoreCase("depth") ? DEPTH : Double.parseDouble(v));
			} catch (NumberFormatException e) {
				bad.add(line);
			}
		}
		return m;
	}
}
