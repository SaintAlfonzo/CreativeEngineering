// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * The rules of what each body temperature level does (plan_cold_sweat.md 2.6; rows temperature #6, #27, #33): which
 * level adds which feature, the trade-off numbers, damage gating (EX-9, EX-16), the frost overlay stage, and the
 * value Cold Sweat's own visual effects read. Pure Java, no Minecraft classes; tested by tools/test_temperature.sh.
 *
 * "A more extreme level also has all the effects of the milder ones on its side": {@link #has} is true for the level
 * that adds a feature and every level past it on the same side.
 */
public final class EffectRules {

	private EffectRules() {}

	/** One line of the 2.6 table each. The level is the one that adds it. */
	public enum Feature {
		// cold side
		HUNGER_COLD(Level.CHILLY), SLOW_BOW(Level.CHILLY), BREATH(Level.CHILLY), RESIST(Level.CHILLY),
		MINING_FATIGUE_COLD(Level.COLD), SLOWNESS_COLD(Level.COLD), SHIVER(Level.COLD), SLOW_ATTACK(Level.COLD),
		LOW_JUMP(Level.COLD),
		NO_SPRINT_COLD(Level.FREEZING), FROZEN_HEARTS(Level.FREEZING), ICE_OVERLAY(Level.FREEZING),
		FROST_DAMAGE(Level.FREEZING),
		// hot side
		HUNGER_WARM(Level.WARM), COSTLY_SPRINT(Level.WARM), SWEAT_MINOR(Level.WARM), SPEED(Level.WARM),
		// no Slowness on the hot side and burning may sprint (CS-217, row temperature #103)
		MINING_FATIGUE_HOT(Level.HOT), SWEAT(Level.HOT), VIEW_SWAY(Level.HOT), WEAK_ATTACK(Level.HOT),
		HEAT_BLUR(Level.BURNING), BURNING_HEARTS(Level.BURNING), HEAT_DAMAGE(Level.BURNING);

		public final Level from;

		Feature(Level from) {
			this.from = from;
		}
	}

	/** True when {@code level} has {@code f}: same side as the level that adds it, and at least as far from comfortable. */
	public static boolean has(Level level, Feature f) {
		int s = level.steps(), from = f.from.steps();
		return s != 0 && Integer.signum(s) == Integer.signum(from) && Math.abs(s) >= Math.abs(from);
	}

	/**
	 * Spicy food (2.13, row temperature #19) cancels every heat penalty except damage: every hot-side feature but the
	 * heat damage, the burning hearts that show it, and the speed trade-off (a bonus, not a penalty).
	 */
	public static boolean canceled(Feature f, boolean spicy) {
		return spicy && f.from.steps() > 0 && f != Feature.HEAT_DAMAGE && f != Feature.BURNING_HEARTS && f != Feature.SPEED;
	}

	/** {@link #has}, minus what spicy food cancels. */
	public static boolean active(Level level, Feature f, boolean spicy) {
		return has(level, f) && !canceled(f, spicy);
	}

	public static boolean hungry(Level l, boolean spicy) {
		return active(l, Feature.HUNGER_COLD, spicy) || active(l, Feature.HUNGER_WARM, spicy);
	}

	public static boolean miningFatigue(Level l, boolean spicy) {
		return active(l, Feature.MINING_FATIGUE_COLD, spicy) || active(l, Feature.MINING_FATIGUE_HOT, spicy);
	}

	/** Slowness at cold and freezing only: the heat levels never slow (CS-217). */
	public static boolean slowness(Level l, boolean spicy) {
		return active(l, Feature.SLOWNESS_COLD, spicy);
	}

	/** No sprinting at freezing only: burning may sprint (CS-217). */
	public static boolean noSprint(Level l, boolean spicy) {
		return active(l, Feature.NO_SPRINT_COLD, spicy);
	}

	/**
	 * Sprinting costs sprintJumpExtra more hunger at warm and hot; burning sprints at the normal cost (CS-217). The
	 * jump cost of {@link Feature#COSTLY_SPRINT} stays at burning.
	 */
	public static boolean costlySprint(Level l, boolean spicy) {
		return l != Level.BURNING && active(l, Feature.COSTLY_SPRINT, spicy);
	}

	/** Ticks between temperature damage hits (Spicy no longer speeds them up: CS-63 replaced that with burning, row temperature #71). */
	public static int damageInterval(Level l, boolean spicy, EffectParams e, TempParams p) {
		return Math.max(20, e.damageInterval);
	}

	/** What happens to a hit (CS-118, row temperature #71). */
	public enum HeatHit {
		/** Not heat damage, or nothing changes it. */
		NORMAL,
		/** Heat Immunity stops it. */
		STOPPED,
		/** Spicy: taken as burning damage, spicyBurnFactor times as much (Heat Immunity does not stop it). */
		BURN
	}

	/** A hit of heat damage (fire, lava, hot floor, heatstroke) while Spicy and Heat Immunity may be running. */
	public static HeatHit heatHit(boolean heat, boolean spicy, boolean immune) {
		if (!heat) return HeatHit.NORMAL;
		if (spicy) return HeatHit.BURN;
		return immune ? HeatHit.STOPPED : HeatHit.NORMAL;
	}

	/**
	 * Frost or heat damage is skipped while it would double other damage: heat damage does not stack with fire or lava
	 * (2.6), except when spicy food brought the burning (2.13: it stacks). Fire Resistance, a full Felsic set (EX-13)
	 * and Ice Resistance keep it out.
	 */
	public static boolean heatDamageBlocked(boolean onFireOrLava, boolean spicy, boolean fireResistant) {
		return fireResistant || (onFireOrLava && !spicy);
	}

	public static boolean hungry(Level l) {
		return has(l, Feature.HUNGER_COLD) || has(l, Feature.HUNGER_WARM);
	}

	public static boolean miningFatigue(Level l) {
		return has(l, Feature.MINING_FATIGUE_COLD) || has(l, Feature.MINING_FATIGUE_HOT);
	}

	public static boolean slowness(Level l) {
		return has(l, Feature.SLOWNESS_COLD);
	}

	public static boolean noSprint(Level l) {
		return has(l, Feature.NO_SPRINT_COLD);
	}

	/** No sleeping at freezing or burning only; hot and cold may sleep (CS-123, row temperature #42). */
	public static boolean noSleep(Level l) {
		return Math.abs(l.steps()) >= 3;
	}

	/** Trade-off speed bonus (CS-33): warm, hot, burning; the most extreme level's value only. */
	public static double speedBonus(Level l, EffectParams e) {
		return switch (l) {
			case WARM -> e.speedWarm;
			case HOT -> e.speedHot;
			case BURNING -> e.speedBurning;
			default -> 0;
		};
	}

	/** Trade-off damage reduction (CS-33): chilly, cold, freezing; the most extreme level's value only. */
	public static double resistance(Level l, EffectParams e) {
		return switch (l) {
			case CHILLY -> e.resistChilly;
			case COLD -> e.resistCold;
			case FREEZING -> e.resistFreezing;
			default -> 0;
		};
	}

	/** Difficulty as in Minecraft's Difficulty ids: 0 peaceful, 1 easy, 2 normal, 3 hard. */
	public static final int PEACEFUL = 0, EASY = 1;

	/**
	 * Health points of temperature damage to deal now (EX-9, EX-16, CS-57): none on peaceful and during the grace period;
	 * on easy never below half a heart; on normal and hard the full amount, which can kill.
	 */
	public static float damage(int difficulty, float health, int graceTicks, EffectParams e) {
		if (difficulty <= PEACEFUL || graceTicks > 0) return 0;
		float amount = (float) (e.damageHearts * 2.0);
		if (difficulty == EASY) amount = Math.min(amount, health - 1.0f);
		return Math.max(0, amount);
	}

	/** Frost overlay stage from the snow reached on the player, in layers: 0 none, 1 feet, 2 hands, 3 shoulders. */
	public static int frostStage(double layers, EffectParams e) {
		int stage = 0;
		for (int i = 0; i < e.frostDepths.length; i++) {
			if (layers >= e.frostDepths[i]) stage = i + 1;
		}
		return stage;
	}

	/** The frost melts at once at warm or above. */
	public static boolean frostMelts(Level l) {
		return l.steps() >= 1;
	}

	/**
	 * The body value Cold Sweat's visual effects read (its -100 to 100 body scale): piecewise linear through the level
	 * edges, so the edges map to -80, -50, -20, 20, 50, 80 whatever the config edges are (2.6: shivering, ice overlay,
	 * view sway and heat blur are Cold Sweat's effects fed the pack's body temperature, CS-58).
	 */
	public static double coldSweatBody(double t, TempParams p) {
		double[] from = new double[p.edges.length + 2];
		from[0] = TempParams.MIN;
		System.arraycopy(p.edges, 0, from, 1, p.edges.length);
		from[from.length - 1] = TempParams.MAX;
		double[] to = {-100, -80, -50, -20, 20, 50, 80, 100};
		if (from.length != to.length) return (t - TempScale.comfortableCenter(p)) * 2;
		if (t <= from[0]) return to[0];
		for (int i = 1; i < from.length; i++) {
			if (t <= from[i]) {
				double span = from[i] - from[i - 1];
				double f = span <= 0 ? 1 : (t - from[i - 1]) / span;
				double v = to[i - 1] + (to[i] - to[i - 1]) * f;
				// comfortable maps to 0 throughout (Cold Sweat's effects start outside its own +/-20 anyway)
				return (i == 4) ? 0 : v;
			}
		}
		return to[to.length - 1];
	}

	/**
	 * Bow draw: hold the draw back one tick every this many ticks. 20% slower means 1.25x the time, so one tick in
	 * every 4 (0.8 / 0.2). 0 = never.
	 */
	public static int bowTickEvery(EffectParams e) {
		if (e.bowDrawSlow <= 0) return 0;
		if (e.bowDrawSlow >= 0.5) return 1;
		return Math.max(1, (int) Math.round((1.0 - e.bowDrawSlow) / e.bowDrawSlow));
	}

	// ── level effect swaps (CS-106, row temperature #52) ───────────────

	public enum Swap {
		/** Nothing to do: the level effect is the wanted one. */
		NONE,
		/** Swap now: take the old effect off, put the wanted one on. */
		APPLY,
		/** Inside the cooldown: wait; the next evaluation after it applies the level then wanted. */
		WAIT
	}

	/**
	 * Whether the level effect swaps (CS-106): a change of level swaps once {@code swapCooldown} ticks passed since the
	 * last swap; inside it the change waits for the first evaluation after it (one queued evaluation, the level wanted
	 * then). The cooldown also holds the event evaluations (join, respawn, gamemode switch, reload; CS-136).
	 * {@code missing} (the applied level's effect is gone, e.g. after a respawn) re-applies it under the same cooldown;
	 * {@code force} (the once-a-minute safety check) applies at once.
	 */
	public static Swap swap(Level applied, Level wanted, long now, long lastSwap, boolean force, boolean missing, EffectParams e) {
		if (force) return Swap.APPLY;
		if (applied == wanted && !missing) return Swap.NONE;
		return now - lastSwap >= e.swapCooldown ? Swap.APPLY : Swap.WAIT;
	}

	/** As {@link #swap(Level, Level, long, long, boolean, boolean, EffectParams)} with nothing missing. */
	public static Swap swap(Level applied, Level wanted, long now, long lastSwap, boolean force, EffectParams e) {
		return swap(applied, wanted, now, lastSwap, force, false, e);
	}

	/** A safety check is due: {@code safetyCheck} ticks since the last one. */
	public static boolean safetyDue(long now, long lastCheck, EffectParams e) {
		return now - lastCheck >= e.safetyCheck;
	}

	/**
	 * The body value that puts the felt temperature in the middle of {@code level} ({@code /effect give} of a level,
	 * CS-106): felt = body + offset, where offset is the food and acclimation difference now.
	 */
	public static double bodyForLevel(Level level, double body, double felt, TempParams p) {
		return TempScale.clamp(TempScale.center(level, p) + (body - felt));
	}
}
