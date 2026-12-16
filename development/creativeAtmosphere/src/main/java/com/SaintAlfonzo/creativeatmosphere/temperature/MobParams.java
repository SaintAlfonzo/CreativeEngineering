// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * The numbers of the mob rules (plan_cold_sweat.md 2.8, rows temperature #9, #21 to #25; [temperature.mobs] in
 * creativeatmosphere-common.toml). Pure Java, so the headless harness (tools/temperature_test MobRulesTest) checks the
 * shipped defaults. {@link MobConfig} builds a copy from the file.
 */
public final class MobParams {

	public static final MobParams DEFAULTS = new MobParams();

	/** Ticks between two readings of one mob (staggered by entity id), CS-78: calm places every 15 s, near extreme
	 *  temperatures (lava, fire, snow, 2 or more levels outside the range) every 3 s. */
	public int intervalCalm = 300;
	public int intervalNear = 60;
	/** Mobs within the same 8x8x8 cell (and sky and water state) share one reading for {@link #intervalNear} ticks. */
	public boolean shareCells = true;
	/** Heat and cold sources (2.11) count for mobs too. */
	public boolean sources = true;

	/** Animals: the flat pull toward the middle of their range, in levels (2.8). */
	public int animalPull = 1;
	/** Spawn acclimation caps (EX-10), in points: animals and water mobs, villagers, pillagers and witches. */
	public double animalAcclimation = 45;
	public double villagerAcclimation = 45;
	public double raiderAcclimation = 30;
	/** Wandering traders: cap, and points per reading the acclimation moves toward comfortable (row temperature #94). */
	public double traderAcclimation = 90;
	public double traderPullStep = 7.5;
	/** Depth-acclimated mobs (CS-144, the cave centipede): cap of the shift that makes their first reading comfortable. */
	public double depthAcclimation = 45;
	/** Points per worn clothing piece: warm clothing on the cold side, cooling clothing on the hot side (CS-75). */
	public double gearPoints = 7.5;
	/** Villagers in cold biomes: boots chance, then of those: chestplate only, leggings only, both (2.8). */
	public double bootsChance = 0.9;
	public double chestOnly = 0.38, legsOnly = 0.38, chestAndLegs = 0.25;

	/** Damage: amount and ticks between hits at "1 heart every 10 s" (2.8). */
	public double damage = 2;
	public int damageTicks = 200;
	/** EX-10: Nether mobs take this many times the damage, this many times as often; the fire family its own. */
	public double netherMultiplier = 1.5;
	public double fireMultiplier = 2;

	/** Undead (CS-76, row temperature #82): ticks at cold or hot before turning, and at freezing or burning. */
	public int convertTicks = 1200;
	public int convertExtremeTicks = 200;
	/** Skeleton arrows: inaccuracy times this when cold (vanilla 14 - 4 x difficulty). */
	public double aimMultiplier = 2.5;
	public double aimAdd = 4;
	/** Frostbitten Backport's entity id; the cold zombie conversion is skipped while it is not registered. */
	public String frostbittenId = "frostbittenbackport:frostbitten";
	/** The 26.4 Parched (CS-120): a hot skeleton turns into it; skipped while it is not registered. */
	public String parchedId = "frostbittenbackport:parched";

	/** Jump multipliers by level, freezing to burning (2.8). */
	public double[] slimeJump = {0, 0.5, 0.75, 1, 1.1, 1.25, 1.5};
	public double[] magmaJump = {0, 0, 0.25, 0.5, 0.75, 1, 1.25};
	/** Hot slimes split: chance a minute at hot and at burning. */
	public double splitHot = 0.10, splitBurning = 0.30;
	/** Creeper explosion knockback by level, freezing to burning (#25: 0.25x to 3x). */
	public double[] creeperKnockback = {0.25, 0.5, 0.75, 1, 1.5, 2.25, 3};

	/** A chance per minute as a chance per reading every {@code ticks}. */
	public static double perReading(double perMinute, int ticks) {
		if (perMinute <= 0) return 0;
		if (perMinute >= 1) return 1;
		return 1 - Math.pow(1 - perMinute, ticks / 1200.0);
	}
}
