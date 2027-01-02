// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.EnumSet;
import java.util.List;

/**
 * Cuts the lakes above sea level and all rivers of a world file into the raw ground of one chunk, and blends the land
 * around them (plan_rivers.md sections 9 to 11). Heights are the y of the highest block: ground at 62 and water at 62
 * are level, so the first block beside the water can always be stepped onto.
 */
public final class Shaper {
	static final int NONE = Short.MIN_VALUE, SEA = 62;
	private static final int ROCK = 8;            // least rock over the roof of a tunnel
	private static final BlockState AIR = Blocks.AIR.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();

	/** What one chunk gets: new ground, water above it, tunnels. Arrays by z * 16 + x. */
	public static final class Columns {
		final short[] top = new short[256], water = new short[256], roof = new short[256], base = new short[256], shell = new short[256];
		final byte[] amount = new byte[256];      // 1 to 8 eighths of water in the highest block; 0 = the wall of a tunnel
		final float[] d = new float[256];         // blocks to the water's edge, negative in the water; 99 = far away
		final float[] bend = new float[256], lush = new float[256], fall = new float[256], half = new float[256];
		final boolean[] lake = new boolean[256], ice = new boolean[256];
		boolean any;
	}

	/** Nearest river of one kind at one column. */
	static final class Near {
		double d = 1e9, second = 1e9, level, half, depth, valley, roof, bend, lush, fall, side;
		int river = -1;
		boolean falls;

		void look(PreviewWorld.Piece q, double x, double z, double wob) {
			PreviewWorld.Point a = q.a(), b = q.b();
			double ax = b.x() - a.x(), az = b.z() - a.z(), len = Math.max(ax * ax + az * az, 1e-9), t = Math.min(Math.max(((x - a.x()) * ax + (z - a.z()) * az) / len, 0), 1);
			double h = a.half() + (b.half() - a.half()) * t, px = x - a.x() - ax * t, pz = z - a.z() - az * t, e = Math.hypot(px, pz) - Math.max(h * (1 + wob), 1.6);
			if (q.river() != river && river >= 0) second = Math.min(second, Math.max(e, d));
			if (e >= d) return;
			d = e;
			river = q.river();
			falls = q.falls();
			half = h;
			level = a.level() + (b.level() - a.level()) * t;
			depth = a.depth() + (b.depth() - a.depth()) * t;
			valley = a.valley() + (b.valley() - a.valley()) * t;
			roof = a.roof() + (b.roof() - a.roof()) * t;
			lush = a.lush() + (b.lush() - a.lush()) * t;
			fall = Math.max(0, a.level() - b.level()) / Math.sqrt(len);
			side = Math.signum(ax * pz - az * px);
			bend = side * (a.bend() + (b.bend() - a.bend()) * t);      // 1 = outside of a curve, -1 = inside
		}

		/** Where two rivers meet the corner between them is rounded off. */
		void round() {
			double k = 9, h = Math.max(k - Math.abs(d - second), 0) / k;
			if (second < 1e8) d -= h * h * k * .5;
		}
	}

	private Shaper() {
	}

	static double wobble(double x, double z) {
		return .2 * Noise.at(x, z, 27, 11) + .13 * Noise.at(x, z, 9, 12);
	}

	public static Columns columns(PreviewWorld w, ChunkAccess chunk) {
		Columns c = new Columns();
		List<PreviewWorld.Piece> pieces = w.pieces(chunk.getPos());
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		java.util.Arrays.fill(c.top, (short) NONE);
		java.util.Arrays.fill(c.d, 99);
		boolean plug = false;
		for (int k = 0; k < 4; k++) plug |= w.plug.at(x0 + (k & 1) * 15, z0 + (k >> 1) * 15) > .01;
		if (pieces.isEmpty() && !plug && w.lakesNear(x0, z0).isEmpty()) return c;
		c.any = true;
		Heightmap ground = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
		for (int n = 0; n < 256; n++) column(w, pieces, c, n, x0 + (n & 15) + .5, z0 + (n >> 4) + .5, ground.getFirstAvailable(n & 15, n >> 4) - 1);
		return c;
	}

	/** Height of the land beside water: flat at the edge, then up (or down) to the old ground, reached {@code reach} blocks out. */
	private static double bank(double x, double z, double d, double old, double level, double strip, double reach) {
		double u = Noise.step(strip, Math.max(reach, strip + 3), d), shore = level + (d < 1 + .8 * Noise.at(x, z, 6, 21) ? 0 : 1);
		return shore * (1 - u) + old * u + Noise.at(x, z, 12, 22) * 5 * u * (1 - u) + Noise.at(x, z, 5, 23) * 1.6 * u * (1 - u);
	}

	private static double bowl(double x, double z, double d, double reach, double depth) {
		double t = Math.min(-d / Math.max(reach, 1), 1), v = 1 - Math.pow(1 - t, 2.2);
		return Math.max(1, depth * v * (1 + .22 * Noise.at(x, z, 11, 31)) + .4);
	}

