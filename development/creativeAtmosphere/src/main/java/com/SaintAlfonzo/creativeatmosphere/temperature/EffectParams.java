// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/**
 * Every number of what the player feels (plan_cold_sweat.md 2.6, 2.13 last bullet, EX-9, EX-16, CS-33; rows
 * temperature #6, #27, #33). The defaults here ARE the config defaults ({@code [temperature.effects]},
 * {@code [temperature.grace]}, {@code [temperature.frost]} in creativeatmosphere-common.toml, {@link EffectConfig}); the
 * headless harness reads the same. Shares are 0 to 1 (0.15 = 15%). Pure Java, no Minecraft classes.
 */
public final class EffectParams {

	public static final EffectParams DEFAULTS = new EffectParams();

	// ── penalties (2.6) ─────────────────────────────────────────────────
	/** Slowness at cold and hot (and the levels past them): movement speed share lost (vanilla Slowness I = 0.15). */
	public double slowness = 0.15;
	/** Mining Fatigue at cold and hot: mining speed share lost (CS-56; vanilla Mining Fatigue I would be 0.7). */
	public double miningPenalty = 0.3;
	/** Slower attacks at cold: attack speed share lost. */
	public double coldAttackSpeed = 0.2;
	/** Weaker attacks at hot: attack damage share lost. */
	public double hotAttackDamage = 0.15;
	/** Lower jumps at cold: jump speed kept (0.92 still clears one block; CS-56). */
	public double jumpFactor = 0.92;
	/** Lower still at freezing (row temperature #155): 0.9 clears one block by 0.05, so only from close by. */
	public double jumpFactorFreezing = 0.9;
	/** Hungry faster at chilly and warm: food exhaustion added a second (vanilla Hunger I adds 0.1). */
	public double hungerPerSecond = 0.05;
	/** Costly sprinting and jumping at warm: extra share of their vanilla food exhaustion. */
	public double sprintJumpExtra = 0.5;
	/** Slower bow draw at chilly: draw speed share lost. */
	public double bowDrawSlow = 0.2;

	// ── trade-off (CS-33, EX-13; row temperature #27) ───────────────────
	/** Movement speed bonus at warm, hot and burning (burning = Speed III). */
	public double speedWarm = 0.05, speedHot = 0.10, speedBurning = 0.60;
	/** Damage reduction at chilly, cold and freezing (freezing = Resistance III). */
	public double resistChilly = 0.05, resistCold = 0.10, resistFreezing = 0.60;

	// ── damage (2.6, EX-9) ──────────────────────────────────────────────
	/** Hearts of frost damage at freezing and of heat damage at burning, every damageInterval ticks. */
	public double damageHearts = 1.0;
	public int damageInterval = 60;

	// ── level effect swaps (CS-106, row temperature #52) ───────────────
	/** Ticks between two level effect swaps; a change inside it is applied once it ends (5 s). */
	public int swapCooldown = 180;
	/** Ticks between safety checks that put a missing or wrong level effect back (1 minute). */
	public int safetyCheck = 1200;

	// ── grace (EX-16) ───────────────────────────────────────────────────
	public boolean graceEnabled = true;
	/** Playtime without temperature damage for a new player, in ticks (1 hour). */
	public int graceTicks = 72000;
	/** A player whose playtime stat is below this at their first join after the update counts as new (1 minute). */
	public int graceNewPlayerTicks = 1200;

	// ── player frost overlay (row temperature #33) ──────────────────────
	/** Snow reached on the player, in layers (8 to a block): snowy feet, hands, shoulders. */
	public int[] frostDepths = {2, 10, 12};
	/** How long the frost stays after leaving the snow, in ticks (15 s). */
	public int frostTicks = 300;
}
