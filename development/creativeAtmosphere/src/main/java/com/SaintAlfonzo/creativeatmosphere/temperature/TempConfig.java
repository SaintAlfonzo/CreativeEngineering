// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * {@code [temperature]} in creativeatmosphere-common.toml (plan_cold_sweat.md 2.1 to 2.5, EX-11). Every key's default is
 * the matching {@link TempParams#DEFAULTS} field, so the headless harness and the height graph use the shipped numbers.
 * {@link #params()} is the current snapshot, rebuilt after each load or reload of the file.
 */
public final class TempConfig {

	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> edges;
	private final ForgeConfigSpec.DoubleValue levelPoints, celsiusAt0, celsiusAt100;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> temperate, cold, tropical, dry;
	private final ForgeConfigSpec.DoubleValue arid, frozen, extremeCold, seasonless, permanentSpring, permanentSummer,
			permanentAutumn, permanentWinter;
	public final ForgeConfigSpec.ConfigValue<String> extremeColdTag;
	private final ForgeConfigSpec.DoubleValue nether, netherWarm, end;
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> netherWarmBiomes;
	private final ForgeConfigSpec.DoubleValue heightStartY;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> heightTemperate, heightCold, heightFrozen, heightWarm;
	private final ForgeConfigSpec.DoubleValue rain, rainFloor, snow, snowFloor, thunderCold, thunderColdFloor, blizzard,
			blizzardFloor, thunderWarm;
	private final ForgeConfigSpec.DoubleValue night, flatTicks, timeMinY;
	/** [temperature.season] (CS-48, CS-49; rows temperature #65, #66). */
	private final ForgeConfigSpec.BooleanValue snowRegion, dayFluctuation;
	private final ForgeConfigSpec.DoubleValue regionY, regionTopY, regionSnowValue, gradientDays, nightLeadDays, fluctuationShare;
	/** [temperature.precipitation] (CS-197, row temperature #117). */
	private final ForgeConfigSpec.DoubleValue snowLineTemperate, snowLineCold, snowLineFrozen, snowLineWarm, precipDecisionY,
			precipFloorY, snowLayerFloorY;
	private final ForgeConfigSpec.BooleanValue fromSurface;
	private final ForgeConfigSpec.DoubleValue surfaceDepth, lineY, depthTopY, dipY, dipValue, joinY, warmJoin, coolJoin;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> depthShared;
	private final ForgeConfigSpec.ConfigValue<List<? extends String>> caves;
	private final ForgeConfigSpec.DoubleValue bodyPerSecond, snowFactor, skyFactor, bareFactor, fireFactor, lavaFactor,
			powderFactor, armorPiece, warmPiece, minFactor;
	/** [temperature.clothing] (phase 4, row temperature #8). */
	public final ForgeConfigSpec.ConfigValue<String> familyTagPrefix, felsicTag, tooltipStyle;
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> insulationKinds;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> slotShares;
	/** [temperature.clothing] family values (rows temperature #54, #58), levels for a full set. */
	private final ForgeConfigSpec.DoubleValue metalLevels, diamondLevels, boneLevels, shellLevels, netheriteLevels,
			epicLevels, woodenLevels, slimeLow, slimeHigh, comfortableLevels, chillyClothesLevels, coldClothesLevels, warmClothesLevels,
			warmClothesBelowShare, metalRadiant, prismarineWater, insulationPerPoint, insulationMax, thermalLevels;
	/** [temperature.acclimation] (CS-59). */
	private final ForgeConfigSpec.BooleanValue acclimation;
	private final ForgeConfigSpec.DoubleValue acclimationMax, acclimationShare, acclimationDays;
	/** [temperature.food] (row temperature #19). */
	private final ForgeConfigSpec.DoubleValue foodWarm, foodCold, foodWarmCap, foodColdCap, coldSweatBodyPoints;
	private final ForgeConfigSpec.IntValue foodTicks, spicyTicks, spicyDamageTicks, soulSproutSeconds;
	private final ForgeConfigSpec.DoubleValue spicyDamage, immunitySeconds;
	public final ForgeConfigSpec.BooleanValue enabled, coldSweatWorld;
	/** [temperature.effects], [temperature.grace], [temperature.frost] (phase 3). */
	public final EffectConfig effects;
	/** Phase 5: water, fluids, sources, wetness, kegs (HeatConfig). */
	public final HeatConfig heat;
	/** Phase 6: mobs (MobConfig, [temperature.mobs]). */
	public final MobConfig mobs;
	/** Phase 7: water freezing (FreezeConfig, [temperature.freezing]). */
	public final FreezeConfig freezing;

	private volatile TempParams snapshot;

	public TempConfig(ForgeConfigSpec.Builder b) {
		TempParams d = TempParams.DEFAULTS;
		b.comment("Temperature (plan_cold_sweat.md 2.1 to 2.5): one 0 to 100 scale. Level middles with the default edges:",
				"freezing 5, cold 17.5, chilly 32.5, comfortable 50, warm 67.5, hot 82.5, burning 95; 1 level = 15 points.",
				"Server side; read with /elementstemp.").push("temperature");
		enabled = b.comment("false: no pack world temperature and no body drift (Cold Sweat then sees 0 MC everywhere).")
				.define("enabled", true);
		coldSweatWorld = b.comment("true: the pack's world temperature is Cold Sweat's world temperature for players",
				"(modifier creativeatmosphere:world). Restart or rejoin to apply a change.").define("coldSweatWorld", true);

		b.comment("Scale and display (2.1).").push("scale");
		edges = nums(b, "edges", "Upper edges of freezing, cold, chilly, comfortable, warm and hot (burning runs to 100).", d.edges);
		levelPoints = dbl(b, "levelPoints", "Points in one level.", d.levelPoints, 1, 100);
		celsiusAt0 = dbl(b, "celsiusAt0", "Degrees Celsius shown for 0 (also sets Cold Sweat's units: 1 MC = 25 C).", d.celsiusAt0, -500, 500);
		celsiusAt100 = dbl(b, "celsiusAt100", "Degrees Celsius shown for 100.", d.celsiusAt100, -500, 500);
		b.pop();

		b.comment("Biome and season (2.3). Climates are Creative Atmosphere's season types (creativeatmosphere:seasons/*);",
				"lists run by Serene Seasons sub-season from Early Spring (12) or by tropical season from Early Dry (6).").push("climate");
		temperate = nums(b, "temperate", "Temperate, 12 sub-seasons.", d.temperate);
		cold = nums(b, "cold", "Cold (snows Late Autumn to Early Spring), 12 sub-seasons.", d.cold);
		tropical = nums(b, "tropical", "Tropical, 6 tropical seasons (3 dry, 3 wet).", d.tropical);
		dry = nums(b, "dry", "Dry (savannas), 6 tropical seasons.", d.dry);
		arid = dbl(b, "arid", "Arid, all year.", d.arid, 0, 100);
		frozen = dbl(b, "frozen", "Frozen (snows all year).", d.frozen, 0, 100);
		extremeCold = dbl(b, "extremeCold", "Biomes in extremeColdTag (cold mountains, ice spikes).", d.extremeCold, 0, 100);
		extremeColdTag = b.comment("Biome tag of the extreme ice and snow biomes.")
				.define("extremeColdTag", "creativeatmosphere:snow_height/frozen");
		seasonless = dbl(b, "seasonless", "Biomes without a season type.", d.seasonless, 0, 100);
		permanentSpring = dbl(b, "permanentSpring", "Permanent spring islands.", d.permanentSpring, 0, 100);
		permanentSummer = dbl(b, "permanentSummer", "Permanent summer islands.", d.permanentSummer, 0, 100);
		permanentAutumn = dbl(b, "permanentAutumn", "Permanent autumn islands.", d.permanentAutumn, 0, 100);
		permanentWinter = dbl(b, "permanentWinter", "Permanent winter islands.", d.permanentWinter, 0, 100);
		b.pop();

		b.comment("Dimensions (2.2): the Nether and the End set the temperature; height, weather and time do not apply.").push("dimension");
		nether = dbl(b, "nether", "The Nether.", d.nether, 0, 100);
		netherWarm = dbl(b, "netherWarm", "Nether biomes in netherWarmBiomes (the flesh biome).", d.netherWarm, 0, 100);
		netherWarmBiomes = b.comment("Biome ids.").defineList("netherWarmBiomes", List.of("biomesoplenty:visceral_heap"),
				o -> o instanceof String);
		end = dbl(b, "end", "The End.", d.end, 0, 100);
		b.pop();

		b.comment("Height (2.4): cools players and mobs only (CS-197: height never decides rain or snow; see [temperature.precipitation]).",
				"Rows are pairs of [y, offset], y rising, linear from (startY, 0), held above the last.").push("height");
		heightStartY = dbl(b, "startY", "Height starts to cool above this y.", d.heightStartY, -64, 2000);
		heightTemperate = nums(b, "temperate", "Temperate and permanent spring and autumn.", d.heightTemperate);
		heightCold = nums(b, "cold", "Cold season type.", d.heightCold);
		heightFrozen = nums(b, "frozen", "Frozen, extreme cold and permanent winter.", d.heightFrozen);
		heightWarm = nums(b, "warm", "Arid, dry, tropical, permanent summer and seasonless.", d.heightWarm);
		b.pop();

		b.comment("Weather (2.3), only with sky access: an offset and the floor it cannot push below. The coldest rule wins.").push("weather");
		rain = dbl(b, "rain", "Rain falling here.", d.rain, -100, 0);
		rainFloor = dbl(b, "rainFloor", "", d.rainFloor, 0, 100);
		snow = dbl(b, "snow", "Snow falling here.", d.snow, -100, 0);
		snowFloor = dbl(b, "snowFloor", "", d.snowFloor, 0, 100);
		thunderCold = dbl(b, "thunderCold", "Thunder in temperate and colder biomes.", d.thunderCold, -100, 0);
		thunderColdFloor = dbl(b, "thunderColdFloor", "", d.thunderColdFloor, 0, 100);
		blizzard = dbl(b, "blizzard", "Thunder where snow falls.", d.blizzard, -100, 0);
		blizzardFloor = dbl(b, "blizzardFloor", "", d.blizzardFloor, 0, 100);
		thunderWarm = dbl(b, "thunderWarm", "Thunder in arid, dry, tropical and permanent summer biomes, rain or not.", d.thunderWarm, -100, 0);
		b.pop();

		b.comment("Time of day (2.3): not in the Nether or the End, not below minY, not without sky access.").push("time");
		night = dbl(b, "night", "Offset around midnight.", d.night, -100, 100);
		flatTicks = dbl(b, "flatTicks", "Half of the flat stretch around noon and around midnight, in ticks.", d.flatTicks, 0, 6000);
		timeMinY = dbl(b, "minY", "", d.timeMinY, -64, 2000);
		b.pop();

		b.comment("Season gradient, day fluctuation and the snow line region (CS-48, CS-49, CS-138, CS-174).").push("season");
		snowRegion = b.comment("Temperate and cold biomes treat regionY up to their first height snow line (at most regionTopY)",
				"as one region at its average height offset; in their snow season the season value from regionY up is lowered",
				"to regionSnowValue, so winter snows from regionY up. false: the height table alone.")
				.define("snowRegion", d.snowRegion);
		regionY = dbl(b, "regionY", "Bottom of the region.", d.regionY, -64, 320);
		regionTopY = dbl(b, "regionTopY", "Highest the region's top (the first height snow line) may be.", d.regionTopY, -64, 4096);
		regionSnowValue = dbl(b, "regionSnowValue", "Most the season value reads in a snow season from regionY up (cold's top edge snows).", d.regionSnowValue, 0, 100);
		gradientDays = dbl(b, "gradientDays", "Days before and days after each season change over which temperate, cold, tropical and dry values move to the next season's, applied once a day; 0 = one step.", d.gradientDays, 0, 100);
		nightLeadDays = dbl(b, "nightLeadDays", "Nights run this many days ahead in the gradient, so they reach the next value earlier.", d.nightLeadDays, 0, 100);
		dayFluctuation = b.comment("A fluctuation picked at the start of each day and each night, less than halfway to the nearest",
				"neighboring season value or level middle.").define("dayFluctuation", d.dayFluctuation);
		fluctuationShare = dbl(b, "fluctuationShare", "Most share of that distance a pick may reach (below 0.5).", d.fluctuationShare, 0, 0.5);
		b.pop();

		b.comment("Precipitation (CS-197): rain or snow is one answer from the biome's season type: its season value (gradient,",
				"day fluctuation, snow-season lowering) plus the time of day; snow below cold's top edge. Height never decides,",
				"except that from the climate's snowline up it always snows. A cave biome listed in [temperature.underground] caves",
				"takes the surface season's answer where its column is open to the sky at precipDecisionY, else snows when its value",
				"is cold. Biomes that declare no precipitation stay dry (dry and tropical still rain in Mid Wet). Snow with thunder",
				"is a blizzard, the same in every biome and season.")
				.push("precipitation");
		snowLineTemperate = dbl(b, "snowLineTemperate", "Always snow from this y up: temperate and permanent spring and autumn.", d.snowLineTemperate, -64, 4096);
		snowLineCold = dbl(b, "snowLineCold", "Always snow from this y up: cold season type.", d.snowLineCold, -64, 4096);
		snowLineFrozen = dbl(b, "snowLineFrozen", "Always snow from this y up: frozen, extreme cold and permanent winter.", d.snowLineFrozen, -64, 4096);
		snowLineWarm = dbl(b, "snowLineWarm", "Always snow from this y up: arid, dry, tropical, permanent summer and seasonless.", d.snowLineWarm, -64, 4096);
		precipDecisionY = dbl(b, "decisionY", "Below this y (open pits) rain or snow is what falls at this y in the column.", d.precipDecisionY, -64, 320);
		precipFloorY = dbl(b, "floorY", "Nothing falls below this y.", d.precipFloorY, -64, 320);
		snowLayerFloorY = dbl(b, "snowLayerFloorY", "Snowfall places no snow layers below this y.", d.snowLayerFloorY, -64, 320);
		b.pop();

		b.comment("Underground (2.5).").push("underground");
		fromSurface = b.comment("true: underground starts surfaceDepth below the chunk's surface (averaged per chunk, saved",
				"before features generate); false: below lineY.").define("fromSurface", d.fromSurface);
		surfaceDepth = dbl(b, "surfaceDepth", "", d.surfaceDepth, 0, 256);
		lineY = dbl(b, "lineY", "", d.lineY, -64, 320);
		depthTopY = dbl(b, "depthTopY", "Depth curves start here, at the biome's season temperature.", d.depthTopY, -64, 320);
		dipY = dbl(b, "dipY", "Comfortable surfaces dip to dipValue here.", d.dipY, -64, 320);
		dipValue = dbl(b, "dipValue", "", d.dipValue, 0, 100);
		joinY = dbl(b, "joinY", "All curves meet here: warmJoin for surfaces warmer than comfortable, coolJoin otherwise.", d.joinY, -64, 320);
		warmJoin = dbl(b, "warmJoin", "", d.warmJoin, 0, 100);
		coolJoin = dbl(b, "coolJoin", "", d.coolJoin, 0, 100);
		depthShared = nums(b, "shared", "Below joinY: pairs of [y, value], y falling; held below the last.", d.depthShared);
		caves = b.comment("Cave biomes that set the temperature, \"biome_id=value\"; \"biome_id=depth\" goes by depth. Rain or",
				"snow in a listed cave open to the sky at precipDecisionY follows the surface season, else its value (snow when",
				"cold, rain at depth); every cave biome should be listed,",
				"an unlisted one keeps Serene Seasons' answer (CS-208). Unlisted biomes go by depth.")
				.defineList("caves", TempParams.caveLines(d.caves), o -> o instanceof String s && s.indexOf('=') > 0);
		b.pop();

		b.comment("Body temperature drift (EX-11): toward the surroundings at perSecond points a second, times the factors.").push("body");
		bodyPerSecond = dbl(b, "perSecond", "1 = one level per 15 seconds.", d.bodyPerSecond, 0, 100);
		snowFactor = dbl(b, "snowFactor", "Standing in snow or a fluid.", d.snowFactor, 0, 10);
		powderFactor = dbl(b, "powderFactor", "In powder snow (in place of snowFactor).", d.powderFactor, 0, 100);
		fireFactor = dbl(b, "fireFactor", "On fire.", d.fireFactor, 0, 100);
		lavaFactor = dbl(b, "lavaFactor", "In lava (in place of fireFactor).", d.lavaFactor, 0, 100);
		skyFactor = dbl(b, "skyFactor", "Sky access.", d.skyFactor, 0, 10);
		bareFactor = dbl(b, "bareFactor", "No armor at all.", d.bareFactor, 0, 10);
		armorPiece = dbl(b, "armorPiece", "Share slower per worn armor piece (4 pieces = 40%).", d.armorPiece, 0, 1);
		warmPiece = dbl(b, "warmPiece", "Share slower per warming clothing piece (warm_chilly, warm_cold), in place of armorPiece.", d.warmPiece, 0, 1);
		minFactor = dbl(b, "minFactor", "Never slower than this share.", d.minFactor, 0, 1);
		b.pop();

		b.comment("Armor families (cold_sweat_clothing_families.md section 3, CS-107): each worn piece is in one family, from the",
				"item tag <familyTagPrefix><family>; values are levels for a full set, each piece a share (slotShares). Each family",
				"acts only while the surroundings are in its range and is clamped by its cap. Order: environment and blocks,",
				"armor, insulation, Warmth and Frigidness, foods. A Cosmetic Armor Reworked slot overrides the real slot (CS-61).").push("clothing");
		familyTagPrefix = b.comment("Item tag prefix of the families: metal, netherite, epic, dragon, bone, diamond, prismarine,",
				"wooden, cardboard, slime, comfortable, warm_chilly, warm_cold, cool, sun_hat, shell, hats, elytra.")
				.define("familyTagPrefix", "creativeatmosphere:clothing/");
		felsicTag = b.comment("Felsic: a full set keeps the body from falling past chilly (row temperature #90).")
				.define("felsicTag", "creativeatmosphere:clothing/felsic");
		slotShares = nums(b, "slotShares", "Share of a full set per piece: head, chest, legs, feet.", d.slotShares);
		metalLevels = dbl(b, "metal", "Metal: levels cooler, from mid-hot down to the freezing edge.", d.metalLevels, 0, 10);
		metalRadiant = dbl(b, "metalRadiant", "Metal: heat source warming is scaled by this for a full set.", d.metalRadiant, 0, 1);
		diamondLevels = dbl(b, "diamond", "Diamond: levels cooler, from mid-hot down to the freezing edge.", d.diamondLevels, 0, 10);
		boneLevels = dbl(b, "bone", "Bone: levels cooler everywhere.", d.boneLevels, 0, 10);
		shellLevels = dbl(b, "shell", "Shell: levels cooler everywhere.", d.shellLevels, 0, 10);
		netheriteLevels = dbl(b, "netherite", "Netherite: levels toward comfortable's middle, never past it.", d.netheriteLevels, 0, 10);
		epicLevels = dbl(b, "epic", "Epic (and partial dragon sets): levels toward comfortable's middle.", d.epicLevels, 0, 10);
		woodenLevels = dbl(b, "wooden", "Wooden: levels toward the middle, below chilly's cold edge and above warm's hot edge.", d.woodenLevels, 0, 10);
		slimeLow = dbl(b, "slimeLow", "Slime: levels warmer from mid-cold to mid-comfortable.", d.slimeLow, 0, 10);
		slimeHigh = dbl(b, "slimeHigh", "Slime: levels warmer from warm's hot edge up (never into burning).", d.slimeHigh, 0, 10);
		comfortableLevels = dbl(b, "comfortable", "Comfortable equipment (CS-194): levels toward comfortable's middle from either side, never past it.", d.comfortableLevels, 0, 10);
		chillyClothesLevels = dbl(b, "clothesChilly", "Warm clothing for chilly weather: levels warmer, up to warm's hot edge.", d.chillyClothesLevels, 0, 10);
		coldClothesLevels = dbl(b, "clothingCold", "Warm clothing for cold weather: levels warmer, up to hot's burning edge.", d.coldClothesLevels, 0, 10);
		warmClothesLevels = dbl(b, "clothingWarm", "Cool clothing: levels cooler, down to chilly's cold edge (sun hats: in heat only, down to the middle).", d.warmClothesLevels, 0, 10);
		warmClothesBelowShare = dbl(b, "clothingWarmBelow", "Cool clothing below comfortable's middle: this share of it.", d.warmClothesBelowShare, 0, 1);
		prismarineWater = dbl(b, "prismarineWater", "Prismarine: share of the water and rain effect a full set takes away.", d.prismarineWater, 0, 1);
		insulationPerPoint = dbl(b, "insulationPerPoint", "Cold Sweat curio insulation: levels per point (sewn insulation is by kind since row temperature #55).",
				d.insulationPerPoint, 0, 10);
		insulationMax = dbl(b, "insulationMax", "Insulation: most levels per side, toward comfortable's middle.", d.insulationMax, 0, 10);
		insulationKinds = b.comment("Insulation kinds sewn at the sewing table (row temperature #55, families doc 3d): kind|side|setBonus|insulators|madeOf|returns.",
				"side: heat, cold, both or immune (dragon scales: the piece counts as dragon armor). setBonus: levels for four",
				"insulated pieces, each piece its slotShares share. A kind's items are the item tag creativeatmosphere:insulation/<kind>",
				"(CS-133); insulators adds more (blank in the shipped lines). insulators and madeOf: item ids, #tags or",
				"namespace:prefix*, space separated; madeOf armor cannot take its own kind. returns: the item unsewing gives back (blank: the sewn item).",
				"Cost: 2 items, 4 for a chestplate. Dragon armor cannot be insulated.")
				.defineList("insulationKinds", InsulationKinds.DEFAULT_LINES, InsulationKinds::valid);
		thermalLevels = dbl(b, "thermal", "Warmth and Frigidness (Hearth, Boiler, Icebox): flat levels, capped at warm and chilly.",
				d.thermalLevels, 0, 10);
		tooltipStyle = b.comment("Temperature tooltips on armor, insulation and food (row temperature #57): exact (degrees in the",
				"player's unit, a piece's own share) or simple (raises, lowers, keeps comfortable). Server side: sent to players on join.")
				.defineInList("tooltipStyle", "exact", java.util.Arrays.asList("exact", "simple"));
		b.pop();

		b.comment("Acclimation (CS-59): every level edge moves toward where the player lives, over a few in-game days. Shown on",
				"the Thermometer. Kept through death.").push("acclimation");
		acclimation = b.define("enabled", d.acclimation);
		acclimationMax = dbl(b, "max", "Most the edges move, in points (15 = 1 level).", d.acclimationMax, 0, 100);
		acclimationShare = dbl(b, "share", "Share of (surroundings - comfortable's middle) the edges move toward.", d.acclimationShare, 0, 10);
		acclimationDays = dbl(b, "days", "In-game days to move from 0 to max.", d.acclimationDays, 0, 1000);
		b.pop();

		b.comment("Food (2.13): items in #creativeatmosphere:food/warm, food/cold and food/spicy, and Cold Sweat's own food",
				"temperatures. In points (15 = 1 level).").push("food");
		foodWarm = dbl(b, "warm", "Warm food (Warmed): up this much while it lasts, never past warmCap.", d.foodWarm, 0, 100);
		foodCold = dbl(b, "cold", "Cold food (Chilled): down this much while it lasts, never past coldCap.", d.foodCold, 0, 100);
		foodWarmCap = dbl(b, "warmCap", "Warm food warms no further than this (0 to 100 scale).", d.foodWarmCap, 0, 100);
		foodColdCap = dbl(b, "coldCap", "Cold food cools no further than this (0 to 100 scale).", d.foodColdCap, 0, 100);
		foodTicks = b.comment("How long it lasts, ticks (3600 = 3 minutes).").defineInRange("ticks", d.foodTicks, 1, 1_000_000);
		spicyTicks = b.comment("Spicy food: how long Spicy lasts, ticks (600 = 30 s). The body rises to the middle of hot by its end; fire,",
				"lava and heatstroke do no damage meanwhile.").defineInRange("spicyTicks", d.spicyTicks, 1, 1_000_000);
		spicyDamage = dbl(b, "spicyDamage", "Spicy: damage each time it burns, in health points (1 = half a heart), past armor and shields.",
				d.spicyDamage, 0, 100);
		spicyDamageTicks = b.comment("Spicy: ticks between two burns (60 = 3 s).").defineInRange("spicyDamageTicks", d.spicyDamageTicks, 10, 1200);
		coldSweatBodyPoints = dbl(b, "coldSweatBodyPoints", "Cold Sweat body units (-100 to 100) to points, for its waterskins and foods.",
				d.coldSweatBodyPoints, 0, 10);
		soulSproutSeconds = b.comment("Soul sprout (CS-195): its pull toward warm's middle runs over this many seconds (0 = at once).")
				.defineInRange("soulSproutSeconds", d.soulSproutSeconds, 0, 600);
		b.pop();

		b.comment("Frost Immunity keeps a player's body at the middle of chilly or warmer, Fire Resistance at the middle of warm or",
				"cooler (not while Spicy).").push("immunity");
		immunitySeconds = dbl(b, "secondsPerLevel", "A body already past that limit comes back one level in this many seconds.", d.immunitySeconds, 0.05, 600);
		b.pop();

		effects = new EffectConfig(b);
		heat = new HeatConfig(b);
		mobs = new MobConfig(b);
		freezing = new FreezeConfig(b);

		b.pop(); // temperature
	}

	private static ForgeConfigSpec.DoubleValue dbl(ForgeConfigSpec.Builder b, String key, String comment, double def,
			double min, double max) {
		return (comment.isEmpty() ? b : b.comment(comment)).defineInRange(key, def, min, max);
	}

	private static ForgeConfigSpec.ConfigValue<List<? extends Number>> nums(ForgeConfigSpec.Builder b, String key,
			String comment, double[] def) {
		List<Double> list = Arrays.stream(def).boxed().toList();
		return b.comment(comment).defineList(key, list, o -> o instanceof Number);
	}

	private static double[] arr(ForgeConfigSpec.ConfigValue<List<? extends Number>> v) {
		return v.get().stream().mapToDouble(Number::doubleValue).toArray();
	}

	/** The current numbers. Safe to call from any thread; before the file loads, the defaults. */
	public TempParams params() {
		TempParams p = snapshot;
		if (p != null) return p;
		try {
			p = build();
		} catch (IllegalStateException notLoaded) {
			return TempParams.DEFAULTS;
		}
		snapshot = p;
		return p;
	}

	private TempParams build() {
		TempParams p = new TempParams();
		double[] e = arr(edges);
		if (e.length == 6) p.edges = e;
		else CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.scale] edges needs 6 numbers; using the defaults");
		p.levelPoints = levelPoints.get();
		p.celsiusAt0 = celsiusAt0.get();
		p.celsiusAt100 = celsiusAt100.get();
		if (p.celsiusAt100 == p.celsiusAt0) p.celsiusAt100 = p.celsiusAt0 + 1;
		p.temperate = arr(temperate);
		p.cold = arr(cold);
		p.tropical = arr(tropical);
		p.dry = arr(dry);
		p.arid = arid.get();
		p.frozen = frozen.get();
		p.extremeCold = extremeCold.get();
		p.seasonless = seasonless.get();
		p.permanentSpring = permanentSpring.get();
		p.permanentSummer = permanentSummer.get();
		p.permanentAutumn = permanentAutumn.get();
		p.permanentWinter = permanentWinter.get();
		p.nether = nether.get();
		p.netherWarm = netherWarm.get();
		p.end = end.get();
		p.heightStartY = heightStartY.get();
		p.heightTemperate = arr(heightTemperate);
		p.heightCold = arr(heightCold);
		p.heightFrozen = arr(heightFrozen);
		p.heightWarm = arr(heightWarm);
		p.rain = rain.get();
		p.rainFloor = rainFloor.get();
		p.snow = snow.get();
		p.snowFloor = snowFloor.get();
		p.thunderCold = thunderCold.get();
		p.thunderColdFloor = thunderColdFloor.get();
		p.blizzard = blizzard.get();
		p.blizzardFloor = blizzardFloor.get();
		p.thunderWarm = thunderWarm.get();
		p.night = night.get();
		p.flatTicks = flatTicks.get();
		p.timeMinY = timeMinY.get();
		p.snowRegion = snowRegion.get();
		p.regionY = regionY.get();
		p.regionTopY = regionTopY.get();
		p.regionSnowValue = regionSnowValue.get();
		p.gradientDays = gradientDays.get();
		p.nightLeadDays = nightLeadDays.get();
		p.dayFluctuation = dayFluctuation.get();
		p.fluctuationShare = fluctuationShare.get();
		p.snowLineTemperate = snowLineTemperate.get();
		p.snowLineCold = snowLineCold.get();
		p.snowLineFrozen = snowLineFrozen.get();
		p.snowLineWarm = snowLineWarm.get();
		p.precipDecisionY = precipDecisionY.get();
		p.precipFloorY = precipFloorY.get();
		p.snowLayerFloorY = snowLayerFloorY.get();
		p.fromSurface = fromSurface.get();
		p.surfaceDepth = surfaceDepth.get();
		p.lineY = lineY.get();
		p.depthTopY = depthTopY.get();
		p.dipY = dipY.get();
		p.dipValue = dipValue.get();
		p.joinY = joinY.get();
		p.warmJoin = warmJoin.get();
		p.coolJoin = coolJoin.get();
		p.depthShared = arr(depthShared);
		List<String> bad = new ArrayList<>();
		p.caves = TempParams.parseCaves(caves.get(), bad);
		if (!bad.isEmpty()) CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.underground] caves: skipped {}", bad);
		p.bodyPerSecond = bodyPerSecond.get();
		p.snowFactor = snowFactor.get();
		p.skyFactor = skyFactor.get();
		p.bareFactor = bareFactor.get();
		p.armorPiece = armorPiece.get();
		p.warmPiece = warmPiece.get();
		p.fireFactor = fireFactor.get();
		p.lavaFactor = lavaFactor.get();
		p.powderFactor = powderFactor.get();
		p.minFactor = minFactor.get();
		double[] shares = arr(slotShares);
		if (shares.length == 4) p.slotShares = shares;
		else CreativeAtmosphere.LOGGER.warn("[creativeatmosphere] [temperature.clothing] slotShares needs 4 numbers; using the defaults");
		p.metalLevels = metalLevels.get();
		p.metalRadiant = metalRadiant.get();
		p.diamondLevels = diamondLevels.get();
		p.boneLevels = boneLevels.get();
		p.shellLevels = shellLevels.get();
		p.netheriteLevels = netheriteLevels.get();
		p.epicLevels = epicLevels.get();
		p.woodenLevels = woodenLevels.get();
		p.slimeLow = slimeLow.get();
		p.slimeHigh = slimeHigh.get();
		p.comfortableLevels = comfortableLevels.get();
		p.chillyClothesLevels = chillyClothesLevels.get();
		p.coldClothesLevels = coldClothesLevels.get();
		p.warmClothesLevels = warmClothesLevels.get();
		p.warmClothesBelowShare = warmClothesBelowShare.get();
		p.prismarineWater = prismarineWater.get();
		p.insulationPerPoint = insulationPerPoint.get();
		p.insulationMax = insulationMax.get();
		p.thermalLevels = thermalLevels.get();
		p.acclimation = acclimation.get();
		p.acclimationMax = acclimationMax.get();
		p.acclimationShare = acclimationShare.get();
		p.acclimationDays = acclimationDays.get();
		p.foodWarm = foodWarm.get();
		p.foodCold = foodCold.get();
		p.foodWarmCap = foodWarmCap.get();
		p.foodColdCap = foodColdCap.get();
		p.foodTicks = foodTicks.get();
		p.spicyTicks = spicyTicks.get();
		p.spicyDamageTicks = spicyDamageTicks.get();
		p.spicyDamage = spicyDamage.get();
		p.immunitySeconds = immunitySeconds.get();
		p.coldSweatBodyPoints = coldSweatBodyPoints.get();
		p.soulSproutSeconds = soulSproutSeconds.get();
		return p;
	}

	/** MOD bus: the snapshot follows the file (load, Forge's watcher and /cdevreload elements). */
	public void onConfig(ModConfigEvent event) {
		if (event.getConfig().getSpec() == com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig.SPEC) {
			snapshot = null;
			effects.drop();
			heat.drop();
			mobs.drop();
			freezing.drop();
			WorldTemperature.onConfig();
			Rooms.onConfig();
			Precipitation.onConfig();
		}
	}
}
