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
 * Cuts the lakes above sea level and all rivers of a world file into the raw ground of one chunk. The valley shapes are
 * those of water_net.py (dug()). Heights are the y of the highest block: ground at 62 and water at 62 are level.
 */
public final class Shaper {
	private static final int NONE = Short.MIN_VALUE, SEA = 62, FLOOR = 3;
	private static final BlockState AIR = Blocks.AIR.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();

	/** What one chunk gets: new ground, water above it, tunnels. Arrays by z * 16 + x. */
	public static final class Columns {
		final short[] top = new short[256], water = new short[256], roof = new short[256], base = new short[256];
		final byte[] amount = new byte[256];      // 1 to 8 eighths of water in the highest block; 0 = a tunnel wall
		boolean any;
	}

	private Shaper() {
	}

	public static Columns columns(PreviewWorld w, ChunkAccess chunk) {
		Columns c = new Columns();
		List<PreviewWorld.Piece> pieces = w.pieces(chunk.getPos());
		int x0 = chunk.getPos().getMinBlockX(), z0 = chunk.getPos().getMinBlockZ();
		boolean lake = false;
		for (PreviewWorld.Lake l : w.lakes)
			lake |= x0 + 15 >= l.edge().x0() && z0 + 15 >= l.edge().z0() && x0 < l.edge().x0() + l.edge().w() * l.edge().step() && z0 < l.edge().z0() + l.edge().h() * l.edge().step();
		java.util.Arrays.fill(c.top, (short) NONE);
		if (pieces.isEmpty() && !lake) return c;
		c.any = true;
		Heightmap ground = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
		for (int n = 0; n < 256; n++) column(w, pieces, c, n, x0 + (n & 15) + .5, z0 + (n >> 4) + .5, ground.getFirstAvailable(n & 15, n >> 4) - 1);
		return c;
	}

	/** Nearest piece of one kind: distance to the water's edge, and what the river is like there. */
	private static final class Near {
		double d = 1e9, level, half, rise, join0, join1;

		void look(PreviewWorld.Piece p, double x, double z) {
			double ax = p.x1() - p.x0(), az = p.z1() - p.z0(), t = Math.min(Math.max(((x - p.x0()) * ax + (z - p.z0()) * az) / Math.max(ax * ax + az * az, 1e-9), 0), 1);
			double h = p.h0() + (p.h1() - p.h0()) * t, e = Math.hypot(x - p.x0() - ax * t, z - p.z0() - az * t) - h;
			if (e >= d) return;
			d = e;
			half = h;
			level = p.l0() + (p.l1() - p.l0()) * t;
			rise = p.s0() + (p.s1() - p.s0()) * t;
			join0 = p.join0();
			join1 = p.join1();
		}

		/** Ground beside the bed: rises from the bank, and joins the old ground softly. */
		double dug(double y, double bank) {
			double e = Math.min(Math.max((d - join0) / (join1 - join0), 0), 1);
			e = e * e * (3 - 2 * e);
			return Math.min(y, bank + Math.max(d, 0) * rise) * (1 - e) + y * e;
		}
	}