	private static void column(PreviewWorld w, List<PreviewWorld.Piece> pieces, Columns c, int n, double x, double z, int old) {
		double y = old;
		int water = NONE, amount = 8, base = NONE, shell = 0;
		double d = 99;
		boolean lake = false, changed = false;
		double flat = w.ground.at(x, z);
		if (old < SEA && flat > 63.4 && w.plug.at(x, z) > .5) {      // a dry hole beside the sea or a river (RIV-153)
			y = old = (int) Math.round(Math.min(flat, 65 + Noise.at(x, z, 14, 41)));
			changed = true;
		}
		for (PreviewWorld.Lake l : w.lakesNear((int) x, (int) z)) {
			if (!l.edge().has(x, z)) continue;
			double e = l.edge().at(x, z) + 1.6 * Noise.at(x, z, 15, 51) + .8 * Noise.at(x, z, 6, 52), reach = 34 + 6 * Noise.at(x, z, 40, 53);
			if (e >= Math.min(reach, d)) continue;
			d = e;
			if (e <= 0) {
				water = l.level();
				y = water - bowl(x, z, e, 26, l.depth());
				lake = true;
				c.ice[n] = l.ice();
			} else y = bank(x, z, e, old, l.level(), 2.5 + 2 * Noise.at(x, z, 19, 54), reach);
			if (e < 9) {
				base = l.level();
				shell = (int) (l.depth() * Noise.step(-12, -1, -Math.max(e, 0)) + 7 - Math.max(e, 0) * .6);
			}
			changed = true;
		}
		Near open = new Near(), tunnel = new Near();
		double wob = wobble(x, z), narrow = .24 * Noise.at(x, z, 17, 13) + .16 * Noise.at(x, z, 7, 14);
		for (PreviewWorld.Piece p : pieces) {
			if (p.falls() && p.b().level() > SEA + 4 && old < p.b().level() - 4) continue;      // past the edge of the cliff: falling water, laid later
			if (p.kind() == PreviewWorld.Kind.TUNNEL) tunnel.look(p, x, z, narrow);
			else open.look(p, x, z, wob);
		}
		open.round();
		tunnel.round();
		double ledge = 1.2 + 2.6 * Math.max(0, Noise.at(x, z, 13, 15) + .25);      // dry ground beside the water of a tunnel
		if (!lake && tunnel.d < ledge + 9 && tunnel.d < open.d && open.d > 0) {
			double r = Math.min(Math.max((tunnel.d + tunnel.half) / (tunnel.half + ledge), 0), 1);
			int up = SEA + 2 + (int) Math.round(tunnel.roof * Math.pow(Math.max(1 - r * r, 0), .55) * (1 + .2 * Noise.at(x, z, 8, 16)) + .8 * Noise.at(x, z, 4, 17));
			boolean roofed = y - up >= ROCK || y - ROCK >= SEA + 5;
			up = (int) Math.min(up, y - ROCK);
			if (roofed) {
				c.d[n] = (float) tunnel.d;
				c.half[n] = (float) tunnel.half;
				c.lush[n] = (float) tunnel.lush;
				c.base[n] = (short) Math.round(y);      // ground over the tunnel
				if (tunnel.d < 0) {
					double deep = bowl(x, z, tunnel.d, tunnel.half, tunnel.depth);
					c.top[n] = (short) Math.floor(SEA - deep);
					c.water[n] = SEA;
					c.roof[n] = (short) Math.max(up, SEA + 2);
					c.amount[n] = 8;
					c.shell[n] = (short) (7 + 2 * Noise.at(x, z, 9, 18));
				} else if (tunnel.d < ledge) {
					c.top[n] = (short) (SEA + (tunnel.d > 1.4 && Noise.at(x, z, 5, 19) > 0 ? 1 : 0));
					c.water[n] = NONE;
					c.roof[n] = (short) Math.max(up, c.top[n] + 2);
					c.amount[n] = 0;
					c.shell[n] = (short) (tunnel.depth + 5);
				} else {                                    // its wall: closed below the water only, caves may open above it
					c.top[n] = (short) SEA;
					c.water[n] = c.roof[n] = NONE;
					c.amount[n] = 0;
					c.shell[n] = (short) Math.max(tunnel.depth + 6 - (tunnel.d - ledge) * .9, 1);
				}
				return;
			}
			open.d = tunnel.d;                              // too little rock above it: an open river with steep sides
			open.level = SEA;
			open.half = tunnel.half;
			open.depth = tunnel.depth;
			open.valley = 16;
			open.bend = 0;
			open.fall = 0;
		}
		double free = Noise.step(-8, 16, Math.min(tunnel.d, 1e6) - open.d);      // no valley in the rock over a tunnel: it ends at the mouth
		if (!lake && open.d < 1e8) {
			double out = Math.max(0, open.bend), in = Math.max(0, -open.bend), reach = open.valley * (1 - .45 * out) * (1 + .18 * Noise.at(x, z, 45, 24)), strip = (1.5 + open.half * .35 * (1 + .6 * Noise.at(x, z, 23, 25))) * (1 - .8 * out + 1.1 * in);
			int level = (int) Math.ceil(open.level - 1e-3);
			boolean sea = old < SEA && level <= SEA;
			if (open.d < 0 && !(old < SEA - 1 && level <= SEA + 1)) {
				water = level;
				amount = Math.min(Math.max((int) Math.round(8 - (level - open.level) * 8), 1), 8);
				y = Math.min(y, level - bowl(x, z, open.d + in * open.half * .3, open.half * (1 - .3 * out), open.depth));
				changed = true;
			} else if (open.d < reach && open.d >= 0 && !sea) {
				double v = bank(x, z, open.d, old, level, Math.min(strip, reach * .5), reach);
				v = old + (v - old) * free;
				y = d < 40 ? (v * d + y * open.d) / Math.max(d + open.d, .01) : v;      // between a lake and its river: a share of both
				changed = true;
			}
			if (open.d < 9 && !sea) {
				base = Math.max(base, level);
				shell = Math.max(shell, (int) (open.depth * (open.d < 0 ? 0 : 1) + 7 - Math.max(open.d, 0) * .7));
			}
			if (open.d < d) {
				d = open.d;
				c.bend[n] = (float) open.bend;
				c.fall[n] = (float) open.fall;
				c.half[n] = (float) open.half;
			}
		}
		c.d[n] = (float) Math.min(d, 99);
		c.lake[n] = lake;
		int top = (int) Math.round(y);
		if (!changed && water == NONE && base == NONE) return;
		if (water != NONE && top >= water) top = water - 1;
		if (water == NONE && base != NONE && d < 4) top = Math.max(top, base);      // the water never runs over its bank
		c.top[n] = (short) top;
		c.water[n] = (short) water;
		c.roof[n] = NONE;
		c.base[n] = (short) base;
		c.amount[n] = (byte) amount;
		c.shell[n] = (short) Math.max(shell, water != NONE ? 6 : 0);
	}

