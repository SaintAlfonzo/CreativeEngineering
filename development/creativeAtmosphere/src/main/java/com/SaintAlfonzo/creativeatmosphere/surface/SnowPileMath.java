// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

/**
 * Numbers of deep snow (plan_cold_sweat.md 6.1, rulings SN-2 to SN-6, SN-H4): a <b>pile</b> is a column of snow
 * layers, 8 to a block. A player without warm boots stands at half the pile ({@link #standLayers}), never more than
 * 3 blocks (24 layers) under its top; slowdown uses the <b>depth</b>, the same halved value capped at 16
 * ({@link #depth}), from 1.00x down to 0.25x in equal steps ({@link #walk}).
 *
 * <p>Plain Java (no game classes) so the headless harness can test it.
 */
public final class SnowPileMath {

	private SnowPileMath() {}

	/** Snow layers in one block. */
	public static final int LAYERS_PER_BLOCK = 8;
	/** Deepest sink under the pile's top, in layers (3 blocks, SN-4). */
	public static final int MAX_SINK_LAYERS = 24;
	/** Depth at which slowdown stops growing (2 blocks deep, SN-6). */
	public static final int MAX_DEPTH = 16;
	/** Walk speed at {@link #MAX_DEPTH} (SN-6). */
	public static final double MAX_SLOW = 0.25;

	/** Stand height above the pile's base, in layers: half the pile rounded down, at most 3 blocks under the top. */
	public static int standLayers(int pile) {
		if (pile <= 0) return 0;
		return Math.max(pile / 2, pile - MAX_SINK_LAYERS);
	}

	/** Layers between the stand height and the pile's top. */
	public static int sinkLayers(int pile) {
		return Math.max(0, pile) - standLayers(pile);
	}

	/** Depth for slowdown and armor: half the pile rounded down, capped at {@link #MAX_DEPTH}. */
	public static int depth(int pile) {
		return Math.min(MAX_DEPTH, Math.max(0, pile) / 2);
	}

	/**
	 * Warm pieces needed against deep snow frost at a depth (SN-8, row blockrunner #29): boots from depth 4 (and below
	 * it, for anyone whose feet are under the top of an 8+ layer pile), leggings from 8, the chestplate from 12, all four
	 * at 16. Pieces count from the feet up: boots, leggings, chestplate, helmet.
	 */
	public static int frostPieces(int depth) {
		if (depth >= 16) return 4;
		if (depth >= 12) return 3;
		if (depth >= 8) return 2;
		return 1;
	}

	/** Warm pieces needed in powder snow (SN-9): 1 block deep boots and leggings, 2 or more blocks all four. */
	public static int powderPieces(int blocks) {
		if (blocks <= 0) return 0;
		return blocks == 1 ? 2 : 4;
	}

	/** A player is protected when the first {@code pieces} of feet, legs, chest, head (in that order) are warm. */
	public static boolean frostProtected(boolean[] warmFeetUp, int pieces) {
		for (int i = 0; i < pieces; i++) {
			if (i >= warmFeetUp.length || !warmFeetUp[i]) return false;
		}
		return true;
	}

	/** Walk multiplier at a depth: {@code 1 - 0.75 x depth / 16} (equal steps, SN-20). */
	public static double walk(int depth) {
		int d = Math.max(0, Math.min(MAX_DEPTH, depth));
		return 1.0 - (1.0 - MAX_SLOW) * d / MAX_DEPTH;
	}

	/**
	 * Storm snow layers a column melts in one pass (CS-42, {@code compat.StormSnow}): its excess over the passes left
	 * before {@code meltTicks} have gone by since the melt began, rounded up, so every column is back to its natural
	 * height within {@code meltTicks} and a deeper excess melts in bigger steps; the last (or a late) pass takes all.
	 */
	public static int meltSteps(int excess, long sinceStart, int meltTicks, int step) {
		if (excess <= 0) return 0;
		long left = (meltTicks - Math.max(0L, sinceStart)) / Math.max(1, step);
		if (left <= 1) return excess;
		return (int) ((excess + left - 1) / left);
	}

	/** Drop height that sinks a fall 1 block further past the 3-block cushion (CS-109). */
	public static final double DROP_PER_EXTRA_BLOCK = 64.0;

	/**
	 * Lowest point a fall from {@code drop} blocks into the pile reaches, in layers above its base (CS-109): 3 blocks under
	 * the top plus 1 block per full {@link #DROP_PER_EXTRA_BLOCK} of drop, never lower than 1 block above the base
	 * (the top of the bottom snow block), and never above the top.
	 */
	public static int floorLayers(int pile, double drop) {
		if (pile <= 0) return 0;
		int extra = drop > 0.0 ? (int) Math.floor(drop / DROP_PER_EXTRA_BLOCK) : 0;
		int sink = MAX_SINK_LAYERS + extra * LAYERS_PER_BLOCK;
		return Math.max(Math.min(LAYERS_PER_BLOCK, pile), pile - sink);
	}

