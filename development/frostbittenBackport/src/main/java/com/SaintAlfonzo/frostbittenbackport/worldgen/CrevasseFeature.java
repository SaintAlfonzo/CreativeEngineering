// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import org.jetbrains.annotations.Nullable;

/**
 * Minecraft 26.4's ice crevasse (row {@code temperature #32}, FB-3), written for 1.19.2 from what 26.4 does: from the
 * origin two branches run in opposite directions along a wandering path (half of {@code max_length} each), tapering;
 * each step finds the carvable floor near the path and marks the columns within the current half width. Columns cut
 * off by a step of more than 1 block are dropped; a crevasse under {@code min_footprint} columns is not placed. Each
 * column is carved {@code carve_depth} deep (less toward the ends), filled with {@code fill_block} from the fill level
 * down, its outer sides and bottom sealed with the floor block it had, and capped with {@code surface_block}. 26.4
 * fills to {@code fill_depth} under the origin, leaving air under the lid; {@code fill_to_surface} fills each column to
 * just under its lid instead; {@code air_gap} (pack, CS-92) fills to one flat level 0 to 3 blocks under the lids
 * ({@link FrostbittenRules#crevasseGapFill}). Thick spots (pack, FB-4) stack more lid layers under edge columns of
 * large crevasses.
 */
public class CrevasseFeature extends Feature<CrevasseConfig> {
	public CrevasseFeature(Codec<CrevasseConfig> codec) {
		super(codec);
	}

	private record Column(BlockPos surface, BlockState original, int depth) {
		int bottom() {
			return surface.getY() - depth;
		}

		boolean containsY(int y) {
			return y >= bottom() && y <= surface.getY();
		}
	}

	private record Surface(BlockPos pos, BlockState block) {}

	@Override
	public boolean place(FeaturePlaceContext<CrevasseConfig> ctx) {
		CrevasseConfig c = ctx.config();
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos origin = ctx.origin();
		int carveDepth = c.carveDepth().sample(random);
		if (origin.getY() <= level.getMinBuildHeight() + carveDepth) return false;
		float yaw = random.nextFloat() * Mth.TWO_PI;
		int fillDepth = c.fillDepth().sample(random);
		Long2ObjectOpenHashMap<Column> columns = new Long2ObjectOpenHashMap<>(64);
		for (int side = 0; side < 2; side++) branch(c, columns, level, origin, c.maxLength() / 2, carveDepth, yaw + side * Mth.PI, random);
		keepConnected(columns, origin);
		if (columns.size() < c.minFootprint()) return false;

		int lowest = columns.values().stream().mapToInt(col -> col.surface.getY()).min().orElse(origin.getY());
		int sharedFill = Math.min(origin.getY() - fillDepth, lowest - 1);
		if (c.airGap().isPresent()) {
			int highest = columns.values().stream().mapToInt(col -> col.surface.getY()).max().orElse(origin.getY());
			IntProvider gap = c.airGap().get();
			sharedFill = FrostbittenRules.crevasseGapFill(lowest, highest, gap.sample(random), gap.getMaxValue());
		}
		List<Column> sorted = columns.values().stream()
				.sorted(Comparator.comparingInt((Column col) -> col.surface.getX()).thenComparingInt(col -> col.surface.getZ())).toList();
		for (Column col : sorted) {
			int fill = c.fillToSurface() && c.airGap().isEmpty() ? col.surface.getY() - 1 : sharedFill;
			if (carve(c, level, columns, col, fill, random)) thicken(c, level, columns, col, random);
		}
		return true;
	}

	@Nullable
	private Surface findSurface(CrevasseConfig c, WorldGenLevel level, BlockPos center, int range) {
		BlockPos top = center.above(range / 2);
		boolean airAbove = level.getBlockState(top.above()).isAir();
		int minY = Math.max(level.getMinBuildHeight(), top.getY() - range);
		BlockPos.MutableBlockPos p = top.mutable();
		while (p.getY() >= minY) {
			BlockState s = level.getBlockState(p);
			if (airAbove && c.carvableBlocks().test(level, p)) return new Surface(p.immutable(), s);
			airAbove = s.isAir();
			p.move(Direction.DOWN);
		}
		return null;
	}

	private void branch(CrevasseConfig c, Long2ObjectOpenHashMap<Column> columns, WorldGenLevel level, BlockPos origin, int length,
			int carveDepth, float yaw, RandomSource random) {
		double x = origin.getX();
		double z = origin.getZ();
		int lastY = origin.getY();
		float turn = 0.0F;
		for (int step = 0; step < length; step++) {
			x += Math.cos(yaw);
			z += Math.sin(yaw);
			turn = turn * 0.5F + (float) random.nextGaussian() * random.nextFloat() * c.twistiness();
			yaw += turn * c.turnFactor();
			int bx = Mth.floor(x);
			int bz = Mth.floor(z);
			Surface s = findSurface(c, level, new BlockPos(bx, lastY, bz), c.cursorSurfaceSearchRange());
			if (s == null) continue;
			float taper = 1.0F - (float) step / length * c.tapering();
			float radius = Math.max(c.maxWidth() * 0.5F * taper, 0.5F);
			int maxDepth = Math.max((int) (carveDepth * taper), 1);
			int r = Mth.ceil(radius);
			for (int cx = bx - r; cx <= bx + r; cx++) {
				for (int cz = bz - r; cz <= bz + r; cz++) {
					int dx = cx - bx;
					int dz = cz - bz;
					if (dx * dx + dz * dz > radius * radius) continue;
					long key = ChunkPos.asLong(cx, cz);
					if (columns.containsKey(key)) continue;
					Surface cs = findSurface(c, level, new BlockPos(cx, s.pos.getY(), cz), c.columnSurfaceSearchRange());
					if (cs == null) continue;
					int depth = 1;
					BlockPos.MutableBlockPos t = cs.pos.mutable().move(Direction.DOWN);
					while (depth < maxDepth && c.carvableBlocks().test(level, t)) {
						t.move(Direction.DOWN);
						depth++;
					}
					columns.put(key, new Column(cs.pos, cs.block, depth - 1));
				}
			}
			lastY = s.pos.getY();
		}
	}

