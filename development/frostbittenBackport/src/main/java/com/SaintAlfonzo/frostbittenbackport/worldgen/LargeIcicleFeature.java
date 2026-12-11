// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Column;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;

/**
 * 26.4's large icicles ({@code minecraft:large_speleothem} with packed ice; row {@code creative-split #8}), written for
 * 1.19.2: 1.19.2's large dripstone shape with a configurable column block. In an open cave column at least 4 high, a
 * hanging cone grows from the ceiling and a standing cone from the floor, both of the same radius (capped by the cave
 * height); each cone's root moves back into the rock until its rim circle is solid, halving the radius when it cannot.
 * Wide blunt pairs lean with a random wind. Only air and water (and lava) are filled.
 */
public class LargeIcicleFeature extends Feature<LargeIcicleConfig> {
	public LargeIcicleFeature(Codec<LargeIcicleConfig> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<LargeIcicleConfig> ctx) {
		LargeIcicleConfig c = ctx.config();
		WorldGenLevel level = ctx.level();
		RandomSource random = ctx.random();
		BlockPos origin = ctx.origin();
		if (!open(level.getBlockState(origin))) return false;
		Optional<Column> scan = Column.scan(level, origin, c.floorToCeilingSearchRange(), LargeIcicleFeature::open,
				s -> s.is(c.baseBlock().getBlock()) || s.is(c.replaceableBlocks()) || s.is(Blocks.LAVA));
		if (scan.isEmpty() || !(scan.get() instanceof Column.Range range) || range.height() < 4) return false;
		int capByHeight = (int) (range.height() * c.maxColumnRadiusToCaveHeightRatio());
		int maxRadius = Mth.clamp(capByHeight, c.columnRadius().getMinValue(), c.columnRadius().getMaxValue());
		int radius = Mth.randomBetweenInclusive(random, c.columnRadius().getMinValue(), maxRadius);
		Cone down = new Cone(origin.atY(range.ceiling() - 1), false, radius, c.stalactiteBluntness().sample(random), c.heightScale().sample(random));
		Cone up = new Cone(origin.atY(range.floor() + 1), true, radius, c.stalagmiteBluntness().sample(random), c.heightScale().sample(random));
		Wind wind = down.windy(c) && up.windy(c)
				? new Wind(origin.getY(), random, c.windSpeed().sample(random), 16 - radius) : Wind.NONE;
		boolean downOk = down.settle(level, wind);
		boolean upOk = up.settle(level, wind);
		BlockState block = c.baseBlock().getBlock().defaultBlockState();
		if (downOk) down.fill(level, random, wind, block);
		if (upOk) up.fill(level, random, wind, block);
		return true;
	}

	static boolean open(BlockState s) {
		return s.isAir() || s.is(Blocks.WATER);
	}

	static boolean openOrLava(LevelAccessor level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return open(s) || s.is(Blocks.LAVA);
	}

	/** True when the center and a ring of points about 6 blocks apart on the circle are all solid. */
	static boolean rimSolid(WorldGenLevel level, BlockPos center, int radius) {
		if (openOrLava(level, center)) return false;
		float step = 6.0F / radius;
		for (float a = 0.0F; a < Mth.TWO_PI; a += step) {
			if (openOrLava(level, center.offset((int) (Mth.cos(a) * radius), 0, (int) (Mth.sin(a) * radius)))) return false;
		}
		return true;
	}

	private static final class Cone {
		BlockPos root;
		final boolean up;
		int radius;
		final double bluntness;
		final double scale;

		Cone(BlockPos root, boolean up, int radius, double bluntness, double scale) {
			this.root = root;
			this.up = up;
			this.radius = radius;
			this.bluntness = bluntness;
			this.scale = scale;
		}

		int heightAt(double dist) {
			return (int) FrostbittenRules.speleothemHeight(dist, radius, scale, bluntness);
		}

		boolean windy(LargeIcicleConfig c) {
			return radius >= c.minRadiusForWind() && bluntness >= c.minBluntnessForWind();
		}

		/** Moves the root up to 10 blocks into the rock until its rim is solid; halves the radius on failure. */
		boolean settle(WorldGenLevel level, Wind wind) {
			while (radius > 1) {
				BlockPos.MutableBlockPos p = root.mutable();
				int tries = Math.min(10, heightAt(0));
				for (int i = 0; i < tries; i++) {
					if (level.getBlockState(p).is(Blocks.LAVA)) return false;
					if (rimSolid(level, wind.shift(p), radius)) {
						root = p.immutable();
						return true;
					}
					p.move(0, up ? -1 : 1, 0);
				}
				radius /= 2;
			}
			return false;
		}

		void fill(WorldGenLevel level, RandomSource random, Wind wind, BlockState block) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					float dist = Mth.sqrt(dx * dx + dz * dz);
					if (dist > radius) continue;
					int height = heightAt(dist);
					if (height <= 0) continue;
					if (random.nextFloat() < 0.2) height = (int) (height * Mth.randomBetween(random, 0.8F, 1.0F));
					BlockPos.MutableBlockPos p = root.offset(dx, 0, dz).mutable();
					boolean leftRock = false;
					int top = up ? level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, p.getX(), p.getZ()) : Integer.MAX_VALUE;
					for (int i = 0; i < height && p.getY() < top; i++) {
						BlockPos at = wind.shift(p);
						if (openOrLava(level, at)) {
							leftRock = true;
							level.setBlock(at, block, 2);
						} else if (leftRock && level.getBlockState(at).is(BlockTags.BASE_STONE_OVERWORLD)) {
							break;
						}
						p.move(0, up ? 1 : -1, 0);
					}
				}
			}
		}
	}

	/** Horizontal lean growing with the distance from the origin height, capped so the cone stays near its chunk. */
	private static final class Wind {
		static final Wind NONE = new Wind();
		final int originY;
		final double vx, vz;
		final int max;
		final boolean on;

		private Wind() {
			originY = 0;
			vx = vz = 0;
			max = 0;
			on = false;
		}

		Wind(int originY, RandomSource random, float speed, int max) {
			this.originY = originY;
			this.max = max;
			float dir = Mth.randomBetween(random, 0.0F, Mth.PI);
			vx = Mth.cos(dir) * speed;
			vz = Mth.sin(dir) * speed;
			on = true;
		}

		BlockPos shift(BlockPos p) {
			if (!on) return p;
			int dy = originY - p.getY();
			return p.offset(Mth.clamp(Mth.floor(vx * dy), -max, max), 0, Mth.clamp(Mth.floor(vz * dy), -max, max));
		}
	}
}
