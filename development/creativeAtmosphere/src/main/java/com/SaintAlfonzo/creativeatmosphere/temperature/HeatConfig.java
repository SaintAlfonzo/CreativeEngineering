// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * {@code [temperature.water]}, {@code [temperature.sources]}, {@code [temperature.wetness]} and
 * {@code [temperature.kegs]} in creativeatmosphere-common.toml (plan_cold_sweat.md 2.9 to 2.11; rows temperature #10 to
 * #16, blockrunner #32). Built inside {@link TempConfig}'s {@code [temperature]} table; every default is the matching
 * {@link HeatParams#DEFAULTS} field. {@link #params()} is the current snapshot, dropped by {@link TempConfig#onConfig}.
 */
public final class HeatConfig {

	private final ForgeConfigSpec.IntValue waterLevelsBelow, lavaBurningTicks, reach, maxSources, cacheTicks, stickyTicks, magmaReach, floorBlocks, roomMaxAir;
	private final ForgeConfigSpec.BooleanValue rooms;
	private final ForgeConfigSpec.DoubleValue roofLevels, roomLevels, roomFullAir, hearthAir, boilerAir, iceboxAir, roomExchange;
	private final ForgeConfigSpec.DoubleValue waterMax, neutralSkin, pipeShare, share, wall, belowWater, soulTarget,
			wetShare, rainMax, rainFirst, rainSeconds, wetShallow, wetWaist, waistDepth, drySecondsCold, drySecondsMid, drySecondsHot, netherDry, stickyJump, stickySpeed, stickyFluidDrag,
			drinkPoints, heldShare, heldMax, kegSlow, kegFast, soulCoolPerSecond, fridgeWater, fridgeCoolPerUpdate;
	private final ForgeConfigSpec.IntValue fridgeUpdatesPerDay;
	private final ForgeConfigSpec.ConfigValue<List<? extends String>> warmWaterBiomes;
	/** Block sources: "id=temperature", "#tag=temperature", "id=soul" (pulls toward soulTarget), "id=blaze" (Create's burner). */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> blocks;
	/** Fluid temperatures: "fluid id=temperature" or "#tag=temperature"; others from the fluid's own temperature. */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> fluids;
	/** Drying items: "item=result". */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> dryingItems;
	/** Blocks that leave whoever touches them half sticky (CS-164). */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> stickyBlocks;
	public final ForgeConfigSpec.ConfigValue<String> stickyFluidTag, divingHelmetTag, divingChestTag, divingBootsTag;
	public final ForgeConfigSpec.BooleanValue sources, entities, machines, wetness, soulFire;
	/** Machines whose running state lives in the block entity (CS-68 machines, row temperature #91). */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> machineHeat;
	private final ForgeConfigSpec.DoubleValue pneumaticMinDelta;
	/**
	 * Projectile temperature (CS-171, CS-198, row temperature #104): "entity id=target" or "owner entity id>target", each
	 * optionally ",points" (the most one hit moves the body; else projectilePoints).
	 */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> projectiles;
	public final ForgeConfigSpec.DoubleValue projectilePoints;
	/** Item cooldowns on throw (CS-198): "item id=ticks". */
	public final ForgeConfigSpec.ConfigValue<List<? extends String>> throwCooldowns;

	private volatile HeatParams snapshot;

	HeatConfig(ForgeConfigSpec.Builder b) {
		HeatParams d = HeatParams.DEFAULTS;
		b.comment("Water (2.10): a constant temperature by biome and season, warmed by heat sources near it.").push("water");
		waterLevelsBelow = b.comment("Water is this many levels below the biome's seasonal level.")
				.defineInRange("levelsBelow", d.waterLevelsBelow, 0, 6);
		waterMax = dbl(b, "max", "Warmest water (points).", d.waterMax, 0, 100);
		warmWaterBiomes = b.comment("Biomes whose water is warm.").defineListAllowEmpty(List.of("warmWaterBiomes"),
				() -> d.warmWaterBiomes, o -> o instanceof String);
		neutralSkin = dbl(b, "neutralSkin", "The water a waterskin without a temperature holds (2.9: chilly).", d.neutralSkin, 0, 100);
		drinkPoints = dbl(b, "drinkPoints", "One drink moves the body at most this far toward the water (points). In the Nether only down, never below hot.",
				d.drinkPoints, 0, 100);
		heldShare = dbl(b, "heldShare", "Each filled waterskin in the hotbar or offhand pulls the surroundings this share toward its water.",
				d.heldShare, 0, 1);
		heldMax = dbl(b, "heldMax", "At most this share for all held waterskins.", d.heldMax, 0, 1);
		fridgeWater = dbl(b, "fridgeWater", "A Cooking for Blockheads fridge cools waterskins down to this (points; 30 is chilly, not freezing).",
				d.fridgeWater, 0, 100);
		fridgeCoolPerUpdate = dbl(b, "fridgeCoolPerUpdate", "Points a fridge cools a waterskin at each update (hotter water takes longer).",
				d.fridgeCoolPerUpdate, 0, 100);
		fridgeUpdatesPerDay = b.comment("Fixed times a day the fridge cooling updates (evenly from dawn).")
				.defineInRange("fridgeUpdatesPerDay", d.fridgeUpdatesPerDay, 1, 96);
		lavaBurningTicks = b.comment("Lava: the body is at least hot at once and at least burning after this many ticks.")
				.defineInRange("lavaBurningTicks", d.lavaBurningTicks, 0, 1200);
		fluids = b.comment("Fluid temperatures for someone in the fluid and for tanks and pipes: \"fluid id=points\" or",
				"\"#tag=points\", first match wins. Other fluids: their own temperature (Forge kelvin through the display",
				"mapping); water is the water temperature for someone in it, nothing in a tank or pipe; a fluid left at Forge's default 300 K gives off nothing.")
				.defineListAllowEmpty(List.of("fluids"), () -> List.of("#creativeatmosphere:sticky=67.5", "minecraft:lava=100",
						"minecraft:flowing_lava=100"), o -> o instanceof String);
		pipeShare = dbl(b, "pipeShare", "Pull of a tank block full of fluid or a pipe carrying it, as a share of a block source.",
				d.pipeShare, 0, 1);
		b.pop();

		b.comment("Heat and cold sources (2.11): every source within reach pulls the surroundings toward its own temperature,",
				"by share x falloff (1 beside, 0 past the reach) x wall per wall between. Worked out once a second per player,",
				"only when a source could change the value, from loaded chunks only.").push("sources");
		sources = b.comment("false: no block, tank or entity sources.").define("enabled", true);
		entities = b.comment("Burning mobs and fueled furnace minecarts count.").define("entities", true);
		machines = b.comment("Tanks, pipes, Power Grid devices, machineHeat machines and PneumaticCraft heat blocks count (block entities).").define("machines", true);
		reach = b.comment("Reach in blocks.").defineInRange("reach", d.reach, 1, 8);
		share = dbl(b, "share", "Share of the way to the source's temperature, beside it.", d.share, 0, 1);
		wall = dbl(b, "wall", "Share kept per wall (full block) between source and player.", d.wall, 0, 1);
		belowWater = dbl(b, "belowWater", "Sources under water heat it this many times, through blocks.", d.belowWater, 0, 10);
		magmaReach = b.comment("Magma makes the air around it at least hot beside it, warm's hot edge one block further, then down to",
				"warm's low edge at this many blocks (through air only). Touching magma is burning, hot while sneaking. 0: off.")
				.defineInRange("magmaReach", d.magmaReach, 0, 5);
		floorBlocks = b.comment("Floors over magma: at most this many blocks between the magma and the floor. 0 between: a hot floor,",
				"1: warm, 2: comfortable. Such a floor takes no snow, grass on a hot or warm one dies, and it warms players and",
				"mobs standing on it. -1: no heated floors.").defineInRange("floorBlocks", d.floorBlocks, -1, 2);
		soulTarget = dbl(b, "soulTarget", "Soul flames pull toward this from both sides (warm).", d.soulTarget, 0, 100);
		soulCoolPerSecond = dbl(b, "soulCoolPerSecond", "Standing in soul fire cools the body this much a second, never below soulTarget.",
				15, 0, 100);
		soulFire = b.comment("Soul fire burns backwards (CSD-2): it never sets things on fire and cools players to warm.")
				.define("soulFireCools", true);
		maxSources = b.comment("At most this many (nearest) sources per reading.").defineInRange("maxSources", d.maxSources, 1, 512);
		cacheTicks = b.comment("A player who has not moved a block reuses the last reading this many ticks.")
				.defineInRange("cacheTicks", d.cacheTicks, 0, 200);
		blocks = b.comment("Block sources, first match wins: \"id=points\", \"#tag=points\", \"id=soul\" (soul flame),",
				"\"id=blaze\" (Create's Blaze Burner by its heat). A block with a lit, active or on property counts only while",
				"it is true; a block with a blaze property counts only when fueled (not none or smouldering).")
				.defineListAllowEmpty(List.of("blocks"), HeatConfig::defaultBlocks, o -> o instanceof String);
		machineHeat = b.comment("Machine sources by block or block entity type, \"id=points\" (CS-68): the multiblock's master only, while",
				"it runs (its shouldRenderAsActive, getIsActive or isActive is true). Needs machines = true.")
				.defineListAllowEmpty(List.of("machineHeat"), HeatConfig::defaultMachines, o -> o instanceof String);
		pneumaticMinDelta = dbl(b, "pneumaticMinDelta", "PneumaticCraft heat blocks count by their own temperature (hot or cold)"
				+ " once this many kelvin off their ambient. Needs machines = true.", d.pneumaticMinDelta, 0, 2000);
		projectiles = b.comment("Projectile temperature (CS-171, CS-198): a player hit moves the body toward a target value, never",
				"past it and never the other way. \"projectile id=target\", or \"shooter id>target\" for arrows a mob shot, each",
				"optionally \",points\" (the most one hit moves the body; without it projectilePoints). Also falling blocks that hurt",
				"(Immersive Weathering's falling icicle). \"mob id@held item id=target\" for a mob's melee hit with that item in hand",
				"(a stray's icicle, CS-209).")
				.defineListAllowEmpty(List.of("projectiles"), () -> List.of("minecraft:snowball=17.5,3", "frostbittenbackport:ice_ball=17.5,6",
						"alexsmobs:ice_shard=17.5,6", "immersive_weathering:falling_icicle=17.5,6", "minecraft:stray>17.5,6",
						"frostbittenbackport:parched>67.5,6", "minecraft:stray@immersive_weathering:icicle=17.5,6",
						"minecraft:stray@frostbittenbackport:sharp_icicle=17.5,6"), o -> o instanceof String);
		projectilePoints = b.comment("Most one projectile hit moves the body when its line names no points (points; 15 = one level).")
				.defineInRange("projectilePoints", 6.0, 0, 100);
		throwCooldowns = b.comment("Item cooldown in ticks after throwing (CS-198, like ender pearls): \"item id=ticks\".")
				.defineListAllowEmpty(List.of("throwCooldowns"), () -> List.of("minecraft:snowball=5", "frostbittenbackport:ice_ball=10"),
						o -> o instanceof String);
		b.pop();

		b.comment("Roofs and rooms (design_temperature_rooms.md), in the Overworld, for players, mobs and kegs. A room is a space",
				"closed by solid faces, doors, trapdoors or glass (leaves do not close it). It keeps out weather, time of day,",
				"depth and the daily fluctuation, and its heaters and coolers count by its air instead of by distance.",
				"/elementstemp room shows the one you stand in.").push("rooms");
		rooms = b.comment("false: no rooms and no pull under a roof.").define("enabled", d.rooms);
		roomMaxAir = b.comment("A space with more blocks of air than this is no room (12000 is a Cold Sweat Hearth's largest). Higher costs server time",
				"in caves and other big open spaces.").defineInRange("maxAir", d.roomMaxAir, 1, 65536);
		roofLevels = dbl(b, "roof", "Levels toward comfortable under a roof that is no room.", d.roofLevels, 0, 6);
		roomLevels = dbl(b, "room", "Levels toward comfortable in a room.", d.roomLevels, 0, 6);
		roomFullAir = dbl(b, "fullAir", "Blocks of air that one heater or cooler fills with its whole worth (its distance from comfortable); less in more.", d.roomFullAir, 1, 65536);
		hearthAir = dbl(b, "hearthAir", "The same for a Hearth.", d.hearthAir, 1, 65536);
		boilerAir = dbl(b, "boilerAir", "The same for a Boiler.", d.boilerAir, 1, 65536);
		iceboxAir = dbl(b, "iceboxAir", "The same for an Icebox.", d.iceboxAir, 1, 65536);
		roomExchange = dbl(b, "exchange", "Share of the difference to outside that comes through the walls.", d.roomExchange, 0, 1);
		b.pop();

		b.comment("Wetness and drying (2.9).").push("wetness");
		wetness = b.comment("false: no wetness.").define("enabled", true);
		wetShare = dbl(b, "share", "Fully wet: this share of the pull of the fluid the player left stays until dry.", d.wetShare, 0, 1);
		wetShallow = dbl(b, "shallow", "Wetness from any water after one second in it (eyes under water is 1).", d.wetShallow, 0, 1);
		wetWaist = dbl(b, "waist", "Wetness from water one block deep, until the eyes are under.", d.wetWaist, 0, 1);
		waistDepth = dbl(b, "waistDepth", "Water this high on the player counts as one block deep (a full water block is 0.89).", d.waistDepth, 0, 2);
		rainFirst = dbl(b, "rainFirst", "Wetness from rain after one second.", d.rainFirst, 0, 1);
		rainMax = dbl(b, "rainMax", "Rain soaks up to this wetness.", d.rainMax, 0, 1);
		rainSeconds = dbl(b, "rainSeconds", "Seconds of rain from rainFirst to rainMax.", d.rainSeconds, 1, 100000);
		drySecondsCold = dbl(b, "drySecondsCold", "Seconds to dry fully at 0.", d.drySecondsCold, 1, 100000);
		drySecondsMid = dbl(b, "drySecondsMid", "Seconds to dry fully at 50.", d.drySecondsMid, 1, 100000);
		drySecondsHot = dbl(b, "drySecondsHot", "Seconds to dry fully at 100.", d.drySecondsHot, 1, 100000);
		netherDry = dbl(b, "netherDry", "The Nether dries this many times as fast (the End never dries).", d.netherDry, 0, 100);
		dryingItems = b.comment("Using one of these while wet dries you: \"item=result\".")
				.defineListAllowEmpty(List.of("dryingItems"), () -> List.of("minecraft:sponge=minecraft:wet_sponge"), o -> o instanceof String);
		divingHelmetTag = b.comment("A full diving set (one of each tag worn) ignores wetness.")
				.define("divingHelmetTag", "creativeatmosphere:diving/helmets");
		divingChestTag = b.define("divingChestTag", "creativeatmosphere:diving/backtanks");
		divingBootsTag = b.define("divingBootsTag", "creativeatmosphere:diving/boots");
		stickyFluidTag = b.comment("Leaving these fluids leaves the player sticky instead of wet (blockrunner #32).")
				.define("stickyFluidTag", "creativeatmosphere:sticky");
		stickyTicks = b.comment("Sticky lasts this many ticks, or until water touches the player.")
				.defineInRange("stickyTicks", d.stickyTicks, 1, 72000);
		stickyJump = dbl(b, "stickyJump", "Jump speed kept while sticky (CS-164: 0.5 = honey's, no full-block jump).", d.stickyJump, 0, 1);
		stickySpeed = dbl(b, "stickySpeed", "Movement speed while sticky and on the ground outside a sticky fluid (CS-164); a block that slows more wins, never both.",
				d.stickySpeed, 0.05, 1);
		stickyFluidDrag = dbl(b, "stickyFluidDrag", "Share of each tick's motion kept in a sticky fluid (CS-164, close to lava); Sugar Rush moves as in water.",
				d.stickyFluidDrag, 0.05, 1);
		stickyBlocks = b.comment("Blocks (ids or #tags) that leave mobs and players touching them half sticky (CS-164).")
				.defineListAllowEmpty(List.of("stickyBlocks"), () -> List.of("minecraft:honey_block", "minecraft:slime_block"),
						o -> o instanceof String);
		b.pop();

		b.comment("Kegs (2.11): Brewin' and Chewin' kegs read the block heat at the keg; five steps kept.").push("kegs");
		kegSlow = dbl(b, "slow", "Fermenting speed at the cold edge of the keg's step.", d.kegSlow, 0.05, 10);
		kegFast = dbl(b, "fast", "Fermenting speed at the warm edge of the keg's step.", d.kegFast, 0.05, 10);
		b.pop();
	}

	static List<String> defaultBlocks() {
		return List.of(
				"minecraft:soul_fire=soul", "minecraft:soul_campfire=soul", "minecraft:soul_torch=soul",
				"minecraft:soul_wall_torch=soul", "minecraft:soul_lantern=soul",
				"minecraft:lava=100", "#minecraft:fire=90", "#minecraft:campfires=82.5", "minecraft:magma_block=75",
				"minecraft:furnace=75", "minecraft:smoker=75", "minecraft:blast_furnace=82.5",
				"minecraft:nether_portal=75", "farmersdelight:stove=75", "create:blaze_burner=blaze",
				"create:lit_blaze_burner=75",
				// CS-68 machines (row temperature #91): Immersive Engineering furnaces by type, other mods' lit cooking
				// blocks at 75 like the FD stove; the arc furnace and advanced blast furnace are in machineHeat
				"immersiveengineering:coke_oven=75", "immersiveengineering:blast_furnace=82.5",
				"immersiveengineering:alloy_smelter=82.5", "creativedelight:oven=75", "handcrafted:oven=75",
				"endersdelight:endstone_stove=75", "quark:deepslate_furnace=75", "quark:blackstone_furnace=75",
				"securitycraft:keypad_furnace=75", "securitycraft:keypad_smoker=75",
				"securitycraft:keypad_blast_furnace=82.5", "engineersdecor:small_lab_furnace=75",
				"engineersdecor:small_electrical_furnace=75",
				"minecraft:blue_ice=5", "minecraft:packed_ice=17.5", "minecraft:ice=25", "minecraft:powder_snow=17.5",
				// last, so the entries above win: the keg's own heat and cold tags (Brewin' and Chewin' heating cask and
				// ice crate, FD heat sources, the pack's machines and cold blocks from blocktags.js; row brewin-port #2)
				"#brewinandchewin:heat_sources=82.5", "#brewinandchewin:freeze_sources=17.5");
	}

	static List<String> defaultMachines() {
		return java.util.Arrays.asList("immersiveengineering:advanced_blast_furnace=82.5", "immersiveengineering:arc_furnace=90");
	}

	private static ForgeConfigSpec.DoubleValue dbl(ForgeConfigSpec.Builder b, String key, String comment, double def,
			double min, double max) {
		return b.comment(comment).defineInRange(key, def, min, max);
	}

	public HeatParams params() {
		HeatParams p = snapshot;
		if (p != null) return p;
		try {
			p = read();
		} catch (IllegalStateException notLoaded) {
			return HeatParams.DEFAULTS;
		}
		snapshot = p;
		return p;
	}

	/** Standing in soul fire: points a second. */
	public double soulCoolPerSecond() {
		try {
			return soulCoolPerSecond.get();
		} catch (IllegalStateException notLoaded) {
			return 15;
		}
	}

	void drop() {
		snapshot = null;
		BlockHeat.onConfig();
		FluidHeat.onConfig();
		MachineHeat.onConfig();
		Wetness.onConfig();
	}

	private HeatParams read() {
		HeatParams p = new HeatParams();
		p.waterLevelsBelow = waterLevelsBelow.get();
		p.waterMax = waterMax.get();
		p.warmWaterBiomes = List.copyOf(warmWaterBiomes.get());
		p.neutralSkin = neutralSkin.get();
		p.lavaBurningTicks = lavaBurningTicks.get();
		p.pipeShare = pipeShare.get();
		p.pneumaticMinDelta = pneumaticMinDelta.get();
		p.reach = reach.get();
		p.share = share.get();
		p.wall = wall.get();
		p.belowWater = belowWater.get();
		p.soulTarget = soulTarget.get();
		p.maxSources = maxSources.get();
		p.cacheTicks = cacheTicks.get();
		p.wetShare = wetShare.get();
		p.rainMax = rainMax.get();
		p.rainFirst = rainFirst.get();
		p.rainSeconds = rainSeconds.get();
		p.wetShallow = wetShallow.get();
		p.wetWaist = wetWaist.get();
		p.waistDepth = waistDepth.get();
		p.magmaReach = magmaReach.get();
		p.floorBlocks = floorBlocks.get();
		p.rooms = rooms.get();
		p.roomMaxAir = roomMaxAir.get();
		p.roofLevels = roofLevels.get();
		p.roomLevels = roomLevels.get();
		p.roomFullAir = roomFullAir.get();
		p.hearthAir = hearthAir.get();
		p.boilerAir = boilerAir.get();
		p.iceboxAir = iceboxAir.get();
		p.roomExchange = roomExchange.get();
		p.drySecondsCold = drySecondsCold.get();
		p.drySecondsMid = drySecondsMid.get();
		p.drySecondsHot = drySecondsHot.get();
		p.netherDry = netherDry.get();
		p.stickyTicks = stickyTicks.get();
		p.stickyJump = stickyJump.get();
		p.stickySpeed = stickySpeed.get();
		p.stickyFluidDrag = stickyFluidDrag.get();
		p.drinkPoints = drinkPoints.get();
		p.heldShare = heldShare.get();
		p.heldMax = heldMax.get();
		p.fridgeWater = fridgeWater.get();
		p.fridgeCoolPerUpdate = fridgeCoolPerUpdate.get();
		p.fridgeUpdatesPerDay = fridgeUpdatesPerDay.get();
		p.kegSlow = kegSlow.get();
		p.kegFast = kegFast.get();
		return p;
	}
}
