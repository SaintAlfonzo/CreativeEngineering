// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * 26.4's ice cave band rule (row {@code creative-split #8}, CS-154), as a first-step feature instead of a surface rule:
 * every stone or deepslate block of the chunk whose biome is the ice caves turns calcite or packed ice by the 3D
 * {@code ice_cave_gradient} noise ({@link FrostbittenRules#iceBand}); the rest stays. Runs once per chunk from the
 * chunk's corner and writes only inside that chunk, skipping 4x4x4 cells of other biomes.
 */
public class IceCaveBandsFeature extends Feature<IceCaveBandsConfig> {
	public IceCaveBandsFeature(Codec<IceCaveBandsConfig> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<IceCaveBandsConfig> ctx) {
		IceCaveBandsConfig c = ctx.config();
		WorldGenLevel level = ctx.level();
		NormalNoise noise = level.getLevel().getChunkSource().randomState().getOrCreateNoise(c.noise());
		int x0 = ctx.origin().getX() & ~15, z0 = ctx.origin().getZ() & ~15;
		ChunkAccess chunk = level.getChunk(x0 >> 4, z0 >> 4);
		int bottom = level.getMinBuildHeight();
		boolean changed = false;
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int qx = 0; qx < 4; qx++) {
			for (int qz = 0; qz < 4; qz++) {
				int top = 0;
				for (int dx = 0; dx < 4; dx++)
					for (int dz = 0; dz < 4; dz++)
						top = Math.max(top, chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, qx * 4 + dx, qz * 4 + dz));
				for (int y4 = bottom; y4 <= top; y4 += 4) {
					int bx = x0 + qx * 4, bz = z0 + qz * 4;
					if (!level.getNoiseBiome(QuartPos.fromBlock(bx), QuartPos.fromBlock(y4), QuartPos.fromBlock(bz)).is(c.biome())) continue;
					for (int dx = 0; dx < 4; dx++) {
						for (int dz = 0; dz < 4; dz++) {
							for (int dy = 0; dy < 4 && y4 + dy <= top; dy++) {
								p.set(bx + dx, y4 + dy, bz + dz);
								if (!chunk.getBlockState(p).is(c.replaceable())) continue;
								int band = FrostbittenRules.iceBand(noise.getValue(p.getX(), p.getY(), p.getZ()));
								if (band == 0) continue;
								BlockState to = band == 1 ? c.thinBand() : c.wideBand();
								chunk.setBlockState(p, to, false);
								changed = true;
							}
						}
					}
				}
			}
		}
		return changed;
	}
}