	/** Right after the raw ground, before grass and sand. */
	public static void shape(ChunkAccess chunk, Columns c) {
		if (!c.any) return;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		for (int n = 0; n < 256; n++) {
			if (c.top[n] == NONE) continue;
			int x = x0 + (n & 15), z = z0 + (n >> 4), old = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG).getFirstAvailable(n & 15, n >> 4) - 1;
			if (c.roof[n] == NONE && c.amount[n] > 0) {
				int top = c.top[n], water = c.water[n], from = Math.max(old, chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG).getFirstAvailable(n & 15, n >> 4) - 1);
				for (int y = from; y > top; y--) if (y > water && (y > SEA || old > SEA || water != NONE)) chunk.setBlockState(p.set(x, y, z), AIR, false);
				for (int y = old + 1; y <= top; y++) chunk.setBlockState(p.set(x, y, z), STONE, false);
			}
			fill(chunk, c, n, p.set(x, 0, z));
		}
		Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
	}

	/** After the caves: puts water back, and closes holes beside and under it, so that no river runs out. */
	public static void mend(ChunkAccess chunk, Columns c) {
		if (!c.any) return;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int n = 0; n < 256; n++)
			if (c.top[n] != NONE) fill(chunk, c, n, p.set(chunk.getPos().getMinBlockX() + (n & 15), 0, chunk.getPos().getMinBlockZ() + (n >> 4)));
	}

	private static void fill(ChunkAccess chunk, Columns c, int n, BlockPos.MutableBlockPos p) {
		int top = c.top[n], water = c.water[n], low = top - c.shell[n];
		if (water == NONE) {
			if (c.amount[n] == 0) for (int y = low; y <= top; y++) solid(chunk, p.setY(y));
			else if (c.base[n] != NONE) for (int y = Math.min(c.base[n], top) - c.shell[n]; y <= top; y++) solid(chunk, p.setY(y));
			if (c.roof[n] != NONE) for (int y = top + 1; y <= c.roof[n]; y++) if (!chunk.getBlockState(p.setY(y)).isAir()) chunk.setBlockState(p, AIR, false);
			return;
		}
		for (int y = low; y <= top; y++) solid(chunk, p.setY(y));
		for (int y = top + 1; y <= water; y++) {
			int a = c.amount[n];
			BlockState s = a == 8 ? WATER : WATER.setValue(LiquidBlock.LEVEL, y == water ? 8 - a : 8);
			if (chunk.getBlockState(p.setY(y)) != s) chunk.setBlockState(p, s, false);
		}
		if (c.roof[n] != NONE) for (int y = water + 1; y <= c.roof[n]; y++) if (!chunk.getBlockState(p.setY(y)).isAir()) chunk.setBlockState(p, AIR, false);
	}

	private static void solid(ChunkAccess chunk, BlockPos.MutableBlockPos p) {
		BlockState s = chunk.getBlockState(p);
		if (s.isAir() || !s.getFluidState().isEmpty()) chunk.setBlockState(p, STONE, false);
	}

	/** The new ground per column, for the rules of grass and sand; {@code Short.MIN_VALUE} where nothing changed. */
	public static short[] tops(Columns c) {
		if (!c.any) return null;
		short[] t = c.top.clone();
		for (int n = 0; n < 256; n++) if (t[n] != NONE && (c.roof[n] != NONE || c.amount[n] == 0)) t[n] = c.base[n];
		return t;
	}
}
