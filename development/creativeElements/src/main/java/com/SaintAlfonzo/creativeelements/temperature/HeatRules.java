// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;

/**
 * Pure rules of phase 5 (plan_cold_sweat.md 2.9 to 2.11): water temperature, how heat and cold sources combine,
 * wetness and drying, waterskins, cauldron mixing, the keg's steps and speed. No game classes; tested headless by
 * tools/test_temperature.sh (HeatRulesTest). Game side: {@link BlockHeat}, {@link Wetness}, {@link WaterTemp}.
 */
public final class HeatRules {

	private HeatRules() {}

	// ── water (2.10) ────────────────────────────────────────────────────

	/**
	 * Water by the biome's seasonal base (biome and season only, no weather, time or height): one level below it,
	 * never above warm; warm in warm oceans. So warm oceans, deserts and arid biomes warm, tropical and dry comfortable
	 * in their dry season, temperate chilly, chilly biomes cold, cold biomes freezing (the 2.10 table).
	 */
	public static double water(double seasonalBase, boolean warmWater, TempParams p, HeatParams h) {
		int i = TempScale.levelOf(seasonalBase, p).ordinal() - h.waterLevelsBelow;
		if (warmWater) i = Math.max(i, Level.WARM.ordinal());
		i = Math.max(0, Math.min(Level.values().length - 1, i));
		return Math.min(h.waterMax, TempScale.center(Level.values()[i], p));
	}

	/** Kelvin (Forge fluid temperature) to the scale: Celsius through the display mapping, clamped. */
	public static double fromKelvin(int kelvin, TempParams p) {
		return TempScale.clamp(TempScale.fromCelsius(kelvin - 273.15, p));
	}

	// ── sources (2.11) ──────────────────────────────────────────────────

	/** Distance falloff: 1 beside the target, 0 past the reach. */
	public static double falloff(double distance, HeatParams h) {
		return Math.max(0, 1 - distance / (h.reach + 1.0));
	}

	/**
	 * Weight of one source: falloff times the wall share per wall; a source under water heats it through blocks at
	 * {@link HeatParams#belowWater} times (no wall loss).
	 */
	public static double weight(double distance, int walls, boolean belowWater, HeatParams h) {
		double f = falloff(distance, h);
		if (belowWater) return f * h.belowWater;
		return f * Math.pow(h.wall, walls);
	}

	/**
	 * The surroundings after sources. Every source pulls toward its own temperature by (difference x weight x share);
	 * the warming pulls add up, never past the warmest source, and the cooling pulls the same way down. Skips (2.11):
	 * heat in the Nether, cold where it is already cold or colder, everything in the End.
	 *
	 * @param temps   each source's temperature
	 * @param weights each source's {@link #weight}
	 * @param count   how many of the arrays are filled
	 */
	public static double applySources(double base, double[] temps, double[] weights, int count, boolean nether,
			boolean end, TempParams p, HeatParams h) {
		if (end || count == 0) return base;
		boolean coldSkip = base < p.edges[1];
		double up = 0, down = 0, warmest = base, coldest = base;
		for (int i = 0; i < count; i++) {
			double t = temps[i], w = weights[i];
			if (w <= 0) continue;
			if (t > base) {
				// a cold source (ice, powder snow, under comfortable) never warms a colder place (temperature #47)
				if (nether || t < TempScale.comfortableCenter(p)) continue;
				up += (t - base) * w * h.share;
				warmest = Math.max(warmest, t);
			} else if (t < base) {
				if (coldSkip) continue;
				down += (base - t) * w * h.share;
				coldest = Math.min(coldest, t);
			}
		}
		return TempScale.clamp(base + Math.min(up, warmest - base) - Math.min(down, base - coldest));
	}

	/** Whether any source could change {@code base} (the scan is skipped otherwise). */
	public static boolean worthScanning(double base, boolean nether, boolean end, double hottest, double coldest,
			TempParams p, HeatParams h) {
		if (end) return false;
		boolean heat = !nether && hottest > base;
		boolean cold = base >= p.edges[1] && coldest < base;
		boolean soul = base != h.soulTarget && !(nether && base < h.soulTarget);
		return heat || cold || soul;
	}

	// ── fluids the player is in (2.10) ──────────────────────────────────

	/** In a fluid: the surroundings move to the fluid's temperature by how deep the player is in it (0 to 1). */
	public static double inFluid(double world, double fluid, double submerged) {
		double s = Math.max(0, Math.min(1, submerged));
		return world + (fluid - world) * s;
	}

	/** Lava (2.10): the body is hot at once, burning after {@code lavaBurningTicks}. */
	public static double lavaBody(double body, int ticksInLava, TempParams p, HeatParams h) {
		double floor = ticksInLava >= h.lavaBurningTicks ? p.edges[5] : p.edges[4];
		return Math.max(body, floor);
	}

	// ── wetness (2.9) ───────────────────────────────────────────────────

	/** A wet player's surroundings: pulled toward the water's temperature by wetness x {@code wetShare}. */
	public static double wet(double world, double wetness, double waterTemp, HeatParams h) {
		if (wetness <= 0) return world;
		return world + (waterTemp - world) * Math.min(1, wetness) * h.wetShare;
	}

