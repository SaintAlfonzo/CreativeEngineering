// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * Creative Flesh's COMMON config, {@code config/creativeflesh-common.toml} (plan_flesh_that_hates.md section 6, A4: every
 * number is a config value, first guesses to tune in the eval; plan_creative_flesh.md D5). Phases D6 and D7 add their
 * sections here ({@code [conversion]} since D6, {@code [incubators]} since D7); {@code [awareness]} is mod-integration #200.
 */
public final class CFConfig {

	private CFConfig() {}

	public static final ForgeConfigSpec SPEC;
	public static final FleshMobs FLESH_MOBS;
	public static final Conversion CONVERSION;
	public static final Incubators INCUBATORS;
	public static final Awareness AWARENESS;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
		FLESH_MOBS = new FleshMobs(builder);
		CONVERSION = new Conversion(builder);
		INCUBATORS = new Incubators(builder);
		AWARENESS = new Awareness(builder);
		SPEC = builder.build();
	}

	/** {@code [flesh_mobs]}: the flesh mob type (FTH plan 3.2). */
	public static final class FleshMobs {
		public final ForgeConfigSpec.DoubleValue fireMultiplier;
		public final ForgeConfigSpec.DoubleValue smiteBonusPerLevel;
		public final ForgeConfigSpec.BooleanValue hazardAvoidance;
		public final ForgeConfigSpec.IntValue hazardScanRadius;
		public final ForgeConfigSpec.IntValue hazardSafeRadius;
		public final ForgeConfigSpec.IntValue hazardFleeDistance;
		public final ForgeConfigSpec.DoubleValue hazardFleeSpeed;
		public final ForgeConfigSpec.DoubleValue malusDamageFire;
		public final ForgeConfigSpec.DoubleValue malusDangerFire;
		public final ForgeConfigSpec.DoubleValue malusLava;

		FleshMobs(ForgeConfigSpec.Builder b) {
			b.comment("Flesh mobs (the 12 kept Flesh That Hates mobs, tag #creativeflesh:flesh_mobs): the flesh mob type.")
					.push("flesh_mobs");
			fireMultiplier = b.comment("Fire, burning, lava and other fire damage to a flesh mob is multiplied by this.")
					.defineInRange("fireMultiplier", 3.0, 0.0, 100.0);
			smiteBonusPerLevel = b.comment("Extra damage per Smite level against flesh mobs (vanilla undead: 2.5).")
					.defineInRange("smiteBonusPerLevel", 2.5, 0.0, 100.0);
			hazardAvoidance = b.comment("Flesh mobs flee fire and lava nearby (goal at priority 0). A restart or a",
					"reloaded mob applies a change.").define("hazardAvoidance", true);
			hazardScanRadius = b.comment("A fire or lava block within this many blocks makes a flesh mob flee.")
					.defineInRange("hazardScanRadius", 4, 1, 8);
			hazardSafeRadius = b.comment("The flee target has no fire or lava within this many blocks.")
					.defineInRange("hazardSafeRadius", 2, 0, 8);
			hazardFleeDistance = b.comment("How far a flesh mob looks for a safe spot.")
					.defineInRange("hazardFleeDistance", 8, 2, 16);
			hazardFleeSpeed = b.comment("Speed modifier while fleeing a hazard.")
					.defineInRange("hazardFleeSpeed", 1.2, 0.1, 4.0);
			malusDamageFire = b.comment("Path malus of blocks that burn (fire, campfires, magma). Vanilla: 16 for mobs",
					"that are not fire immune. Applied when the mob joins the level.")
					.defineInRange("malusDamageFire", 16.0, -1.0, 64.0);
			malusDangerFire = b.comment("Path malus next to burning blocks.")
					.defineInRange("malusDangerFire", 16.0, -1.0, 64.0);
			malusLava = b.comment("Path malus of lava; -1 = never path through it.")
					.defineInRange("malusLava", -1.0, -1.0, 64.0);
			b.pop();
		}
	}

	/** {@code [conversion]}: standing and death conversions in the Visceral Heap and their effect (FTH plan 4). */
	public static final class Conversion {
		public final ForgeConfigSpec.BooleanValue standing;
		public final ForgeConfigSpec.IntValue standConvertTicks;
		public final ForgeConfigSpec.IntValue standCheckTicks;
		public final ForgeConfigSpec.BooleanValue death;
		public final ForgeConfigSpec.DoubleValue largeAnimalWidth;
		public final ForgeConfigSpec.DoubleValue dustPerBlock;
		public final ForgeConfigSpec.IntValue dustMin;
		public final ForgeConfigSpec.IntValue dustMax;
		public final ForgeConfigSpec.DoubleValue chunksPerBlock;
		public final ForgeConfigSpec.IntValue chunksMin;
		public final ForgeConfigSpec.IntValue chunksMax;
		public final ForgeConfigSpec.DoubleValue chunkScale;
		public final ForgeConfigSpec.ConfigValue<String> sound;
		public final ForgeConfigSpec.DoubleValue soundVolume;

		Conversion(ForgeConfigSpec.Builder b) {
			b.comment("Conversions in the Visceral Heap (standing on flesh, killed by a flesh mob) and their effect.")
					.push("conversion");
			standing = b.comment("Villagers, witches, wandering traders and pillagers standing on flesh in the Heap",
					"shake and turn into flesh mobs (tag #creativeflesh:flesh_converts/standing).")
					.define("standingConversion", true);
			standConvertTicks = b.comment("Ticks on flesh before a standing conversion (20 = 1 second). Leaving flesh",
					"or the Heap cancels it; back on flesh starts the full time again.")
					.defineInRange("standConvertTicks", 200, 20, 72000);
			standCheckTicks = b.comment("How often (ticks) a mob's ground and biome are checked for a standing conversion.")
					.defineInRange("standCheckTicks", 20, 1, 200);
			death = b.comment("Mobs and players killed by a flesh mob in the Heap (not while burning) come back as flesh",
					"mobs.").define("deathConversion", true);
			largeAnimalWidth = b.comment("An animal at least this wide (blocks) becomes a Flesh Animal, a narrower one a",
					"Pincher. Tags #creativeflesh:flesh_converts/large and /small override it.")
					.defineInRange("largeAnimalWidth", 0.9, 0.0, 16.0);
			dustPerBlock = b.comment("Conversion effect: red dust particles per cubic block of the old mob's hitbox.")
					.defineInRange("dustPerBlock", 40.0, 0.0, 1000.0);
			dustMin = b.comment("Fewest red dust particles per conversion.").defineInRange("dustMin", 20, 0, 4000);
			dustMax = b.comment("Most red dust particles per conversion.").defineInRange("dustMax", 400, 0, 4000);
			chunksPerBlock = b.comment("Falling flesh chunk particles per cubic block of the old mob's hitbox.")
					.defineInRange("chunksPerBlock", 8.0, 0.0, 1000.0);
			chunksMin = b.comment("Fewest flesh chunk particles per conversion.").defineInRange("chunksMin", 6, 0, 1000);
			chunksMax = b.comment("Most flesh chunk particles per conversion.").defineInRange("chunksMax", 80, 0, 1000);
			chunkScale = b.comment("Size of a flesh chunk particle against a normal item-break particle.")
					.defineInRange("chunkScale", 2.0, 0.1, 8.0);
			sound = b.comment("Sound played at a conversion (a sound event id; empty = none).")
					.define("sound", "flesh_that_hates:block.flesh_block.break");
			soundVolume = b.comment("Volume of the conversion sound.").defineInRange("soundVolume", 1.0, 0.0, 4.0);
			b.pop();
		}
	}

	/**
	 * {@code [incubators]}: claims, lifeforce, spawning, buffs, promotion, particles and floating (FTH plan section 5,
	 * plan_creative_flesh.md D7). Values are A4 first guesses, tuned in the eval (D11).
	 */
	public static final class Incubators {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue smallClaimRadius;
		public final ForgeConfigSpec.IntValue bigClaimRadius;
		public final ForgeConfigSpec.IntValue smallMaxCapacitySubs;
		public final ForgeConfigSpec.IntValue bigMaxCapacitySubs;
		public final ForgeConfigSpec.IntValue smallSubLimit;
		public final ForgeConfigSpec.IntValue bigSubLimit;
		public final ForgeConfigSpec.DoubleValue smallCapacity;
		public final ForgeConfigSpec.DoubleValue bigCapacity;
		public final ForgeConfigSpec.DoubleValue smallSubCapacity;
		public final ForgeConfigSpec.DoubleValue bigSubCapacity;
		public final ForgeConfigSpec.DoubleValue smallGain;
		public final ForgeConfigSpec.DoubleValue bigGain;
		public final ForgeConfigSpec.DoubleValue subGain;
		public final ForgeConfigSpec.IntValue smallSpawnCap;
		public final ForgeConfigSpec.IntValue bigSpawnCap;
		public final ForgeConfigSpec.IntValue subSpawnCap;
		public final ForgeConfigSpec.DoubleValue lfPerHealth;
		public final ForgeConfigSpec.DoubleValue fleshDeathShare;
		public final ForgeConfigSpec.DoubleValue despawnRefund;
		public final ForgeConfigSpec.BooleanValue inheritTank;
		public final ForgeConfigSpec.IntValue spawnInterval;
		public final ForgeConfigSpec.IntValue playerRange;
		public final ForgeConfigSpec.IntValue spawnRadius;
		public final ForgeConfigSpec.IntValue placementTries;
		public final ForgeConfigSpec.IntValue emergeTicks;
		public final ForgeConfigSpec.BooleanValue fallbackSpawnRules;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> pool;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> bigMainOnly;
		public final ForgeConfigSpec.ConfigValue<List<? extends String>> ceilingMobs;
		public final ForgeConfigSpec.BooleanValue summonsOutsideClaims;
		public final ForgeConfigSpec.IntValue smallBuffRadius;
		public final ForgeConfigSpec.IntValue bigBuffRadius;
		public final ForgeConfigSpec.IntValue smallStrength;
		public final ForgeConfigSpec.IntValue bigStrength;
		public final ForgeConfigSpec.IntValue smallRegeneration;
		public final ForgeConfigSpec.IntValue bigRegeneration;
		public final ForgeConfigSpec.IntValue smallResistance;
		public final ForgeConfigSpec.IntValue bigResistance;
		public final ForgeConfigSpec.IntValue buffInterval;
		public final ForgeConfigSpec.IntValue buffDuration;
		public final ForgeConfigSpec.DoubleValue promoteFill;
		public final ForgeConfigSpec.DoubleValue promoteSpent;
		public final ForgeConfigSpec.DoubleValue promoteCost;
		public final ForgeConfigSpec.BooleanValue particles;
		public final ForgeConfigSpec.IntValue pulseInterval;
		public final ForgeConfigSpec.IntValue pulseCount;
		public final ForgeConfigSpec.DoubleValue dripChance;
		public final ForgeConfigSpec.IntValue bigDripInterval;
		public final ForgeConfigSpec.DoubleValue bigChunkChance;
		public final ForgeConfigSpec.IntValue ringInterval;
		public final ForgeConfigSpec.IntValue ringPoints;
		public final ForgeConfigSpec.IntValue hoverMin;
		public final ForgeConfigSpec.IntValue hoverMax;
		public final ForgeConfigSpec.IntValue wallClearance;
		public final ForgeConfigSpec.DoubleValue nudge;

		Incubators(ForgeConfigSpec.Builder b) {
			b.comment("Incubators and lifeforce (LF): claims, the tank, spawning, buffs, promotion, particles, floating.")
					.push("incubators");
			enabled = b.comment("Incubators claim chunks, collect lifeforce and spawn flesh mobs from it. Off: incubators",
					"do nothing (as since the removal of their upstream ticks).").define("enabled", true);
			smallClaimRadius = b.comment("Chunks claimed around a small main incubator's chunk (1 = 3 x 3).")
					.defineInRange("smallClaimRadius", 1, 0, 4);
			bigClaimRadius = b.comment("Chunks claimed around a big main incubator's chunk (2 = 5 x 5).")
					.defineInRange("bigClaimRadius", 2, 0, 6);
			smallMaxCapacitySubs = b.comment("Subs that add capacity, gain and cap to a small main; further subs add nothing.")
					.defineInRange("smallMaxCapacitySubs", 5, 0, 64);
			bigMaxCapacitySubs = b.comment("Subs that add capacity, gain and cap to a big main.")
					.defineInRange("bigMaxCapacitySubs", 5, 0, 64);
			smallSubLimit = b.comment("A small main's own spawns pick no incubator once it has this many subs.")
					.defineInRange("smallSubLimit", 5, 0, 64);
			bigSubLimit = b.comment("A big main's own spawns pick no incubator once it has this many subs.")
					.defineInRange("bigSubLimit", 10, 0, 64);
			smallCapacity = b.comment("Tank of a small main (LF).").defineInRange("smallCapacity", 200.0, 0.0, 1.0E6);
			bigCapacity = b.comment("Tank of a big main (LF).").defineInRange("bigCapacity", 1000.0, 0.0, 1.0E6);
			smallSubCapacity = b.comment("Capacity a counted small sub adds.").defineInRange("smallSubCapacity", 100.0, 0.0, 1.0E6);
			bigSubCapacity = b.comment("Capacity a counted big sub adds.").defineInRange("bigSubCapacity", 200.0, 0.0, 1.0E6);
			smallGain = b.comment("Passive LF per minute of a small main, only while the main's chunk is loaded.")
					.defineInRange("smallGain", 2.0, 0.0, 1.0E4);
			bigGain = b.comment("Passive LF per minute of a big main.").defineInRange("bigGain", 6.0, 0.0, 1.0E4);
			subGain = b.comment("Passive LF per minute each counted sub adds.").defineInRange("subGain", 1.0, 0.0, 1.0E4);
			smallSpawnCap = b.comment("Alive mobs a small main's group may have spawned at once.")
					.defineInRange("smallSpawnCap", 4, 0, 256);
			bigSpawnCap = b.comment("Alive mobs a big main's group may have spawned at once.")
					.defineInRange("bigSpawnCap", 10, 0, 256);
			subSpawnCap = b.comment("Spawned cap each counted sub adds.").defineInRange("subSpawnCap", 2, 0, 256);
			lfPerHealth = b.comment("A death in a claimed chunk that does not convert gives the claimer the victim's max",
					"health times this (a player at 20 health: 20).").defineInRange("lfPerHealth", 1.0, 0.0, 100.0);
			fleshDeathShare = b.comment("A killed flesh mob gives this share of its spawn cost instead (A3).")
					.defineInRange("fleshDeathShare", 0.5, 0.0, 10.0);
			despawnRefund = b.comment("A despawned flesh mob returns this share of its cost to the incubator that spawned it.")
					.defineInRange("despawnRefund", 1.0, 0.0, 10.0);
			inheritTank = b.comment("When a main dies, the promoted oldest sub keeps the dead main's LF (up to its capacity).")
					.define("inheritTank", true);
			spawnInterval = b.comment("Ticks between spawn tries of each incubator (a sub draws on its main's tank).")
					.defineInRange("spawnInterval", 200, 20, 72000);
			playerRange = b.comment("An incubator spawns only with a player within this many blocks.")
					.defineInRange("playerRange", 64, 1, 256);
			spawnRadius = b.comment("Spawns land within this many blocks of the incubator, inside its main's claim.")
					.defineInRange("spawnRadius", 16, 2, 48);
			placementTries = b.comment("Random spots tried per spawn before giving up.")
					.defineInRange("placementTries", 24, 1, 256);
			emergeTicks = b.comment("Ticks a mob takes to emerge from a flesh face (no damage meanwhile); 0 = appear at once.")
					.defineInRange("emergeTicks", 20, 0, 200);
			fallbackSpawnRules = b.comment("The fallback placement (no free flesh face) also checks the mob's own spawn rules.")
					.define("fallbackSpawnRules", true);
			pool = b.comment("Spawn pool: \"<mob id> <weight> <cost in LF>\". The cost is also what a Herpad's or Cradle's",
					"summon draws from the claim's tank, half of it is the LF a killed one gives (fleshDeathShare).")
					.defineListAllowEmpty(List.of("pool"), () -> List.of(
							"flesh_that_hates:scp_6103 20 10", "flesh_that_hates:scp_6107 14 15",
							"flesh_that_hates:scp_6102 16 20", "flesh_that_hates:scp_6101 6 25",
							"flesh_that_hates:scp_6105 10 30", "flesh_that_hates:scp_6109 10 40",
							"flesh_that_hates:scp_6108 8 80", "flesh_that_hates:scp_61011 3 60",
							"flesh_that_hates:scp_61010 3 100", "flesh_that_hates:small_scp_6106 2 150",
							"flesh_that_hates:big_scp_6106 1 600", "flesh_that_hates:infected_pillager 0 25"),
							o -> o instanceof String s && s.trim().split("\\s+").length == 3);
			bigMainOnly = b.comment("Pool entries only a big main picks (small mains get big incubators by promotion).")
					.defineListAllowEmpty(List.of("bigMainOnly"), () -> List.of("flesh_that_hates:big_scp_6106"),
							o -> o instanceof String);
			ceilingMobs = b.comment("Mobs that may also emerge from flesh ceilings (flyers).")
					.defineListAllowEmpty(List.of("ceilingMobs"), () -> List.of("flesh_that_hates:scp_6107"),
							o -> o instanceof String);
			summonsOutsideClaims = b.comment("Herpad and Cradle summons outside any claim happen free. Off: no tank, no summon.")
					.define("summonsOutsideClaims", false);
			smallBuffRadius = b.comment("A small main buffs flesh mobs within this many blocks.")
					.defineInRange("smallBuffRadius", 16, 0, 128);
			bigBuffRadius = b.comment("A big main buffs flesh mobs within this many blocks.")
					.defineInRange("bigBuffRadius", 32, 0, 128);
			smallStrength = b.comment("Strength level from a small main (0 = none).").defineInRange("smallStrength", 1, 0, 5);
			bigStrength = b.comment("Strength level from a big main.").defineInRange("bigStrength", 2, 0, 5);
			smallRegeneration = b.comment("Regeneration level from a small main.").defineInRange("smallRegeneration", 1, 0, 5);
			bigRegeneration = b.comment("Regeneration level from a big main.").defineInRange("bigRegeneration", 1, 0, 5);
			smallResistance = b.comment("Resistance level from a small main.").defineInRange("smallResistance", 0, 0, 4);
			bigResistance = b.comment("Resistance level from a big main.").defineInRange("bigResistance", 1, 0, 4);
			buffInterval = b.comment("Ticks between buff refreshes.").defineInRange("buffInterval", 40, 1, 1200);
			buffDuration = b.comment("Ticks each buff lasts (ambient, no particles).").defineInRange("buffDuration", 60, 1, 2400);
			promoteFill = b.comment("A small main promotes a Big Incubator at this share of its capacity or more ...")
					.defineInRange("promoteFill", 0.9, 0.0, 1.0);
			promoteSpent = b.comment("... with all its capacity subs and this much LF spent in total ...")
					.defineInRange("promoteSpent", 2000.0, 0.0, 1.0E7);
			promoteCost = b.comment("... and pays this much LF for it (paid from the tank, so it must stay under",
					"promoteFill x the small main's capacity: 0.9 x 700 = 630 at the defaults).")
					.defineInRange("promoteCost", 500.0, 0.0, 1.0E6);
			particles = b.comment("Incubator particles: heartbeat pulse, blood drips, chunk drips, the main's ring.")
					.define("particles", true);
			pulseInterval = b.comment("Ticks between heartbeat pulses of red dust.").defineInRange("pulseInterval", 40, 5, 1200);
			pulseCount = b.comment("Red dust particles per pulse.").defineInRange("pulseCount", 12, 0, 200);
			dripChance = b.comment("Chance per pulse of a Biomes O' Plenty blood drip under an incubator.")
					.defineInRange("dripChance", 0.25, 0.0, 1.0);
			bigDripInterval = b.comment("Ticks between the steady blood drips under a big incubator.")
					.defineInRange("bigDripInterval", 10, 1, 1200);
			bigChunkChance = b.comment("Chance per big drip of a falling flesh chunk as well.")
					.defineInRange("bigChunkChance", 0.3, 0.0, 1.0);
			ringInterval = b.comment("Ticks between steps of a main's ring of dark-red dust.")
					.defineInRange("ringInterval", 4, 1, 200);
			ringPoints = b.comment("Dust points of the ring per step.").defineInRange("ringPoints", 2, 1, 16);
			hoverMin = b.comment("A Big Incubator floats at least this many blocks over the floor.")
					.defineInRange("hoverMin", 1, 0, 16);
			hoverMax = b.comment("... and at most this many.").defineInRange("hoverMax", 3, 0, 16);
			wallClearance = b.comment("Blocks of air a floating Big Incubator keeps from walls on its sides.")
					.defineInRange("wallClearance", 3, 0, 8);
			nudge = b.comment("A Big Incubator drifts by up to this many blocks when its chunk loads, if the path is free.")
					.defineInRange("nudge", 1.0, 0.0, 4.0);
			b.pop();
		}
	}

	/** {@code incubator/Awareness} (row mod-integration #200). */
	public static final class Awareness {
		public final ForgeConfigSpec.BooleanValue enabled;
		public final ForgeConfigSpec.IntValue fleshTouches;
		public final ForgeConfigSpec.IntValue smallRange;
		public final ForgeConfigSpec.IntValue bigRange;
		public final ForgeConfigSpec.IntValue forgetTicks;
		public final ForgeConfigSpec.BooleanValue mobsInvestigate;
		public final ForgeConfigSpec.DoubleValue investigateSpeed;
		public final ForgeConfigSpec.DoubleValue extraSpawnShare;

		Awareness(ForgeConfigSpec.Builder b) {
			b.comment("Colony awareness: a main incubator notices players who damage its flesh or mobs and remembers the spot.")
					.push("awareness");
			enabled = b.comment("Incubators notice damage.").define("enabled", true);
			fleshTouches = b.comment("Different flesh blocks one player breaks or steps on before a main notices. One hit on a",
					"flesh mob is always enough.").defineInRange("fleshTouches", 10, 1, 1000);
			smallRange = b.comment("A small main notices this many blocks around it (and in its claim).")
					.defineInRange("smallRange", 70, 0, 1000);
			bigRange = b.comment("A big main notices this many blocks around it; small ones in its range leave it to the big one.")
					.defineInRange("bigRange", 210, 0, 1000);
			forgetTicks = b.comment("Ticks after the last damage until the spot is forgotten (24000 = 1 day).")
					.defineInRange("forgetTicks", 72000, 20, 10000000);
			mobsInvestigate = b.comment("Flesh mobs without a target walk to the spot and look around.").define("mobsInvestigate", true);
			investigateSpeed = b.comment("Speed modifier on the way there.").defineInRange("investigateSpeed", 1.0, 0.1, 5.0);
			extraSpawnShare = b.comment("While a spot is remembered, spawn tries come twice as often; the extra ones use at most",
					"this share of the tank. 0 = no extra tries.").defineInRange("extraSpawnShare", 0.5, 0.0, 1.0);
			b.pop();
		}
	}
}
