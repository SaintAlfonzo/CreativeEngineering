// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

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

	/** Weight of an open source one block away, edges and corners included: "beside" a keg or wine rack. */
	private static final double BESIDE = Math.sqrt(3) + 1e-6;

	/**
	 * A keg's or wine rack's reading outside a room: {@link #applySources}, and the sources beside it are enough for the
	 * next level (alcohol.md 10.13; VB-76, AL-41): at least warm when the sources warm it and open ones of warm or more
	 * are beside it, one at a comfortable base, two at a chilly one; chilly at a comfortable base when they cool it and one
	 * of chilly or less is. A cold or freezing base keeps the pull alone (0.42 of the way for one source).
	 */
	public static double kegHeat(double base, double[] temps, double[] weights, int count, boolean nether, boolean end,
			TempParams p, HeatParams h) {
		double v = applySources(base, temps, weights, count, nether, end, p, h);
		double low = p.edges[2], high = p.edges[3];
		if (v == base || base < p.edges[1] || base >= high) return v;
		double beside = falloff(BESIDE, h);
		int warmNeeded = base >= low ? 1 : 2;
		for (int i = 0; i < count; i++) {
			if (weights[i] <= 0 || weights[i] < beside) continue;
			if (v > base && temps[i] >= high && --warmNeeded == 0) return Math.max(v, high);
			if (v < base && base >= low && temps[i] < low) return Math.min(v, Math.nextDown(low));
		}
		return v;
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

	/**
	 * A wet player's surroundings: wetness keeps that share of the pull of the fluid the player left until dry (row
	 * temperature #142), so fully wet feels like still being in it ({@code wetShare} scales it).
	 */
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

	/**
	 * One second of rain (CA-5, row temperature #127): {@code rainFirst} at once, then evenly to {@code rainMax} over
	 * {@code rainSeconds}; wetter players stay as wet.
	 */
	public static double rain(double wetness, HeatParams h) {
		if (wetness >= h.rainMax) return wetness;
		if (wetness < h.rainFirst) return Math.min(h.rainFirst, h.rainMax);
		return Math.min(h.rainMax, wetness + (h.rainMax - h.rainFirst) / h.rainSeconds);
	}

	/**
	 * Wetness (and the share of the water's pull felt) at a depth (CA-5): {@code height} is how high the water stands on
	 * the player; any water {@code wetShallow}, one block {@code wetWaist}, eyes under 1.
	 */
	public static double depth(double height, boolean eyesUnder, HeatParams h) {
		if (eyesUnder) return 1;
		if (height <= 0) return 0;
		return height >= h.waistDepth ? h.wetWaist : h.wetShallow;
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

	/** CS-68 (row temperature #72): the weights with every walled source's set to 0 (only open sources dry a player). */
	public static double[] openOnly(double[] weights, boolean[] open, int count) {
		double[] out = new double[Math.max(count, 0)];
		for (int i = 0; i < count; i++) out[i] = open[i] ? weights[i] : 0;
		return out;
	}

	/** Kelvin (PneumaticCraft heat) to the scale through the display mapping, clamped (row temperature #91). */
	public static double kelvinToScale(double kelvin, TempParams p) {
		return TempScale.clamp(TempScale.fromCelsius(kelvin - 273.15, p));
	}

	// ── heated water (CS-74, row temperature #77) ──────────────────────

	/** What the heated water rule reads around a water block. */
	public interface WaterGrid {
		boolean water(int x, int y, int z);

		boolean magma(int x, int y, int z);

		boolean lava(int x, int y, int z);

		/** A solid block (heat passes up through it). */
		boolean solid(int x, int y, int z);
	}

	private static final int[][] SIDES = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

	private static boolean touchesMagma(WaterGrid g, int x, int y, int z) {
		for (int[] d : SIDES) if (g.magma(x + d[0], y + d[1], z + d[2])) return true;
		return false;
	}

	/** Solid blocks between the water and magma or lava straight below (0 = right on it), or -1 for none within 4. */
	static int belowGap(WaterGrid g, int x, int y, int z) {
		for (int k = 1; k <= 4; k++) {
			if (g.magma(x, y - k, z) || g.lava(x, y - k, z)) return k - 1;
			if (!g.solid(x, y - k, z)) return -1;
		}
		return -1;
	}

	/** Hot or burning water: touching magma, next to water that touches it, or 0 to 1 solid block over magma or lava. */
	private static boolean hotOrBurning(WaterGrid g, int x, int y, int z) {
		if (!g.water(x, y, z)) return false;
		if (touchesMagma(g, x, y, z)) return true;
		for (int[] d : SIDES) {
			int nx = x + d[0], ny = y + d[1], nz = z + d[2];
			if (g.water(nx, ny, nz) && touchesMagma(g, nx, ny, nz)) return true;
		}
		int gap = belowGap(g, x, y, z);
		return gap == 0 || gap == 1;
	}

	/**
	 * Heated water (CS-74): 3 burning (touching a magma block), 2 hot (1 block from burning water, or 1 block between
	 * magma or lava below and the water), 1 warm (1 or 2 blocks from hot water, or 2 to 3 solid blocks above lava or
	 * magma), 0 not heated. Distances are block steps through any blocks (Manhattan).
	 */
	public static int heatedWater(WaterGrid g, int x, int y, int z) {
		if (!g.water(x, y, z)) return 0;
		if (touchesMagma(g, x, y, z)) return 3;
		for (int[] d : SIDES) {
			int nx = x + d[0], ny = y + d[1], nz = z + d[2];
			if (g.water(nx, ny, nz) && touchesMagma(g, nx, ny, nz)) return 2;
		}
		int gap = belowGap(g, x, y, z);
		if (gap == 0 || gap == 1) return 2;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dy = -2; dy <= 2; dy++) {
				for (int dz = -2; dz <= 2; dz++) {
					int m = Math.abs(dx) + Math.abs(dy) + Math.abs(dz);
					if (m == 0 || m > 2) continue;
					if (hotOrBurning(g, x + dx, y + dy, z + dz)) return 1;
				}
			}
		}
		return gap == 2 || gap == 3 ? 1 : 0;
	}

	/**
	 * In heated water (CS-163, row temperature #77): a player or mob feels the step value ({@code heated}), not a blend
	 * with the surroundings, sources or worn armor; {@code t} when the water is not heated (NaN).
	 */
	public static double heatedOverride(double t, double heated) {
		return Double.isNaN(heated) ? t : heated;
	}

	// ── magma and heated floors (CA-2; rows temperature #120, #134, #146, #158) ──

	/**
	 * Blocks of air from a cell to the nearest magma: 1 beside it, at most {@code max}; 0 for none. Heat goes through
	 * anything but full blocks.
	 */
	public static int magmaSteps(WaterGrid g, int x, int y, int z, int max) {
		if (max <= 0) return 0;
		int w = 2 * max + 1;
		boolean[] seen = new boolean[w * w * w];
		java.util.ArrayDeque<int[]> queue = new java.util.ArrayDeque<>();
		queue.add(new int[] {0, 0, 0, 1});
		seen[((max * w) + max) * w + max] = true;
		while (!queue.isEmpty()) {
			int[] c = queue.poll();
			for (int[] d : SIDES) {
				int dx = c[0] + d[0], dy = c[1] + d[1], dz = c[2] + d[2];
				if (g.magma(x + dx, y + dy, z + dz)) return c[3];
			}
			if (c[3] >= max) continue;
			for (int[] d : SIDES) {
				int dx = c[0] + d[0], dy = c[1] + d[1], dz = c[2] + d[2];
				if (Math.abs(dx) > max || Math.abs(dy) > max || Math.abs(dz) > max) continue;
				int i = (((dx + max) * w) + dy + max) * w + dz + max;
				if (seen[i]) continue;
				seen[i] = true;
				if (!g.solid(x + dx, y + dy, z + dz)) queue.add(new int[] {dx, dy, dz, c[3] + 1});
			}
		}
		return 0;
	}

	/**
	 * The air {@code steps} blocks from magma (row temperature #134): beside it hot, one further the hot edge of warm,
	 * from there evenly down to warm's low edge at {@code magmaReach}; NaN for 0.
	 */
	public static double magmaAir(int steps, TempParams p, HeatParams h) {
		if (steps <= 0 || steps > h.magmaReach) return Double.NaN;
		if (steps == 1) return TempScale.center(Level.HOT, p);
		double top = p.edges[4] - 0.01;
		if (steps == 2 || h.magmaReach <= 2) return top;
		return top + (p.edges[3] - top) * (steps - 2) / (h.magmaReach - 2.0);
	}

	/** Touching magma (CA-2): burning, hot while sneaking on it. */
	public static double magmaTouch(boolean sneaking, TempParams p) {
		return TempScale.center(sneaking ? Level.HOT : Level.BURNING, p);
	}

	/** Solid blocks between a floor block and magma straight below it (0 = the floor lies on it), or -1 for none. */
	public static int floorGap(WaterGrid g, int x, int y, int z, int most) {
		if (most < 0 || g.magma(x, y, z) || !g.solid(x, y, z)) return -1;
		for (int k = 1; k <= most + 1; k++) {
			if (g.magma(x, y - k, z)) return k - 1;
			if (!g.solid(x, y - k, z)) return -1;
		}
		return -1;
	}

	/** What a heated floor makes the surroundings of someone on it (row temperature #158): hot, warm, comfortable, else NaN. */
	public static double floorTemp(int gap, TempParams p) {
		return switch (gap) {
			case 0 -> TempScale.center(Level.HOT, p);
			case 1 -> TempScale.center(Level.WARM, p);
			case 2 -> TempScale.center(Level.COMFORTABLE, p);
			default -> Double.NaN;
		};
	}

	/** Surroundings raised to {@code heat} (never lowered); NaN changes nothing. */
	public static double atLeast(double t, double heat) {
		return Double.isNaN(heat) ? t : Math.max(t, heat);
	}

	// ── a Bloviator's blast (row temperature #143) ──────────────────────

	/**
	 * The body after one tick in a Bloviator's blast: one level a second down to chilly, one level in two seconds through
	 * chilly and cold to freezing, then freezing's top to bottom over ten seconds.
	 */
	public static double blast(double body, TempParams p) {
		Level level = TempScale.levelOf(body, p);
		double wide = TempScale.highEdge(level, p) - TempScale.lowEdge(level, p);
		double ticks = switch (level) {
			case FREEZING -> 200;
			case COLD, CHILLY -> 40;
			default -> 20;
		};
		return Math.max(TempParams.MIN, body - wide / ticks);
	}

	/** The temperature of a heated water step (the middle of warm, hot, burning), or NaN for 0. */
	public static double heatedWaterTemp(int step, TempParams p) {
		return switch (step) {
			case 3 -> TempScale.center(TempScale.Level.BURNING, p);
			case 2 -> TempScale.center(TempScale.Level.HOT, p);
			case 1 -> TempScale.center(TempScale.Level.WARM, p);
			default -> Double.NaN;
		};
	}

	/**
	 * A projectile hit (CS-171, row temperature #104): the body moves at most {@code points} toward {@code target} (the
	 * middle of cold for stray arrows, ice and snowballs, of warm for Parched arrows), never past it. A target below
	 * {@code mid} (comfortable's middle) only cools, one above it only warms.
	 */
	public static double projectile(double body, double target, double points, double mid) {
		if (Double.isNaN(target)) return body;
		double step = Math.max(0, points);
		if (target < mid) return body > target ? Math.max(target, body - step) : body;
		return body < target ? Math.min(target, body + step) : body;
	}

	/** Fixed fridge update times passed after {@code from} up to {@code to} (day times in ticks; 8 a day from dawn). */
	public static long fridgeUpdates(long from, long to, int perDay) {
		if (perDay <= 0 || to <= from) return 0;
		long step = Math.max(1, 24000L / perDay);
		return Math.floorDiv(to, step) - Math.floorDiv(from, step);
	}

	/**
	 * A skin's water in a fridge (CS-141): {@code entry} water when it went in, cooled {@code perUpdate} points at each
	 * fixed update since, never below {@code target}; water already at or below the target is unchanged.
	 */
	public static double fridgeWater(double entry, long updates, double perUpdate, double target) {
		if (entry <= target) return entry;
		return Math.max(target, entry - Math.max(0, updates) * perUpdate);
	}

	/** Supercooled water (11.7, row temperature #88): a skin's water below 0 C on the pack scale. */
	public static boolean supercooled(double water, TempParams p) {
		return water < TempScale.fromCelsius(0, p);
	}
}
