// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

/**
 * Where the body drifts to (plan_cold_sweat.md 2.7, 2.13, EX-11, EX-13, CS-59; rows temperature #8, #18, #19): the
 * clothing table, Cold Sweat insulation on top, the Hearth, Boiler and Icebox, acclimation and food. Pure Java, no
 * Minecraft classes; tested by tools/test_temperature.sh. The game side is {@link Clothing}, {@link Acclimation} and
 * {@link FoodTemp}.
 */
public final class ClothingRules {

	private ClothingRules() {}

	/** What one worn piece is, for the clothing table. HARD = netherite and echo. */
	public enum Kind {
		NONE, PLAIN, WARM, METAL, HARD, FELSIC, DRAGON;

		/** Counts as cool clothing for the drift speed (EX-11): everything that cools in heat. */
		public boolean cool() {
			return this == METAL || this == HARD || this == FELSIC || this == DRAGON;
		}
	}

	/** Slots in {@link TempParams#slotShares} order. */
	public static final int HEAD = 0, CHEST = 1, LEGS = 2, FEET = 3;

	static double share(Kind[] slots, TempParams p, Kind... kinds) {
		double s = 0;
		for (int i = 0; i < slots.length && i < p.slotShares.length; i++) {
			for (Kind k : kinds) {
				if (slots[i] == k) {
					s += p.slotShares[i];
					break;
				}
			}
		}
		return s;
	}

	public static boolean fullSet(Kind[] slots, Kind kind) {
		if (slots.length < 4) return false;
		for (Kind k : slots) if (k != kind) return false;
		return true;
	}

	/** Insulation points as an offset in points, capped (Cold Sweat 2.4.5 values: a sewn goat fur is 2, leather 1). */
	public static double insulation(double points, TempParams p) {
		return Math.min(Math.max(0, points) * p.insulationPerPoint, p.insulationMax) * p.levelPoints;
	}

	/**
	 * The clothing table (2.7) for the surroundings {@code world}: the temperature the body drifts to. Heat is above
	 * comfortable's middle, cold below it. Metal cools by metalHeat levels in heat (not while in fire or lava) and
	 * cools by metalCold levels in cold, never pushing below the freezing edge; warm clothing warms by warmCold in cold;
	 * netherite and echo (and partial Felsic or dragon sets) and the insulation move toward the middle and never past
	 * it. A full Felsic set is heat immune (never above the middle); a full dragon set is the middle.
	 */
	public static double target(double world, Kind[] slots, double coldIns, double heatIns, boolean inFire, TempParams p) {
		double c = TempScale.comfortableCenter(p), lv = p.levelPoints;
		if (fullSet(slots, Kind.DRAGON)) return c;
		double metal = share(slots, p, Kind.METAL);
		double hard = share(slots, p, Kind.HARD, Kind.FELSIC, Kind.DRAGON);
		double warm = share(slots, p, Kind.WARM);
		double t = world;
		if (world > c) {
			if (!inFire) t -= metal * p.metalHeat * lv;
			double toward = hard * p.hardHeat * lv + insulation(heatIns, p);
			if (t > c) t = Math.max(c, t - toward);
			if (fullSet(slots, Kind.FELSIC)) t = Math.min(t, c);
		} else if (world < c) {
			double floor = p.edges[0];
			if (t > floor) t = Math.max(floor, t - metal * p.metalCold * lv);
			t += warm * p.warmCold * lv;
			double toward = hard * p.hardCold * lv + insulation(coldIns, p);
			if (t < c) t = Math.min(c, t + toward);
		}
		return TempScale.clamp(t);
	}

	/**
	 * Cold Sweat's Hearth, Boiler and Icebox (its Warmth and Frigidness effects, strength = amplifier + 1, 0 = none):
	 * like its own thermal source modifier, a share strength / 10 of the way to comfortable's middle, warming below it
	 * and cooling above it.
	 */
	public static double thermal(double t, int warming, int cooling, TempParams p) {
		double c = TempScale.comfortableCenter(p);
		int s = t < c ? warming : t > c ? cooling : 0;
		if (s <= 0) return t;
		double f = Math.min(1.0, s / 10.0 * p.thermalStrength);
		return t + (c - t) * f;
	}

	// ── acclimation (CS-59) ─────────────────────────────────────────────

	/** Where acclimation heads in surroundings {@code world}: a share of the distance from the middle, at most {@code max}. */
	public static double acclimationTarget(double world, double max, TempParams p) {
		double m = Math.max(0, max);
		double want = (world - TempScale.comfortableCenter(p)) * p.acclimationShare;
		return Math.max(-m, Math.min(m, want));
	}

	/** One step toward the target: from 0 to the most in acclimationDays in-game days (1200 s each). */
	public static double acclimationStep(double current, double target, double seconds, double max, TempParams p) {
		if (!p.acclimation || p.acclimationDays <= 0) return target;
		double rate = Math.max(0, max) / (p.acclimationDays * 1200.0) * seconds;
		if (Math.abs(target - current) <= rate) return target;
		return current + Math.signum(target - current) * rate;
	}

	/**
	 * The value levels are read from: the level edges move by the acclimation (+ = used to heat: every edge moves up),
	 * the same as reading {@code t - shift} on the unmoved edges.
	 */
	public static double felt(double t, double shift) {
		return t - shift;
	}

	// ── food (2.13) ─────────────────────────────────────────────────────

	/**
	 * Offset food adds to the body: warm food up to foodWarm but never past comfortable's top edge, cold food down to
	 * foodCold but never past its bottom edge, spicy foodSpicy on top with no cap.
	 */
	public static double foodOffset(double body, boolean warmed, boolean chilled, boolean spicy, TempParams p) {
		double t = body;
		if (warmed) {
			double top = p.edges[3] - 0.01;
			if (t < top) t = Math.min(top, t + p.foodWarm);
		}
		if (chilled) {
			double bottom = p.edges[2];
			if (t > bottom) t = Math.max(bottom, t - p.foodCold);
		}
		if (spicy) t += p.foodSpicy;
		return TempScale.clamp(t) - body;
	}

	/** Cold Sweat body units (its -100 to 100 core) to points. */
	public static double fromColdSweatBody(double units, TempParams p) {
		return units * p.coldSweatBodyPoints;
	}
}
