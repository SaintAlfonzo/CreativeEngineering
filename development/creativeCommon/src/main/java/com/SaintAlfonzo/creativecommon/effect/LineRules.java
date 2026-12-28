// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

/**
 * Plain rules of player lines touching live power (TODO electrified-blocks #8, plan_shocked_electrified.md R98 to R101,
 * R103, R105; build reference SE-31 in plan_shocked_electrified_decisions.md): the effect table by line kind and tier,
 * the voxel walk along a line, segment distances and the durability cost. No game classes, so
 * tools/shocked_test/LineRulesTest.java runs it without the game. Used by {@link LineShocks}.
 */
public final class LineRules {

	/** A line is checked every 4 ticks, staggered by the end entity's id (R100). */
	public static final int CHECK_TICKS = 4;
	/** A held line zaps its holder once a second. */
	public static final int ZAP_TICKS = 20;
	/** A slight shock: Shocked I for 1 s, no damage. */
	public static final int SLIGHT_TICKS = 20;
	/** A broken line costs its item this part of its full durability (R98, R101). */
	public static final double DURABILITY_PART = 0.2;
	/** A player line this close to a power line touches it (blocks). */
	public static final double WIRE_REACH = 0.15;
	/** A squid grapple looks this many chunks around its launch for live power (R100). */
	public static final int GRAPPLE_CHUNKS = 2;

	/** The line kinds, with the longest stretch of line that is walked (the mods' own range, a little over). */
	public enum Kind {
		/** Fishing rod and feather on a stick (vanilla FishingHook): rod hand to hook. */
		ROD(33),
		/** A bolt from a crossbow with Allurement's Reeling: shooter to bolt while it flies. */
		BOLT(64),
		/** Alex's Mobs squid grapple: hand to grapple. */
		GRAPPLE(64),
		/** Alex's Mobs vine lasso before it ties a mob: hand to lasso. */
		LASSO(16),
		/** A lead held by a player: player to mob. */
		LEAD(11),
		/** Alex's Mobs vine lasso tied to a mob: player to mob. */
		TIED_LASSO(16);

		public final double reach;

		Kind(double reach) {
			this.reach = reach;
		}

		/** Leads and tied lassos follow the lead rules (R101, R103, R105); the rest the rod rules (R98). */
		public boolean tied() {
			return this == LEAD || this == TIED_LASSO;
		}
	}

	/** What a live touch does to a line. */
	public enum Effect {
		/**
		 * LV: the line sticks to the power line, the holder is held and zapped; the line breaks when the hold ends. When
		 * Faraday pieces stop the hold, the line only sticks: no hold, no zap, and reeling in frees it at no cost (R117).
		 */
		HOLD,
		/** MV and HV: the line breaks at once with an MV shock, no throw. */
		BREAK,
		/** Squid grapple: the line is cut and the player zapped. */
		CUT,
		/** Lead or tied lasso at LV: burns out, drops its item, slight shock to both ends. */
		BURN_OUT,
		/** Lead or tied lasso at MV and above: destroyed, MV shock to the holder, slight shock to the mob. */
		DESTROY
	}

	/** How a line hold ended (R87, R94, R98). */
	public enum Release {
		/** Jump or crouch: the line breaks (instead of the throw built up so far). */
		FREED,
		/** The hold reached its maximum: the line breaks, and the immunity starts. */
		MAXED,
		/** The player switched items: the line breaks without durability loss. */
		SWITCHED,
		/** The power line went dead, or the holder was moved away: the line comes free unbroken. */
		DEAD
	}

	private LineRules() {}

	/** The effect of a live touch of {@code tier} (1 LV, 2 MV, 3 HV) on a line of {@code kind}. */
	public static Effect effect(Kind kind, int tier) {
		if (kind == Kind.GRAPPLE) return Effect.CUT;
		if (kind.tied()) return tier <= 1 ? Effect.BURN_OUT : Effect.DESTROY;
		return tier <= 1 ? Effect.HOLD : Effect.BREAK;
	}

