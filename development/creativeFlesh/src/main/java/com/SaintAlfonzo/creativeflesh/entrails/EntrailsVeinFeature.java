// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.entrails;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Feature {@code creativeflesh:entrails_wall_veins} (plan_flesh_that_hates.md 3.7, R12, A7): the Entrails lines on cave
 * walls. The Heap's surface rule paints the lines on floors and ceilings where its 2D noise band is hit
 * ({@code noise_threshold}, tools/gen_visceral_heap.py); the surface rule never reaches walls, so this feature walks the
 * same noise over one chunk and, in a column inside the band, swaps each exposed wall block (a target with air beside
 * it) and {@code depth} blocks behind it to {@code state}. Config and placement are generated with the surface rule into
 * Creative Worldgen's {@code packs/biomesoplenty+creativeflesh/}.
 */
public final class EntrailsVeinFeature extends Feature<EntrailsVeinFeature.Config> {

	public record Config(ResourceKey<NormalNoise.NoiseParameters> noise, double minThreshold, double maxThreshold,
			int minY, int maxY, IntProvider depth, HolderSet<Block> targets, BlockState state) implements FeatureConfiguration {

		public static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(
				ResourceKey.codec(Registry.NOISE_REGISTRY).fieldOf("noise").forGetter(Config::noise),
				Codec.DOUBLE.fieldOf("min_threshold").forGetter(Config::minThreshold),
				Codec.DOUBLE.fieldOf("max_threshold").forGetter(Config::maxThreshold),
				Codec.INT.fieldOf("min_y").forGetter(Config::minY),
				Codec.INT.fieldOf("max_y").forGetter(Config::maxY),
				IntProvider.codec(0, 8).fieldOf("depth").forGetter(Config::depth),
				RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("targets").forGetter(Config::targets),
				BlockState.CODEC.fieldOf("state").forGetter(Config::state)
		).apply(i, Config::new));
	}

	public EntrailsVeinFeature() {
		super(Config.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<Config> context) {
		Config cfg = context.config();
		WorldGenLevel level = context.level();
		NormalNoise noise = level.getLevel().getChunkSource().randomState().getOrCreateNoise(cfg.noise());
		int x0 = context.origin().getX() & ~15;
		int z0 = context.origin().getZ() & ~15;
		int minY = Math.max(cfg.minY(), level.getMinBuildHeight());
		int maxY = Math.min(cfg.maxY(), level.getMaxBuildHeight() - 1);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		BlockPos.MutableBlockPos side = new BlockPos.MutableBlockPos();
		boolean placed = false;
		for (int dx = 0; dx < 16; dx++) {
			for (int dz = 0; dz < 16; dz++) {
				int x = x0 + dx, z = z0 + dz;
				double v = noise.getValue(x, 0.0, z);
				if (v < cfg.minThreshold() || v > cfg.maxThreshold()) continue;
				for (int y = minY; y <= maxY; y++) {
					pos.set(x, y, z);
					if (!level.getBlockState(pos).is(cfg.targets())) continue;
					for (Direction dir : Direction.Plane.HORIZONTAL) {
						side.setWithOffset(pos, dir);
						if (!level.getBlockState(side).isAir()) continue;
						level.setBlock(pos, cfg.state(), Block.UPDATE_CLIENTS);
						int depth = cfg.depth().sample(context.random());
						Direction back = dir.getOpposite();
						for (int d = 1; d <= depth; d++) {
							side.setWithOffset(pos, back.getStepX() * d, 0, back.getStepZ() * d);
							if (level.getBlockState(side).is(cfg.targets())) level.setBlock(side, cfg.state(), Block.UPDATE_CLIENTS);
						}
						placed = true;
						break;
					}
				}
			}
		}
		return placed;
	}
}