	@Nullable
	private static Column at(Long2ObjectOpenHashMap<Column> columns, int x, int z) {
		return columns.get(ChunkPos.asLong(x, z));
	}

	private static boolean steep(Long2ObjectOpenHashMap<Column> columns, Column col) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos n = col.surface.relative(d);
			Column o = at(columns, n.getX(), n.getZ());
			if (o != null && Math.abs(col.surface.getY() - o.surface.getY()) > 1) return true;
		}
		return false;
	}

	/** Keeps the columns reachable from the origin without crossing a step of more than 1 block. */
	private static void keepConnected(Long2ObjectOpenHashMap<Column> columns, BlockPos origin) {
		Column first = at(columns, origin.getX(), origin.getZ());
		if (first == null || steep(columns, first)) {
			columns.clear();
			return;
		}
		List<Column> keep = new ArrayList<>();
		LongOpenHashSet seen = new LongOpenHashSet();
		keep.add(first);
		seen.add(ChunkPos.asLong(origin.getX(), origin.getZ()));
		for (int i = 0; i < keep.size(); i++) {
			for (Direction d : Direction.Plane.HORIZONTAL) {
				BlockPos n = keep.get(i).surface.relative(d);
				Column o = at(columns, n.getX(), n.getZ());
				long key = ChunkPos.asLong(n.getX(), n.getZ());
				if (o != null && !seen.contains(key) && !steep(columns, o)) {
					keep.add(o);
					seen.add(key);
				}
			}
		}
		columns.clear();
		for (Column col : keep) columns.put(ChunkPos.asLong(col.surface.getX(), col.surface.getZ()), col);
	}

	private static boolean exposesSideLiquid(WorldGenLevel level, BlockPos pos) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			if (!level.getFluidState(pos.relative(d)).isEmpty()) return true;
		}
		return false;
	}

	private void sealSides(CrevasseConfig c, WorldGenLevel level, Long2ObjectOpenHashMap<Column> columns, Column col, BlockPos pos, Block placed) {
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos n = pos.relative(d);
			if (c.acceptableBarrier().test(level, n)) continue;
			Column o = at(columns, n.getX(), n.getZ());
			if ((o == null || !o.containsY(pos.getY())) && !level.getBlockState(n).is(placed)) level.setBlock(n, col.original, 2);
		}
	}

	/** Carves one column; true when something was carved (and the lid placed). */
	private boolean carve(CrevasseConfig c, WorldGenLevel level, Long2ObjectOpenHashMap<Column> columns, Column col, int fillLevel,
			RandomSource random) {
		BlockState air = Blocks.AIR.defaultBlockState();
		boolean carved = false;
		BlockPos.MutableBlockPos p = col.surface.mutable();
		while (p.getY() >= col.bottom()) {
			BlockState fill = c.fillBlock().getState(random, p);
			boolean filling = p.getY() <= fillLevel;
			if (!filling && exposesSideLiquid(level, p)) break;
			BlockState put = filling ? fill : air;
			sealSides(c, level, columns, col, p, put.getBlock());
			level.setBlock(p, put, 2);
			if (filling && p.getY() == col.bottom()) {
				BlockPos below = p.below();
				if (!c.acceptableBarrier().test(level, below) && !level.getBlockState(below).is(put.getBlock())) level.setBlock(below, col.original, 2);
			}
			carved = true;
			p.move(Direction.DOWN);
		}
		if (carved) level.setBlock(col.surface, c.surfaceBlock().getState(random, col.surface), 2);
		return carved;
	}

	private void thicken(CrevasseConfig c, WorldGenLevel level, Long2ObjectOpenHashMap<Column> columns, Column col, RandomSource random) {
		if (c.thickSpots().isEmpty()) return;
		CrevasseConfig.ThickSpots t = c.thickSpots().get();
		boolean edge = false;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos n = col.surface.relative(d);
			if (at(columns, n.getX(), n.getZ()) == null) edge = true;
		}
		int layers = FrostbittenRules.thickSpotLayers(edge, columns.size(), t.minFootprint(), t.chance(), random.nextDouble(), t.layers().sample(random));
		for (int i = 1; i <= layers && i < col.depth; i++) {
			BlockPos p = col.surface.below(i);
			level.setBlock(p, t.lowerBlock().getState(random, p), 2);
		}
	}
}