	/** Wetness dried in one second at temperature {@code t}: never in the End, {@code netherDry} times in the Nether. */
	public static double dryPerSecond(double t, boolean nether, boolean end, HeatParams h) {
		if (end) return 0;
		double c = TempScale.clamp(t);
		double seconds = c <= 50 ? TempCurves.lerp(c, 0, h.drySecondsCold, 50, h.drySecondsMid)
				: TempCurves.lerp(c, 50, h.drySecondsMid, 100, h.drySecondsHot);
		double rate = seconds <= 0 ? 1 : 1 / seconds;
		return nether ? rate * h.netherDry : rate;
	}

	/** Rain soaks a second's worth, up to {@code rainMax}; wetter players stay as wet. */
	public static double rain(double wetness, HeatParams h) {
		return wetness >= h.rainMax ? wetness : Math.min(h.rainMax, wetness + h.rainPerSecond);
	}

	/** The water temperature of mixed wetness: weighted by how much each adds. */
	public static double mixWater(double oldWet, double oldTemp, double addWet, double addTemp) {
		double total = oldWet + addWet;
		if (total <= 0) return addTemp;
		return (oldTemp * oldWet + addTemp * addWet) / total;
	}

	// ── waterskins and cauldrons (2.9) ──────────────────────────────────

	/**
	 * A drink: the body moves toward the water at most {@code drinkPoints}. In the Nether (2.9) a drink only helps
	 * against burning: it can only lower the body, and never below hot's bottom edge.
	 */
	public static double drink(double body, double water, boolean nether, TempParams p, HeatParams h) {
		double delta = Math.max(-h.drinkPoints, Math.min(h.drinkPoints, water - body));
		if (!nether) return TempScale.clamp(body + delta);
		double floor = p.edges[4];
		if (body <= floor || delta >= 0) return body;
		return Math.max(floor, body + delta);
	}

	/** Waterskins held in the hotbar or offhand: each pulls {@code heldShare} toward its water, at most {@code heldMax}. */
	public static double held(double world, double[] waters, int count, HeatParams h) {
		if (count == 0) return world;
		double sum = 0;
		for (int i = 0; i < count; i++) sum += waters[i];
		double share = Math.min(h.heldMax, h.heldShare * count);
		return world + (sum / count - world) * share;
	}

	/** Cauldron mixing: the average by levels (a bucket is 3, a waterskin or bottle 1). */
	public static double mix(double current, int currentLevels, double added, int addedLevels) {
		int total = Math.max(0, currentLevels) + Math.max(0, addedLevels);
		if (total == 0) return added;
		return (current * Math.max(0, currentLevels) + added * Math.max(0, addedLevels)) / total;
	}

	/** Cold Sweat's waterskin "Temperature" (-50 to 50, 0 neutral) to the water it holds. */
	public static double skinWater(double coldSweatTemp, boolean marked, HeatParams h) {
		if (coldSweatTemp == 0 && !marked) return h.neutralSkin;
		return TempScale.clamp(50 + coldSweatTemp);
	}

	/** The water's temperature as Cold Sweat's waterskin value. */
	public static double skinColdSweat(double water) {
		return Math.max(-50, Math.min(50, water - 50));
	}

	// ── soul fire (CSD-2) ───────────────────────────────────────────────

	/** Standing in soul fire: the body cools by {@code points}, never below the soul target (warm). */
	public static double soulCool(double body, double points, HeatParams h) {
		if (body <= h.soulTarget) return body;
		return Math.max(h.soulTarget, body - points);
	}

	// ── kegs (2.11) ─────────────────────────────────────────────────────

	/** The keg's five steps on the new scale: 1 freezing and cold, 2 chilly, 3 comfortable, 4 warm, 5 hot and burning. */
	public static int kegStep(double t, TempParams p) {
		Level l = TempScale.levelOf(t, p);
		return switch (l) {
			case FREEZING, COLD -> 1;
			case CHILLY -> 2;
			case COMFORTABLE -> 3;
			case WARM -> 4;
			case HOT, BURNING -> 5;
		};
	}

	/** Fermenting speed: {@code kegSlow} at the cold edge of the keg's step, {@code kegFast} at its warm edge. */
	public static double kegSpeed(double t, TempParams p, HeatParams h) {
		int step = kegStep(t, p);
		double low = switch (step) {
			case 1 -> TempParams.MIN;
			case 2 -> p.edges[1];
			case 3 -> p.edges[2];
			case 4 -> p.edges[3];
			default -> p.edges[4];
		};
		double high = switch (step) {
			case 1 -> p.edges[1];
			case 2 -> p.edges[2];
			case 3 -> p.edges[3];
			case 4 -> p.edges[4];
			default -> TempParams.MAX;
		};
		double f = high > low ? (TempScale.clamp(t) - low) / (high - low) : 0.5;
		return h.kegSlow + (h.kegFast - h.kegSlow) * Math.max(0, Math.min(1, f));
	}
}
