// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.SaintAlfonzo.creativeelements.CreativeElements;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

/**
 * {@code [temperature]} in creativeelements-common.toml (plan_cold_sweat.md 2.1 to 2.5, EX-11). Every key's default is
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
	private final ForgeConfigSpec.BooleanValue fromSurface;
	private final ForgeConfigSpec.DoubleValue surfaceDepth, lineY, depthTopY, dipY, dipValue, joinY, warmJoin, coolJoin;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> depthShared;
	private final ForgeConfigSpec.ConfigValue<List<? extends String>> caves;
	private final ForgeConfigSpec.DoubleValue bodyPerSecond, snowFactor, skyFactor, bareFactor, armorPiece, warmPiece,
			coolPiece, minFactor;
	public final ForgeConfigSpec.ConfigValue<String> warmClothingTag, coolClothingTag;
	/** [temperature.clothing] (phase 4, row temperature #8). */
	public final ForgeConfigSpec.ConfigValue<String> metalTag, hardTag, felsicTag, dragonTag;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> slotShares;
	private final ForgeConfigSpec.DoubleValue metalHeat, metalCold, hardHeat, hardCold, warmCold, insulationPerPoint,
			insulationMax, thermalStrength;
	/** [temperature.acclimation] (CS-59). */
	private final ForgeConfigSpec.BooleanValue acclimation;
	private final ForgeConfigSpec.DoubleValue acclimationMax, acclimationShare, acclimationDays;
	/** [temperature.food] (row temperature #19). */
	private final ForgeConfigSpec.DoubleValue foodWarm, foodCold, foodSpicy, coldSweatBodyPoints;
	private final ForgeConfigSpec.IntValue foodTicks, spicyDamageRate;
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
				"(modifier creativeelements:world). Restart or rejoin to apply a change.").define("coldSweatWorld", true);

		b.comment("Scale and display (2.1).").push("scale");
		edges = nums(b, "edges", "Upper edges of freezing, cold, chilly, comfortable, warm and hot (burning runs to 100).", d.edges);
		levelPoints = dbl(b, "levelPoints", "Points in one level.", d.levelPoints, 1, 100);
		celsiusAt0 = dbl(b, "celsiusAt0", "Degrees Celsius shown for 0 (also sets Cold Sweat's units: 1 MC = 25 C).", d.celsiusAt0, -500, 500);
		celsiusAt100 = dbl(b, "celsiusAt100", "Degrees Celsius shown for 100.", d.celsiusAt100, -500, 500);
		b.pop();

		b.comment("Biome and season (2.3). Climates are Creative Calendar's season types (creativecalendar:seasons/*);",
				"lists run by Serene Seasons sub-season from Early Spring (12) or by tropical season from Early Dry (6).").push("climate");
		temperate = nums(b, "temperate", "Temperate, 12 sub-seasons.", d.temperate);
		cold = nums(b, "cold", "Cold (snows Late Autumn to Early Spring), 12 sub-seasons.", d.cold);
		tropical = nums(b, "tropical", "Tropical, 6 tropical seasons (3 dry, 3 wet).", d.tropical);
		dry = nums(b, "dry", "Dry (savannas), 6 tropical seasons.", d.dry);
		arid = dbl(b, "arid", "Arid, all year.", d.arid, 0, 100);
		frozen = dbl(b, "frozen", "Frozen (snows all year).", d.frozen, 0, 100);
		extremeCold = dbl(b, "extremeCold", "Biomes in extremeColdTag (cold mountains, ice spikes).", d.extremeCold, 0, 100);
		extremeColdTag = b.comment("Biome tag of the extreme ice and snow biomes.")
				.define("extremeColdTag", "creativecompat:snow_height/frozen");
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

		b.comment("Height (2.4): replaces the snow line; precipitation is snow where the season's temperature plus this",
				"offset is cold or colder. Rows are pairs of [y, offset], y rising, linear from (startY, 0), held above the last.").push("height");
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
		caves = b.comment("Cave biomes that set the temperature, \"biome_id=value\". Others go by depth.")
				.defineList("caves", TempParams.caveLines(d.caves), o -> o instanceof String s && s.indexOf('=') > 0);
		b.pop();

		b.comment("Body temperature drift (EX-11): toward the surroundings at perSecond points a second, times the factors.").push("body");
		bodyPerSecond = dbl(b, "perSecond", "1 = one level per 15 seconds.", d.bodyPerSecond, 0, 100);
		snowFactor = dbl(b, "snowFactor", "Standing in snow.", d.snowFactor, 0, 10);
		skyFactor = dbl(b, "skyFactor", "Sky access.", d.skyFactor, 0, 10);
		bareFactor = dbl(b, "bareFactor", "No armor at all.", d.bareFactor, 0, 10);
		armorPiece = dbl(b, "armorPiece", "Share slower per armor piece without a temperature tag (4 pieces = 40%).", d.armorPiece, 0, 1);
		warmPiece = dbl(b, "warmPiece", "Share slower per warm clothing piece (warmClothingTag).", d.warmPiece, 0, 1);
		coolPiece = dbl(b, "coolPiece", "Share slower per cool clothing piece (coolClothingTag).", d.coolPiece, 0, 1);
		minFactor = dbl(b, "minFactor", "Never slower than this share.", d.minFactor, 0, 1);
		warmClothingTag = b.comment("Item tag of warm clothing.").define("warmClothingTag", "minecraft:freeze_immune_wearables");
		coolClothingTag = b.comment("Item tag of cool clothing: everything that cools in heat (metal, netherite, echo, Felsic, dragon).")
				.define("coolClothingTag", "creativeelements:cool_clothing");
		b.pop();

		b.comment("Clothing (2.7): each piece moves what the body drifts to; values are levels for a full set, each piece a share",
				"(slotShares). Heat is above comfortable's middle, cold below. Cosmetic Armor Reworked slots count where the real",
				"slot holds no temperature clothing. Cold Sweat insulation (sewn on, curios, its insulating armor list) adds on top.").push("clothing");
		metalTag = b.comment("Metal armor: cooler in heat (not in fire or lava), colder in cold down to the freezing edge.")
				.define("metalTag", "creativeelements:clothing/metal");
		hardTag = b.comment("Netherite and echo: toward comfortable from both sides, never past its middle.")
				.define("netheriteTag", "creativeelements:clothing/netherite");
		felsicTag = b.comment("Felsic: as netherite; a full set is heat immune and gives Fire Resistance (EX-13).")
				.define("felsicTag", "creativeelements:clothing/felsic");
		dragonTag = b.comment("Dragon: as netherite; a full set is immune to heat and cold.").define("dragonTag", "creativeelements:clothing/dragon");
		slotShares = nums(b, "slotShares", "Share of a full set per piece: head, chest, legs, feet.", d.slotShares);
		metalHeat = dbl(b, "metalHeat", "Metal in heat: levels cooler.", d.metalHeat, 0, 10);
		metalCold = dbl(b, "metalCold", "Metal in cold: levels colder (not past the freezing edge).", d.metalCold, 0, 10);
		hardHeat = dbl(b, "netheriteHeat", "Netherite and echo in heat: levels cooler, not past comfortable's middle.", d.hardHeat, 0, 10);
		hardCold = dbl(b, "netheriteCold", "Netherite and echo in cold: levels warmer, not past comfortable's middle.", d.hardCold, 0, 10);
		warmCold = dbl(b, "warmCold", "Warm clothing (warmClothingTag: leather, cloth, fabric) in cold: levels warmer.", d.warmCold, 0, 10);
		insulationPerPoint = dbl(b, "insulationPerPoint", "Cold Sweat insulation: levels per point (a sewn goat fur is 2 cold points).",
				d.insulationPerPoint, 0, 10);
		insulationMax = dbl(b, "insulationMax", "Cold Sweat insulation: most levels, toward comfortable's middle.", d.insulationMax, 0, 10);
		thermalStrength = dbl(b, "thermalStrength", "Cold Sweat's Hearth, Boiler and Icebox: share of the way to comfortable's middle per strength step of 10 (Hearth strength 10 = all the way at 1).",
				d.thermalStrength, 0, 10);
		b.pop();

		b.comment("Acclimation (CS-59): every level edge moves toward where the player lives, over a few in-game days. Shown on",
				"the Thermometer. Kept through death.").push("acclimation");
		acclimation = b.define("enabled", d.acclimation);
		acclimationMax = dbl(b, "max", "Most the edges move, in points (15 = 1 level).", d.acclimationMax, 0, 100);
		acclimationShare = dbl(b, "share", "Share of (surroundings - comfortable's middle) the edges move toward.", d.acclimationShare, 0, 10);
		acclimationDays = dbl(b, "days", "In-game days to move from 0 to max.", d.acclimationDays, 0, 1000);
		b.pop();

		b.comment("Food (2.13): items in #creativeelements:food/warm, food/cold and food/spicy, and Cold Sweat's own food",
				"temperatures. In points (15 = 1 level).").push("food");
		foodWarm = dbl(b, "warm", "Warm food: up this much, never past comfortable's top.", d.foodWarm, 0, 100);
		foodCold = dbl(b, "cold", "Cold food: down this much, never past comfortable's bottom.", d.foodCold, 0, 100);
		foodSpicy = dbl(b, "spicy", "Spicy food: up this much, no cap; heat penalties except damage are canceled.", d.foodSpicy, 0, 100);
		foodTicks = b.comment("How long it lasts, ticks (3600 = 3 minutes).").defineInRange("ticks", d.foodTicks, 1, 1_000_000);
		spicyDamageRate = b.comment("Spicy food at burning: heat damage this many times as often, stacking with fire and lava.")
				.defineInRange("spicyDamageRate", d.spicyDamageRate, 1, 20);
		coldSweatBodyPoints = dbl(b, "coldSweatBodyPoints", "Cold Sweat body units (-100 to 100) to points, for its waterskins and foods.",
				d.coldSweatBodyPoints, 0, 10);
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
		else CreativeElements.LOGGER.warn("[creativeelements] [temperature.scale] edges needs 6 numbers; using the defaults");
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
		if (!bad.isEmpty()) CreativeElements.LOGGER.warn("[creativeelements] [temperature.underground] caves: skipped {}", bad);
		p.bodyPerSecond = bodyPerSecond.get();
		p.snowFactor = snowFactor.get();
		p.skyFactor = skyFactor.get();
		p.bareFactor = bareFactor.get();
		p.armorPiece = armorPiece.get();
		p.warmPiece = warmPiece.get();
		p.coolPiece = coolPiece.get();
		p.minFactor = minFactor.get();
		double[] shares = arr(slotShares);
		if (shares.length == 4) p.slotShares = shares;
		else CreativeElements.LOGGER.warn("[creativeelements] [temperature.clothing] slotShares needs 4 numbers; using the defaults");
		p.metalHeat = metalHeat.get();
		p.metalCold = metalCold.get();
		p.hardHeat = hardHeat.get();
		p.hardCold = hardCold.get();
		p.warmCold = warmCold.get();
		p.insulationPerPoint = insulationPerPoint.get();
		p.insulationMax = insulationMax.get();
		p.thermalStrength = thermalStrength.get();
		p.acclimation = acclimation.get();
		p.acclimationMax = acclimationMax.get();
		p.acclimationShare = acclimationShare.get();
		p.acclimationDays = acclimationDays.get();
		p.foodWarm = foodWarm.get();
		p.foodCold = foodCold.get();
		p.foodSpicy = foodSpicy.get();
		p.foodTicks = foodTicks.get();
		p.spicyDamageRate = spicyDamageRate.get();
		p.coldSweatBodyPoints = coldSweatBodyPoints.get();
		return p;
	}

	/** MOD bus: the snapshot follows the file (load, Forge's watcher and /cdevreload elements). */
	public void onConfig(ModConfigEvent event) {
		if (event.getConfig().getSpec() == com.SaintAlfonzo.creativeelements.ElementsConfig.SPEC) {
			snapshot = null;
			effects.drop();
			heat.drop();
			mobs.drop();
			freezing.drop();
			WorldTemperature.onConfig();
		}
	}
}
