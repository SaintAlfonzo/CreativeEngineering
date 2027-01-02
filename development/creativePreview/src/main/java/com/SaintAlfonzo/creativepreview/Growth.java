// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** What is laid last: moss, vines, lichen and ores in tunnels, alcoves toward caves, debris in the water, and falls over cliffs into the sea. */
public final class Growth {
	private static final int FLAGS = Block.UPDATE_CLIENTS;
	private final WorldGenLevel level;
	private final PreviewWorld world;
	private final ChunkPos pos;
	private final Shaper.Columns c;
	private final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

	private Growth(WorldGenLevel level, PreviewWorld world, ChunkPos pos, Shaper.Columns c) {
		this.level = level;
		this.world = world;
		this.pos = pos;
		this.c = c;
	}

	static void grow(WorldGenLevel level, PreviewWorld world, ChunkPos pos, Shaper.Columns c) {
		Growth g = new Growth(level, world, pos, c);
		g.falls();
		if (!c.any) return;
		for (int n = 0; n < 256; n++) {
			int x = pos.getMinBlockX() + (n & 15), z = pos.getMinBlockZ() + (n >> 4);
			if (c.d[n] < 16 && c.top[n] != Shaper.NONE && (c.roof[n] != Shaper.NONE || c.amount[n] == 0)) g.tunnel(n, x, z);
			else if (c.ice[n] && c.water[n] != Shaper.NONE && c.d[n] < 0) g.ice(n, x, z);
		}
		g.debris();
	}

