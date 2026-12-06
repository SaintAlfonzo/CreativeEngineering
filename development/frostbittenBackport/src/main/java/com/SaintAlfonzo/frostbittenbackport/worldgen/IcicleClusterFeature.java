// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.SaintAlfonzo.frostbittenbackport.block.FBBlocks;
import com.SaintAlfonzo.frostbittenbackport.block.IcicleBlock;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DripstoneThickness;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.material.Fluids;

/**
 * Hanging icicles under a cave ceiling (26.4's icicle_cluster, ceiling only, written for 1.19.2 and simplified): around
 * the origin, each column within the radius finds the ceiling near the origin's and, by chance falling toward the rim,
 * hangs an icicle as long as the cluster height at the center and shorter outward (at least 1, never touching the
 * floor). Long enough columns get the attached base by the base rule (FB-6, FB-7). 26.4 also turns the ceiling above
 * into packed ice; this does not (its replaceable list is empty in 26.4's icicle_cluster).
 */
public class IcicleClusterFeature extends Feature<IcicleClusterConfig> {
	public IcicleClusterFeature(Codec<IcicleClusterConfig> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<IcicleClusterConfig> ctx) {
		IcicleClusterConfig c = ctx.config();
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos origin = ctx.origin();
		if (!level.isEmptyBlock(origin)) return false;
		Integer ceiling = ceilingAbove(level, origin, c.searchRange());
		if (ceiling == null) return false;
		int radius = c.radius().sample(random);
		int height = c.height().sample(random);
		float density = c.density().sample(random);
		boolean placed = false;
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				double dist = Math.sqrt(dx * dx + dz * dz);
				if (dist > radius) continue;
				if (random.nextDouble() >= FrostbittenRules.clusterChance(density, dist, radius, c.edge(), c.rimChance())) continue;
				BlockPos col = new BlockPos(origin.getX() + dx, ceiling - 1, origin.getZ() + dz);
				Integer top = ceilingAbove(level, col.below(3), 6);
				if (top == null) continue;
				int room = 0;
				BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(col.getX(), top - 1, col.getZ());
				while (room < height + 1 && level.isEmptyBlock(p)) {
					room++;
					p.move(Direction.DOWN);
				}
				if (room < 2) continue;
				int length = FrostbittenRules.clusterLength(height, dist, radius, random.nextInt(3) - 1, room - 1);
				hang(level, new BlockPos(col.getX(), top - 1, col.getZ()), length);
				placed = true;
			}
		}
		return placed;
	}

	/** Y of the first sturdy-bottomed block above {@code from} within {@code range}, through air only. */
	private static Integer ceilingAbove(WorldGenLevel level, BlockPos from, int range) {
		BlockPos.MutableBlockPos p = from.mutable();
		for (int i = 0; i <= range; i++) {
			if (level.isOutsideBuildHeight(p)) return null;
			if (!level.isEmptyBlock(p)) {
				return level.getBlockState(p).isFaceSturdy(level, p, Direction.DOWN) && i > 0 ? p.getY() : null;
			}
			p.move(Direction.UP);
		}
		return null;
	}

	private static void hang(WorldGenLevel level, BlockPos start, int length) {
		BlockState icicle = FBBlocks.ICICLE.get().defaultBlockState().setValue(IcicleBlock.TIP_DIRECTION, Direction.DOWN)
				.setValue(IcicleBlock.WATERLOGGED, false);
		DripstoneThickness[] kinds = {DripstoneThickness.TIP, DripstoneThickness.FRUSTUM, DripstoneThickness.MIDDLE, DripstoneThickness.BASE};
		boolean base = IcicleBlock.baseShown(start, length);
		for (int i = 0; i < length; i++) {
			BlockPos p = start.below(i);
			int fromTip = length - 1 - i;
			BlockState s = icicle.setValue(IcicleBlock.THICKNESS, kinds[FrostbittenRules.segmentFromTip(fromTip, length)])
					.setValue(IcicleBlock.ATTACHED, i == 0 && base)
					.setValue(IcicleBlock.WATERLOGGED, level.getFluidState(p).getType() == Fluids.WATER);
			level.setBlock(p, s, 2);
		}
	}
}