	private static void column(PreviewWorld w, List<PreviewWorld.Piece> pieces, Columns c, int n, double x, double z, int old) {
		double y = old;
		int water = NONE, amount = 8, roof = NONE, base = NONE;
		boolean lake = false;
		for (PreviewWorld.Lake l : w.lakes) {
			if (!l.edge().has(x, z)) continue;
			double e = l.edge().at(x, z);
			if (e <= 0) {
				y = Math.min(Math.min(l.bed().at(x, z), l.level() - 1), l.level() + e * .4 - .6);
				water = l.level();
				lake = true;
			} else if (e < 9 && y < l.level() - Math.max(0, e - 4)) {
				y = l.level() - Math.max(0, e - 4);      // where the shore is a little too low
				base = l.level();
			}
		}
		Near valley = new Near(), tunnel = new Near(), high = new Near();
		for (PreviewWorld.Piece p : pieces) (p.kind() == PreviewWorld.Kind.VALLEY ? valley : p.kind() == PreviewWorld.Kind.TUNNEL ? tunnel : high).look(p, x, z);
		if (!lake && valley.d < valley.join1) {
			y = valley.dug(y, SEA);
			if (valley.d < 0) {
				y = Math.min(y, SEA - Math.min(1 - valley.d * .6, 4));
				water = SEA;
			} else if (valley.d < 4) base = SEA;      // no cave opens beside the water
		}
		if (!lake && high.d < high.join1 && !(valley.d < 0) && !(old < SEA && high.level < SEA + 1.5)) {
			y = high.dug(y, high.level + 1);
			int top = (int) Math.ceil(high.level - 1e-3);
			if (high.d < 0) {
				water = top;
				amount = Math.min(Math.max((int) Math.round(8 - (top - high.level) * 8), 1), 8);
				y = top - (high.d > -1.2 ? 1 : 2);
			} else if (high.d < 8 && y < top - Math.max(0, high.d - 3)) y = top - Math.max(0, high.d - 3);
			if (high.d < 4) base = top;
		}
		if (!lake && tunnel.d < 2 && !(valley.d < 0)) {
			double r = Math.min((tunnel.d + tunnel.half) / tunnel.half, 1);
			int up = SEA + 3 + (int) Math.round(9 * Math.sqrt(1 - r * r));
			if (tunnel.d < 0 && y > up + 1) {
				roof = up;
				water = SEA;
				c.top[n] = (short) Math.floor(SEA - Math.min(1 - tunnel.d * .6, 4));
				c.water[n] = SEA;
				c.roof[n] = (short) roof;
				c.amount[n] = 8;
				c.base[n] = (short) Math.round(y);      // ground over the tunnel
				return;
			}
			if (tunnel.d < 0) {                         // too little rock above it: open
				y = Math.min(y, SEA - Math.min(1 - tunnel.d * .6, 4));
				water = SEA;
			} else if (y > SEA + 4) {                   // its wall
				c.top[n] = (short) SEA;
				c.water[n] = c.roof[n] = NONE;
				c.amount[n] = 0;
				c.base[n] = (short) Math.round(y);
				return;
			}
		}
		int top = (int) Math.round(y);
		if (top == old && water == NONE && base == NONE) return;
		if (water != NONE && top >= water) top = water - 1;
		c.top[n] = (short) top;
		c.water[n] = (short) water;
		c.roof[n] = NONE;
		c.base[n] = (short) base;
		c.amount[n] = (byte) amount;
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
			} else if (c.base[n] < old) for (int y = old; y > c.base[n]; y--) chunk.setBlockState(p.set(x, y, z), AIR, false);      // ground over a tunnel, lowered by a valley
			fill(chunk, c, n, p.set(x, 0, z));
		}
		Heightmap.primeHeightmaps(chunk, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG));
	}

	/** After the caves: puts water back, and closes holes right beside and under it, so that no river runs out. */
	public static void mend(ChunkAccess chunk, Columns c) {
		if (!c.any) return;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int n = 0; n < 256; n++)
			if (c.top[n] != NONE) fill(chunk, c, n, p.set(chunk.getPos().getMinBlockX() + (n & 15), 0, chunk.getPos().getMinBlockZ() + (n >> 4)));
	}

	private static void fill(ChunkAccess chunk, Columns c, int n, BlockPos.MutableBlockPos p) {
		int top = c.top[n], water = c.water[n];
		if (water == NONE) {
			int low = c.amount[n] == 0 ? SEA : c.base[n];      // a wall or a bank
			if (low != NONE) for (int y = Math.min(low, top) - FLOOR - 1; y <= top; y++) solid(chunk, p.setY(y));
			return;
		}
		for (int y = top - FLOOR + 1; y <= top; y++) solid(chunk, p.setY(y));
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
