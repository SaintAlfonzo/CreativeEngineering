// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.dune;

import com.SaintAlfonzo.creativeworldgen.CWGConfig;
import com.SaintAlfonzo.creativeworldgen.worldgen.drift.SnowDriftFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Sand dunes (row {@code biomes #30}, ruling CA-24): low, wide, rolling ground in sand deserts, 4 to 16 layers high with
 * bare hollows between, red sand where the ground is red sand. Every column of the chunk gets its height from one wave
 * field over the whole world ({@link DuneMath}), so dunes run on across chunks; whole blocks are sand and the top is an
 * Immersive Weathering sand layer. The steps of the ground under a dune are smoothed into its slope. Only on sand
 * under open air in a {@code #creativeworldgen:sand_dunes} biome, never within a few blocks of a structure. Runs once
 * per chunk before plants, which grow on the bare sand and on whole blocks.
 */
public class SandDuneFeature extends Feature<NoneFeatureConfiguration> {

	public SandDuneFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		if (CWGConfig.SPEC.isLoaded() && !CWGConfig.WORLDGEN.sandDunes.get()) return false;
		Block sandLayer = layer("sand_layer_block"), redLayer = layer("red_sand_layer_block");
		if (sandLayer == null || redLayer == null) return false;
		WorldGenLevel level = ctx.level();
		int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
		int center = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x0 + 8, z0 + 8);
		if (SnowDriftFeature.nearStructure(level, x0 + 8, z0 + 8, 9, center)) return false;
		long seed = level.getSeed();
		int[] ground = new int[20 * 20];
		for (int dz = -2; dz < 18; dz++) {
			for (int dx = -2; dx < 18; dx++) {
				ground[(dz + 2) * 20 + dx + 2] = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x0 + dx, z0 + dz);
			}
		}
		boolean any = false;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dz = 0; dz < 16; dz++) {
			for (int dx = 0; dx < 16; dx++) {
				int x = x0 + dx, z = z0 + dz;
				double dune = DuneMath.height(seed, x, z);
				if (dune <= 0.0) continue;
				int own = ground[(dz + 2) * 20 + dx + 2];
				double sum = 0.0;
				for (int a = -2; a <= 2; a++) for (int b = -2; b <= 2; b++) sum += Math.max(own - 2, Math.min(own + 2, ground[(dz + 2 + a) * 20 + dx + 2 + b]));
				int layers = DuneMath.layers(dune, sum / 25.0 - own);
				if (layers <= 0) continue;
				BlockState base = level.getBlockState(p.set(x, own - 1, z));
				if (!base.is(BlockTags.SAND) || !base.isCollisionShapeFullBlock(level, p) || !level.getBlockState(p.set(x, own, z)).isAir()) continue;
				Holder<Biome> biome = level.getBiome(p);
				if (!biome.is(SandDunes.BIOMES)) continue;
				boolean red = base.is(Blocks.RED_SAND);
				int y = own;
				for (; layers >= 8; layers -= 8) {
					level.setBlock(p.set(x, y++, z), (red ? Blocks.RED_SAND : Blocks.SAND).defaultBlockState(), Block.UPDATE_CLIENTS);
				}
				if (layers > 0) {
					level.setBlock(p.set(x, y, z), (red ? redLayer : sandLayer).defaultBlockState()
							.setValue(BlockStateProperties.LAYERS, layers), Block.UPDATE_CLIENTS);
				}
				any = true;
			}
		}
		return any;
	}

	private static Block layer(String path) {
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("immersive_weathering", path));
		return b == null || b == Blocks.AIR || !b.defaultBlockState().hasProperty(BlockStateProperties.LAYERS) ? null : b;
	}
}