	/** Shocked level the holder gets, 0 for none. A zap is LV's level I; a cut grapple zaps at its tier, at most II. */
	public static int holderLevel(Effect effect, int tier) {
		return switch (effect) {
			case HOLD, BURN_OUT -> 1;
			case BREAK, DESTROY -> 2;
			case CUT -> Math.max(1, Math.min(2, tier));
		};
	}

	/** Shocked level the mob at the far end of a lead or tied lasso gets (a slight shock), 0 for none. */
	public static int heldLevel(Effect effect) {
		return effect == Effect.BURN_OUT || effect == Effect.DESTROY ? 1 : 0;
	}

	/** True when the holder's shock is a slight one (short, no damage). */
	public static boolean holderSlight(Effect effect) {
		return effect == Effect.BURN_OUT;
	}

	/**
	 * Electric damage of a line shock: the touched source's own damage, scaled by the energy it holds as its touches are
	 * ({@code source}, R114); none for a slight shock (Shocked I for 1 s only).
	 */
	public static float damage(boolean slight, float source) {
		return slight ? 0 : Math.max(0, source);
	}


	/** True when a broken lead or tied lasso drops its item (burnt out), false when it is destroyed. */
	public static boolean dropsItem(Effect effect) {
		return effect == Effect.BURN_OUT;
	}

	/** True when the line breaks at once (every effect but a hold). */
	public static boolean breaksAtOnce(Effect effect) {
		return effect != Effect.HOLD;
	}

	/** True when a release breaks the line; {@link Release#DEAD} frees it unbroken. */
	public static boolean releaseBreaks(Release release) {
		return release != Release.DEAD;
	}

	/** True when a release costs durability: every break but a switch of items (R98). */
	public static boolean releaseCosts(Release release) {
		return release == Release.FREED || release == Release.MAXED;
	}

	/** Durability a broken line costs an item that has {@code maxDamage} uses; 0 for an item without durability. */
	public static int durabilityCost(int maxDamage) {
		return maxDamage <= 0 ? 0 : (int) Math.ceil(maxDamage * DURABILITY_PART);
	}

	/** True when a line whose end has {@code id} is checked at {@code time}. */
	public static boolean due(long time, int id) {
		return Math.floorMod(time + id, CHECK_TICKS) == 0;
	}

	/** True when a hold that started {@code heldTicks} ago zaps now (its first tick, then once a second). */
	public static boolean zapDue(long heldTicks) {
		return heldTicks > 0 && heldTicks % ZAP_TICKS == 0;
	}

	/** The id of the 16 x 16 x 16 section around a block, packed as Minecraft's SectionPos.asLong. */
	public static long section(int x, int y, int z) {
		long sx = x >> 4, sy = y >> 4, sz = z >> 4;
		return (sx & 0x3FFFFFL) << 42 | sy & 0xFFFFFL | (sz & 0x3FFFFFL) << 20;
	}

	/** The end of a line from (ax, ay, az) toward (bx, by, bz), cut at {@code reach} blocks: x, y, z. */
	public static double[] clamp(double ax, double ay, double az, double bx, double by, double bz, double reach) {
		double dx = bx - ax, dy = by - ay, dz = bz - az;
		double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (len <= reach || len == 0) return new double[] {bx, by, bz};
		double f = reach / len;
		return new double[] {ax + dx * f, ay + dy * f, az + dz * f};
	}

	// ---------------------------------------------------------------- voxel walk (Amanatides and Woo)

	/** Receives each block a line passes through, in order from its start; true stops the walk. */
	public interface Cells {
		boolean visit(int x, int y, int z);
	}

