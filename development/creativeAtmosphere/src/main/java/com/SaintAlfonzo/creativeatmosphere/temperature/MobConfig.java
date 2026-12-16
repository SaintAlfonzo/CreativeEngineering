// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Arrays;
import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * {@code [temperature.mobs]} in creativeatmosphere-common.toml (plan_cold_sweat.md 2.8; rows temperature #9, #21 to
 * #25). Built inside {@link TempConfig}'s {@code [temperature]} table; every default is the matching
 * {@link MobParams#DEFAULTS} field. Which mob is which kind and range: the table shipped in the jar
 * (creativeatmosphere/mob_temperature.csv, from feature_writeup/cold_sweat/mob_temperature.csv) plus {@link #overrides}.
 */
public final class MobConfig {

	public final ForgeConfigSpec.BooleanValue enabled;
	private final ForgeConfigSpec.BooleanValue shareCells, sources;
	private final ForgeConfigSpec.IntValue intervalCalm, intervalNear, animalPull, damageTicks, convertTicks, convertExtremeTicks;
	private final ForgeConfigSpec.DoubleValue animalAcclimation, villagerAcclimation, raiderAcclimation, traderAcclimation, traderPullStep, depthAcclimation, gearPoints, bootsChance,
			chestOnly, legsOnly, chestAndLegs, damage, netherMultiplier, fireMultiplier, aimMultiplier, aimAdd,
			splitHot, splitBurning;
	private final ForgeConfigSpec.ConfigValue<List<? extends Number>> slimeJump, magmaJump, creeperKnockback;
	public final ForgeConfigSpec.ConfigValue<String> frostbittenId, parchedId, strayIcicleItem;
	public final ForgeConfigSpec.DoubleValue strayIcicleChance;
	/** "entity id=kind,range[,small]" rows that replace the shipped table's row. */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> overrides;

	private volatile MobParams snapshot;

	MobConfig(ForgeConfigSpec.Builder b) {
		MobParams d = MobParams.DEFAULTS;
		b.comment("Mobs (2.8): each mob type has a kind and a range (where it is comfortable) from the table shipped in the jar",
				"(creativeatmosphere/mob_temperature.csv); a mob outside its range is slowed, weakened, stops breeding or is hurt by",
				"its kind. Read every intervalCalm ticks per mob (intervalNear near extreme temperatures), staggered; mobs in the",
				"same 8x8x8 cell share a reading.")
				.push("mobs");
		enabled = b.comment("false: mobs ignore temperature.").define("enabled", true);
		intervalCalm = b.comment("Ticks between two readings of one mob in calm places (no lava, fire or snow near; CS-78).")
				.defineInRange("intervalCalm", d.intervalCalm, 10, 2400);
		intervalNear = b.comment("Ticks between two readings near extreme temperatures (sources, snow, 2 or more levels out).")
				.defineInRange("intervalNear", d.intervalNear, 10, 1200);
		shareCells = b.comment("Mobs in the same 8x8x8 cell with the same sky and water state share one reading.")
				.define("shareCells", d.shareCells);
		sources = b.comment("Heat and cold sources (2.11) count for mobs.").define("sources", d.sources);
		animalPull = b.comment("Animals feel this many levels less outside their range.").defineInRange("animalPull", d.animalPull, 0, 3);
		animalAcclimation = dbl(b, "animalAcclimation", "Spawn acclimation cap of animals (points, EX-10); water mobs get none (they read their home value, CS-74).",
				d.animalAcclimation, 0, 100);
		villagerAcclimation = dbl(b, "villagerAcclimation", "Spawn acclimation cap of villagers (points, EX-10); above the raiders' so villagers outlast their biome's extremes.",
				d.villagerAcclimation, 0, 100);
		raiderAcclimation = dbl(b, "raiderAcclimation", "Spawn acclimation cap of pillagers, other illagers and witches (points).",
				d.raiderAcclimation, 0, 100);
		traderAcclimation = dbl(b, "traderAcclimation", "Acclimation cap of wandering traders, which keeps pulling toward comfortable (points).",
				d.traderAcclimation, 0, 150);
		traderPullStep = dbl(b, "traderPullStep", "Points per reading a wandering trader's acclimation moves toward comfortable.",
				d.traderPullStep, 0, 50);
		depthAcclimation = dbl(b, "depthAcclimation", "Depth-acclimated mobs (table size \"depth\", the cave centipede, CS-144): cap of the "
				+ "spawn shift that makes their first reading comfortable, in points.", d.depthAcclimation, 0, 100);
		gearPoints = dbl(b, "gearPoints", "Warmth per worn warm-clothing piece on a mob, cold side only (points).", d.gearPoints, 0, 50);
		bootsChance = dbl(b, "bootsChance", "Villagers in cold biomes: chance of leather boots.", d.bootsChance, 0, 1);
		chestOnly = dbl(b, "chestOnly", "With boots: share that also get a chestplate only.", d.chestOnly, 0, 1);
		legsOnly = dbl(b, "legsOnly", "With boots: share that also get leggings only.", d.legsOnly, 0, 1);
		chestAndLegs = dbl(b, "chestAndLegs", "With boots: share that get both.", d.chestAndLegs, 0, 1);
		damage = dbl(b, "damage", "Damage of one hit at \"1 heart every 10 s\".", d.damage, 0, 100);
		damageTicks = b.comment("Ticks between those hits.").defineInRange("damageTicks", d.damageTicks, 20, 12000);
		netherMultiplier = dbl(b, "netherMultiplier", "Nether mobs take this many times the damage, this many times as often (EX-10).",
				d.netherMultiplier, 0.1, 10);
		fireMultiplier = dbl(b, "fireMultiplier", "The fire family (blazes, striders, ghasts, ...) instead (EX-10).", d.fireMultiplier, 0.1, 10);
		convertTicks = b.comment("Skeletons and zombies turn after this many ticks cold or hot (CS-76).")
				.defineInRange("convertTicks", d.convertTicks, 1, 72000);
		convertExtremeTicks = b.comment("They turn after this many ticks freezing or burning.")
				.defineInRange("convertExtremeTicks", d.convertExtremeTicks, 1, 72000);
		aimMultiplier = dbl(b, "aimMultiplier", "Cold skeletons: arrow inaccuracy times this.", d.aimMultiplier, 1, 20);
		aimAdd = dbl(b, "aimAdd", "Cold skeletons: plus this.", d.aimAdd, 0, 50);
		frostbittenId = b.comment("Entity a cold zombie turns into; skipped while that entity is not registered.")
				.define("frostbittenId", d.frostbittenId);
		parchedId = b.comment("Entity a hot skeleton turns into (CS-120); skipped while that entity is not registered.")
				.define("parchedId", d.parchedId);
		strayIcicleChance = dbl(b, "strayIcicleChance", "Naturally spawned strays holding an icicle instead of a bow (CS-82).", 0.05, 0, 1);
		strayIcicleItem = b.comment("That icicle's item id; skipped while it is not registered.")
				.define("strayIcicleItem", "immersive_weathering:icicle");
		slimeJump = nums(b, "slimeJump", "Slime jump height multipliers, freezing to burning.", d.slimeJump);
		magmaJump = nums(b, "magmaJump", "Magma cube jump height multipliers, freezing to burning.", d.magmaJump);
		splitHot = dbl(b, "splitHot", "Hot slimes: chance a minute to split.", d.splitHot, 0, 1);
		splitBurning = dbl(b, "splitBurning", "Burning slimes: chance a minute to split.", d.splitBurning, 0, 1);
		creeperKnockback = nums(b, "creeperKnockback", "Creeper explosion knockback multipliers, freezing to burning.", d.creeperKnockback);
		overrides = b.comment("Rows that replace the shipped table: \"entity id=kind,range[,small|depth]\". Kinds: animal, water, villager,",
				"skeleton, zombie, fire, heat, flesh, slime, magma_cube, creeper, bug, generic, frozen, immune. Ranges: cold, temperate, warm,",
				"hot, none.").defineListAllowEmpty(List.of("overrides"), List::of, o -> o instanceof String);
		b.pop();
	}

	private static ForgeConfigSpec.DoubleValue dbl(ForgeConfigSpec.Builder b, String key, String comment, double def, double min,
			double max) {
		return b.comment(comment).defineInRange(key, def, min, max);
	}

	private static ForgeConfigSpec.ConfigValue<List<? extends Number>> nums(ForgeConfigSpec.Builder b, String key, String comment,
			double[] def) {
		return b.comment(comment).defineList(key, Arrays.stream(def).boxed().toList(), o -> o instanceof Number);
	}

	private static double[] seven(ForgeConfigSpec.ConfigValue<List<? extends Number>> v, double[] def) {
		double[] a = v.get().stream().mapToDouble(Number::doubleValue).toArray();
		return a.length == 7 ? a : def;
	}

	/** The current numbers; the defaults before the file loads. */
	public MobParams params() {
		MobParams p = snapshot;
		if (p != null) return p;
		try {
			p = read();
		} catch (IllegalStateException notLoaded) {
			return MobParams.DEFAULTS;
		}
		snapshot = p;
		return p;
	}

	void drop() {
		snapshot = null;
		MobTemperature.onConfig();
	}

	private MobParams read() {
		MobParams d = MobParams.DEFAULTS;
		MobParams p = new MobParams();
		p.intervalCalm = intervalCalm.get();
		p.intervalNear = intervalNear.get();
		p.shareCells = shareCells.get();
		p.sources = sources.get();
		p.animalPull = animalPull.get();
		p.animalAcclimation = animalAcclimation.get();
		p.villagerAcclimation = villagerAcclimation.get();
		p.raiderAcclimation = raiderAcclimation.get();
		p.traderAcclimation = traderAcclimation.get();
		p.traderPullStep = traderPullStep.get();
		p.depthAcclimation = depthAcclimation.get();
		p.gearPoints = gearPoints.get();
		p.bootsChance = bootsChance.get();
		p.chestOnly = chestOnly.get();
		p.legsOnly = legsOnly.get();
		p.chestAndLegs = chestAndLegs.get();
		p.damage = damage.get();
		p.damageTicks = damageTicks.get();
		p.netherMultiplier = netherMultiplier.get();
		p.fireMultiplier = fireMultiplier.get();
		p.convertTicks = convertTicks.get();
		p.convertExtremeTicks = convertExtremeTicks.get();
		p.aimMultiplier = aimMultiplier.get();
		p.aimAdd = aimAdd.get();
		p.frostbittenId = frostbittenId.get();
		p.parchedId = parchedId.get();
		p.slimeJump = seven(slimeJump, d.slimeJump);
		p.magmaJump = seven(magmaJump, d.magmaJump);
		p.splitHot = splitHot.get();
		p.splitBurning = splitBurning.get();
		p.creeperKnockback = seven(creeperKnockback, d.creeperKnockback);
		return p;
	}
}