	/**
	 * Depth for an entity whose feet are {@code under} blocks below the pile's top (warm boots crouching down, SN-H5):
	 * the layers above the feet, capped at {@link #MAX_DEPTH}.
	 */
	public static int depthUnder(double under) {
		if (!(under > 0.0)) return 0;
		return Math.min(MAX_DEPTH, (int) Math.floor(under * LAYERS_PER_BLOCK + 1.0E-6));
	}

	/** Fall damage factor after sinking {@code sunk} blocks into a pile (SN-H4): shrinks with depth, none from 1 block. */
	public static double fallFactor(double sunk) {
		if (!(sunk > 0.0)) return 1.0;
		return Math.max(0.0, 1.0 - sunk);
	}

	/** The world half block at or below {@code y} (warm boots stand at every half block, SN-H6). */
	public static double halfStepBelow(double y) {
		return Math.floor(y * 2.0 + 1.0E-6) / 2.0;
	}

	/**
	 * Height of the collision box of the snow cell at block {@code cellY}, for an entity supported at {@code support}
	 * (absolute Y): 0 (none), up to 1 (full block).
	 */
	public static double cellTop(int cellY, double support) {
		double h = support - cellY;
		if (h <= 0.0) return 0.0;
		return Math.min(1.0, h);
	}

	/** Ground friction factor after drag (vanilla 0.6 x 0.91): a walk steady speed is the push over (1 - this). */
	public static final double GROUND_INERTIA = 0.6 * 0.91;

	/**
	 * Powder snow's stuck multiplier (horizontal) that gives {@code walk} of the steady ground walking speed: the stuck
	 * multiplier resets the motion every tick, so speed is the push times the multiplier (SN-6, 0.25x).
	 */
	public static double powderStuck(double walk) {
		return Math.max(0.0, Math.min(1.0, walk / (1.0 - GROUND_INERTIA)));
	}

	/** Powder snow's fall per tick inside (gravity after drag x its vertical factor 1.5): the warm boot climb rate. */
	public static final double POWDER_RATE = 0.0784 * 1.5;

	/** Climb rate under stand height without warm boots: half the warm boot rate (SN-H3). */
	public static final double BARE_CLIMB = POWDER_RATE / 2.0;

	// ---- natural snow height and storm peak (plan 6.2, SN-H10/11, SN-H20, EX-14) ----

	/** Natural height from a biome's range and a noise value in [0, 1]. */
	public static int natural(int min, int max, double noise) {
		int lo = Math.min(min, max), hi = Math.max(min, max);
		double n = Math.max(0.0, Math.min(1.0, noise));
		return lo + (int) Math.round(n * (hi - lo));
	}

	/** Storm peak: {@code peak} plus or minus {@code spread} by a noise value in [0, 1]. */
	public static int stormPeak(int peak, int spread, double noise) {
		double n = Math.max(0.0, Math.min(1.0, noise));
		return Math.max(1, peak + (int) Math.round((n * 2.0 - 1.0) * spread));
	}

	/**
	 * Smooth 2D value noise in [0, 1] (Perlin-like: a lattice of random values every {@code scale} blocks, smoothstep
	 * between them). Same seed and column, same value.
	 */
	public static double noise(long seed, int x, int z, int scale) {
		int s = Math.max(1, scale);
		int gx = Math.floorDiv(x, s), gz = Math.floorDiv(z, s);
		double fx = (x - (double) gx * s) / s, fz = (z - (double) gz * s) / s;
		double v00 = lattice(seed, gx, gz), v10 = lattice(seed, gx + 1, gz);
		double v01 = lattice(seed, gx, gz + 1), v11 = lattice(seed, gx + 1, gz + 1);
		double sx = smooth(fx), sz = smooth(fz);
		double a = v00 + (v10 - v00) * sx;
		double b = v01 + (v11 - v01) * sx;
		return a + (b - a) * sz;
	}

	private static double smooth(double t) {
		return t * t * (3.0 - 2.0 * t);
	}

	private static double lattice(long seed, int x, int z) {
		long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h ^= h >>> 33;
		h *= 0xFF51AFD7ED558CCDL;
		h ^= h >>> 33;
		h *= 0xC4CEB9FE1A85EC53L;
		h ^= h >>> 33;
		return (h >>> 11) / (double) (1L << 53);
	}
}