	/**
	 * Visits every block the segment from a to b passes through, in order, at most {@code max} blocks. Returns the number
	 * visited.
	 */
	public static int walk(double ax, double ay, double az, double bx, double by, double bz, int max, Cells cells) {
		int x = floor(ax), y = floor(ay), z = floor(az);
		int ex = floor(bx), ey = floor(by), ez = floor(bz);
		double dx = bx - ax, dy = by - ay, dz = bz - az;
		int sx = Double.compare(dx, 0), sy = Double.compare(dy, 0), sz = Double.compare(dz, 0);
		double tdx = sx == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dx);
		double tdy = sy == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dy);
		double tdz = sz == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / dz);
		double tmx = sx > 0 ? (x + 1 - ax) * tdx : sx < 0 ? (ax - x) * tdx : Double.POSITIVE_INFINITY;
		double tmy = sy > 0 ? (y + 1 - ay) * tdy : sy < 0 ? (ay - y) * tdy : Double.POSITIVE_INFINITY;
		double tmz = sz > 0 ? (z + 1 - az) * tdz : sz < 0 ? (az - z) * tdz : Double.POSITIVE_INFINITY;
		int n = 0;
		while (true) {
			n++;
			if (cells.visit(x, y, z) || x == ex && y == ey && z == ez || n >= max) return n;
			if (tmx <= tmy && tmx <= tmz) {
				if (tmx > 1) return n;
				x += sx;
				tmx += tdx;
			} else if (tmy <= tmz) {
				if (tmy > 1) return n;
				y += sy;
				tmy += tdy;
			} else {
				if (tmz > 1) return n;
				z += sz;
				tmz += tdz;
			}
		}
	}

	private static int floor(double v) {
		int i = (int) v;
		return v < i ? i - 1 : i;
	}

	// ---------------------------------------------------------------- distances

	/**
	 * Closest points of segments p0-p1 and q0-q1 (Ericson, Real-Time Collision Detection 5.1.9): {distance squared, s on
	 * p, t on q}, s and t from 0 to 1.
	 */
	public static double[] closest(double[] p0, double[] p1, double[] q0, double[] q1) {
		double d1x = p1[0] - p0[0], d1y = p1[1] - p0[1], d1z = p1[2] - p0[2];
		double d2x = q1[0] - q0[0], d2y = q1[1] - q0[1], d2z = q1[2] - q0[2];
		double rx = p0[0] - q0[0], ry = p0[1] - q0[1], rz = p0[2] - q0[2];
		double a = d1x * d1x + d1y * d1y + d1z * d1z, e = d2x * d2x + d2y * d2y + d2z * d2z;
		double f = d2x * rx + d2y * ry + d2z * rz;
		double s, t;
		if (a <= 1e-12 && e <= 1e-12) {
			s = t = 0;
		} else if (a <= 1e-12) {
			s = 0;
			t = clamp01(f / e);
		} else {
			double c = d1x * rx + d1y * ry + d1z * rz;
			if (e <= 1e-12) {
				t = 0;
				s = clamp01(-c / a);
			} else {
				double b = d1x * d2x + d1y * d2y + d1z * d2z;
				double denom = a * e - b * b;
				s = denom > 1e-12 ? clamp01((b * f - c * e) / denom) : 0;
				t = (b * s + f) / e;
				if (t < 0) {
					t = 0;
					s = clamp01(-c / a);
				} else if (t > 1) {
					t = 1;
					s = clamp01((b - c) / a);
				}
			}
		}
		double cx = p0[0] + d1x * s - (q0[0] + d2x * t);
		double cy = p0[1] + d1y * s - (q0[1] + d2y * t);
		double cz = p0[2] + d1z * s - (q0[2] + d2z * t);
		return new double[] {cx * cx + cy * cy + cz * cz, s, t};
	}

	/**
	 * Where segment a-b enters the box (slab test): its parameter from 0 to 1, 0 when a starts inside, -1 when it misses.
	 */
	public static double entry(double[] a, double[] b, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
		double[] min = {minX, minY, minZ}, max = {maxX, maxY, maxZ};
		double t0 = 0, t1 = 1;
		for (int i = 0; i < 3; i++) {
			double d = b[i] - a[i];
			if (Math.abs(d) < 1e-12) {
				if (a[i] < min[i] || a[i] > max[i]) return -1;
				continue;
			}
			double u = (min[i] - a[i]) / d, v = (max[i] - a[i]) / d;
			if (u > v) {
				double s = u;
				u = v;
				v = s;
			}
			t0 = Math.max(t0, u);
			t1 = Math.min(t1, v);
			if (t0 > t1) return -1;
		}
		return t0;
	}

	private static double clamp01(double v) {
		return v < 0 ? 0 : v > 1 ? 1 : v;
	}
}