	private boolean rock(BlockState s) {
		return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.GRAVEL) || s.is(Blocks.CALCITE) || s.is(Blocks.CLAY) || s.is(BlockTags.DIRT) || s.is(BlockTags.TERRACOTTA);
	}

	/** Which ore a kind of land gives to the rivers under it (RIV-141). */
	private static BlockState ore(String biome) {
		String n = biome.substring(biome.indexOf(':') + 1);
		if (Palette.has(n, "jungle", "rainforest")) return Blocks.LAPIS_ORE.defaultBlockState();
		if (Palette.has(n, "savanna")) return Blocks.REDSTONE_ORE.defaultBlockState();
		if (Palette.has(n, "desert", "badlands", "mesa", "sands", "arid", "temperate_highlands")) return Blocks.GOLD_ORE.defaultBlockState();
		if (Palette.has(n, "taiga", "alpine", "siberian", "snowy", "frozen", "cold")) return Blocks.EMERALD_ORE.defaultBlockState();
		if (Palette.has(n, "cliff", "peak", "stony", "spire", "rocky", "mountain", "jagged", "yosemite", "shield", "slopes", "haze")) return Blocks.IRON_ORE.defaultBlockState();
		return null;
	}

	private void tunnel(int n, int x, int z) {
		String biome = world.biomes[world.biome(x, z)];
		boolean lush = Noise.at(x, z, 34, 81) * .5 + .5 < .22 + .55 * c.lush[n] && Noise.at(x, z, 7, 82) > -.75;
		BlockState ore = ore(biome);
		int top = c.top[n], roof = c.roof[n], water = c.water[n];
		if (roof == Shaper.NONE) {                           // the wall: uneven alcoves, some of which open into a cave
			double out = c.d[n] - 4;
			int high = (int) Math.round(5 + 2 * Noise.at(x, z, 9, 83) - Math.max(out, 0) * .3);
			if (out < 9 && Noise.at(x, z, 23, 84) > .62) for (int y = Shaper.SEA + 1; y <= Shaper.SEA + high; y++) if (rock(level.getBlockState(p.set(x, y, z)))) level.setBlock(p, Blocks.AIR.defaultBlockState(), FLAGS);
			for (int y = top - 4; y <= Shaper.SEA + 20; y++) face(x, y, z, lush, ore);
			return;
		}
		for (int k = 0; k < 3; k++) {                       // bed and roof, three blocks deep
			bed(x, top - k, z, lush && k < 2, ore, k);
			if (rock(level.getBlockState(p.set(x, roof + 1 + k, z)))) {
				BlockState s = veined(x, roof + 1 + k, z) && ore != null ? ore : k > 0 ? null : lush ? Noise.at(x, z, 5, 85) > -.5 ? Blocks.MOSS_BLOCK.defaultBlockState() : Palette.pick("", "", "tunnel_lush", x, roof, z) : Palette.pick("", "", "tunnel_wall", x, roof, z);
				if (s != null) level.setBlock(p, s, FLAGS);
			}
		}
		if (!level.getBlockState(p.set(x, roof + 1, z)).isSolidRender(level, p)) return;
		int floor = water != Shaper.NONE ? water : top, room = roof - floor;
		if (lush) {
			if (room > 4 && Noise.unit(x, z, 86) < .16) {     // glow berries
				int l = 1 + (int) (Noise.unit(x, z, 87) * Math.min(room - 3, 8));
				for (int k = 0; k < l; k++) {
					boolean berries = Noise.unit(x, z, 88 + k) < .28;
					level.setBlock(p.set(x, roof - k, z), (k == l - 1 ? Blocks.CAVE_VINES : Blocks.CAVE_VINES_PLANT).defaultBlockState().setValue(CaveVines.BERRIES, berries), FLAGS);
				}
			} else if (room > 3 && Noise.unit(x, z, 89) < .05) level.setBlock(p.set(x, roof, z), Blocks.SPORE_BLOSSOM.defaultBlockState(), FLAGS);
			else if (room > 2 && Noise.unit(x, z, 90) < .12) level.setBlock(p.set(x, roof, z), Blocks.HANGING_ROOTS.defaultBlockState(), FLAGS);
			if (water == Shaper.NONE && level.getBlockState(p.set(x, top + 1, z)).isAir() && level.getBlockState(p.set(x, top, z)).is(BlockTags.DIRT)) {
				double v = Noise.unit(x, z, 91);
				p.set(x, top + 1, z);
				if (v < .26) level.setBlock(p, Blocks.GRASS.defaultBlockState(), FLAGS);
				else if (v < .4) level.setBlock(p, Blocks.MOSS_CARPET.defaultBlockState(), FLAGS);
				else if (v < .44) level.setBlock(p, Blocks.AZALEA.defaultBlockState(), FLAGS);
				else if (v < .47) level.setBlock(p, Blocks.FLOWERING_AZALEA.defaultBlockState(), FLAGS);
				else if (v < .51) level.setBlock(p, Blocks.BIG_DRIPLEAF.defaultBlockState().setValue(BigDripleafBlock.FACING, Direction.from2DDataValue((int) (v * 1e4) & 3)), FLAGS);
			}
		} else if (room > 1 && Noise.at(x, z, 11, 92) > .42 && Noise.unit(x, z, 93) < .55) level.setBlock(p.set(x, roof, z), Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(Direction.UP), true), FLAGS);
	}

	/** Patches, about 1.5 % of the rock: three times what iron has at its best heights. */
	private static boolean veined(int x, int y, int z) {
		return Noise.at(x, z, 30, 94) > .15 && Noise.at(x, y, z, 3.2, 95) > .56;
	}

	private void bed(int x, int y, int z, boolean lush, BlockState ore, int deep) {
		if (!rock(level.getBlockState(p.set(x, y, z)))) return;
		BlockState s = ore != null && veined(x, y, z) ? ore : deep == 2 ? null : Palette.pick("", "", lush ? "tunnel_lush" : "tunnel_bed", x, 0, z);
		if (s != null) level.setBlock(p, s, FLAGS);
	}

	private void face(int x, int y, int z, boolean lush, BlockState ore) {
		if (!rock(level.getBlockState(p.set(x, y, z)))) return;
		Direction bare = null;
		for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.set(x + d.getStepX(), y, z + d.getStepZ())).isAir()) bare = d;
		p.set(x, y, z);
		if (ore != null && veined(x, y, z) && c.d[((z & 15) << 4) + (x & 15)] < 8) level.setBlock(p, ore, FLAGS);
		else if (bare != null) {
			BlockState s = Palette.pick("", "", lush ? "tunnel_lush" : "tunnel_wall", x, y, z);
			if (s != null) level.setBlock(p, s, FLAGS);
			if (!lush && Noise.at(x, y, z, 8, 96) > .5) level.setBlock(p.set(x + bare.getStepX(), y, z + bare.getStepZ()), Blocks.GLOW_LICHEN.defaultBlockState().setValue(MultifaceBlock.getFaceProperty(bare.getOpposite()), true), FLAGS);
		}
	}

	/** Lakes on cold plateaus are frozen; the ice has melted where a river leaves. */
	private void ice(int n, int x, int z) {
		double river = 99;
		Shaper.Near r = new Shaper.Near();
		for (PreviewWorld.Piece q : world.pieces(pos)) if (q.kind() != PreviewWorld.Kind.TUNNEL) r.look(q, x + .5, z + .5, 0);
		if (r.d < 1e8) river = r.d;
		if (river > 7 + 4 * Noise.at(x, z, 8, 97) && level.getBlockState(p.set(x, c.water[n], z)).is(Blocks.WATER)) level.setBlock(p, (Noise.at(x, z, 10, 98) > .3 ? Blocks.PACKED_ICE : Blocks.ICE).defaultBlockState(), FLAGS);
	}

	/** A river that ends at a cliff falls into the sea: water in the air just past the edge (RIV-127, RIV-146). */
	private void falls() {
		for (PreviewWorld.Piece q : world.pieces(pos)) {
			if (!q.falls() || q.b().level() <= Shaper.SEA + 4) continue;
			double ax = q.b().x() - q.a().x(), az = q.b().z() - q.a().z(), l = Math.max(Math.hypot(ax, az), .01);
			ax /= l;
			az /= l;
			int lip = (int) Math.ceil(q.b().level() - 1e-3);
			for (int n = 0; n < 256; n++) {
				int x = pos.getMinBlockX() + (n & 15), z = pos.getMinBlockZ() + (n >> 4);
				double dx = x + .5 - q.a().x(), dz = z + .5 - q.a().z(), t = dx * ax + dz * az, side = Math.abs(dx * az - dz * ax);
				if (t < 0 || t > l || side > q.a().half() * (.75 + .2 * Noise.at(x, z, 5, 99))) continue;
				if (!level.getBlockState(p.set(x, lip, z)).isAir() || !level.getBlockState(p.set(x, lip - 2, z)).isAir()) continue;
				boolean edge = false;
				for (int k = 1; k <= 2 && !edge; k++) edge = level.getBlockState(p.set((int) Math.floor(x + .5 - ax * k), lip, (int) Math.floor(z + .5 - az * k))).getFluidState().isSource()
						|| !level.getBlockState(p).getFluidState().isEmpty() && level.getBlockState(p.move(0, -1, 0)).canOcclude();
				if (!edge) continue;
				for (int y = lip; y > Shaper.SEA - 1 && level.getBlockState(p.set(x, y, z)).isAir(); y--) level.setBlock(p, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, y == lip ? 1 : 8), FLAGS);
			}
		}
	}

	private BlockState log(String biome) {
		if (Palette.has(biome, "birch")) return Blocks.BIRCH_LOG.defaultBlockState();
		if (Palette.has(biome, "taiga", "grove", "alpine", "siberian", "spruce", "highland")) return Blocks.SPRUCE_LOG.defaultBlockState();
		if (Palette.has(biome, "jungle")) return Blocks.JUNGLE_LOG.defaultBlockState();
		if (Palette.has(biome, "savanna")) return Blocks.ACACIA_LOG.defaultBlockState();
		return Blocks.OAK_LOG.defaultBlockState();
	}

	private void put(int x, int y, int z, BlockState s) {
		BlockState old = level.getBlockState(p.set(x, y, z));
		if (old.isAir() || !old.getFluidState().isEmpty() || old.getMaterial().isReplaceable()) level.setBlock(p, s, FLAGS);
	}

	/** Boulders, fallen logs, scraps of walls, old bones; near forks and mouths of tunnels also the wood of wrecked boats (RIV-125). */
	private void debris() {
		for (int k = 0; k < 3; k++) {
			int i = 2 + (int) (Noise.unit(pos.x, pos.z, 101 + k) * 12), j = 2 + (int) (Noise.unit(pos.x, pos.z, 111 + k) * 12), n = j * 16 + i, x = pos.getMinBlockX() + i, z = pos.getMinBlockZ() + j;
			if (c.water[n] == Shaper.NONE || c.d[n] > -1.5) continue;
			boolean under = c.roof[n] != Shaper.NONE;
			double crowd = under ? c.lush[n] : 0, v = Noise.unit(x, z, 121);
			if (v > (c.lake[n] ? .12 : .2) + .45 * crowd) continue;
			int bed = c.top[n], deep = c.water[n] - bed;
			String biome = world.biomes[world.biome(x, z)];
			double sort = Noise.unit(x, z, 122);
			if (under && crowd > .4 && sort < .4) wreck(x, bed, z, deep);
			else if (sort < .62) boulder(x, bed, z, Math.min(.9 + Noise.unit(x, z, 123) * (.6 + deep * .45), c.half[n] > 0 ? Math.max(c.half[n] * .35, 1) : 3), under || Palette.family(biome).equals("stone"));
			else if (sort < .88) {
				Direction.Axis a = Noise.unit(x, z, 124) < .5 ? Direction.Axis.X : Direction.Axis.Z;
				int l = 3 + (int) (Noise.unit(x, z, 125) * 4);
				BlockState s = log(biome).setValue(RotatedPillarBlock.AXIS, a);
				for (int t = 0; t < l; t++) put(x + (a == Direction.Axis.X ? t - l / 2 : 0), bed + 1 + (deep > 2 && t == 0 ? 1 : 0), z + (a == Direction.Axis.Z ? t - l / 2 : 0), s);
			} else if (sort < .95) for (int t = 0; t < 9; t++) {      // a scrap of wall
				int a = t % 3 - 1, h = (int) (Noise.unit(x + t, z, 126) * Math.min(deep + 1, 4));
				for (int y = 1; y <= h; y++) put(x + (t < 6 ? a : -1), bed + y, z + (t < 6 ? t / 3 * 3 : a), (Noise.unit(x + t, z + y, 127) < .5 ? Blocks.MOSSY_COBBLESTONE : Noise.unit(x + t, z + y, 128) < .5 ? Blocks.STONE_BRICKS : Blocks.MOSSY_STONE_BRICKS).defaultBlockState());
			} else {                                            // bones, in place of the pack's ancient corpses, whose mod is not in this instance
				put(x, bed + 1, z, Blocks.SKELETON_SKULL.defaultBlockState());
				put(x + 1, bed + 1, z, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
			}
		}
	}

	private void boulder(int x, int bed, int z, double r, boolean bare) {
		int k = (int) Math.ceil(r);
		for (int a = -k; a <= k; a++) for (int b = -k; b <= k; b++) for (int y = 0; y <= k; y++) {
			if (Math.sqrt(a * a + b * b + 1.3 * y * y) > r + .45 * Noise.at(x + a, bed + y, z + b, 2, 131)) continue;
			double v = Noise.unit(x + a, z + b, 132 + y);
			put(x + a, bed + y + 1, z + b, (v < .3 ? Blocks.COBBLESTONE : v < .45 || !bare && v < .7 ? Blocks.MOSSY_COBBLESTONE : v < .8 ? Blocks.STONE : Blocks.ANDESITE).defaultBlockState());
		}
	}

	private void wreck(int x, int bed, int z, int deep) {
		boolean turn = Noise.unit(x, z, 141) < .5;
		int l = 5 + (int) (Noise.unit(x, z, 142) * 4);
		for (int t = 0; t < l; t++) for (int a = -1; a <= 1; a++) {
			if (Noise.unit(x + t, z + a, 143) < .25) continue;
			int u = t - l / 2, y = bed + 1 + (a == 0 ? 0 : 1) + (t > l - 3 ? Math.min(deep, 3) - 1 : 0);      // the bow sticks up
			put(x + (turn ? u : a), y, z + (turn ? a : u), (a == 0 ? Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, turn ? Direction.Axis.X : Direction.Axis.Z) : Blocks.SPRUCE_PLANKS.defaultBlockState()));
		}
		for (int y = 1; y <= deep + 2; y++) put(x, bed + 1 + y, z, Blocks.SPRUCE_FENCE.defaultBlockState());
	}
}
