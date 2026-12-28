// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.icecave;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Ice cave layout (CS-172, row {@code temperature #105}; plan_cold_sweat.md 11.6): the feature
 * {@code creativeworldgen:ice_cave_lining}, placed once per chunk (no placement modifiers) by the biome modifier
 * {@code ice_caves_26_4.json} of the {@code frostbittenbackport+immersive_weathering+terralith} pack, first in
 * underground_decoration. Terralith 2.3.12's ice caves are bare stone (FBB-13 census), so the rock around the cave air
 * in a biome of {@code #creativeworldgen:ice_cave/lined} is relined: packed ice inside, a permafrost outer shell, ice
 * or snow floors 1 to 3 blocks deep, cryosol patches on raised permafrost floors ({@link IceCaveMath} holds the rules).
 * Only blocks of {@code #creativeworldgen:ice_cave/liner} (stone types, dirt, gravel; never ores) change, only inside
 * the chunk, only in 4x4x4 biome cells of the lined biomes; the 4-block border is read from the neighbor chunks.
 * Without Immersive Weathering the permafrost and cryosol become packed ice.
 */
public class IceCaveLiningFeature extends Feature<NoneFeatureConfiguration> {

	static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CreativeWorldgen.NS);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> ICE_CAVE_LINING =
			FEATURES.register("ice_cave_lining", IceCaveLiningFeature::new);

	static final TagKey<Biome> LINED = TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(CreativeWorldgen.NS, "ice_cave/lined"));
	static final TagKey<Block> LINER = BlockTags.create(new ResourceLocation(CreativeWorldgen.NS, "ice_cave/liner"));
	static final int PAD = IceCaveMath.SHELL_DEPTH;

	public static void register(IEventBus modBus) {
		FEATURES.register(modBus);
	}

	private static volatile long noiseSeed;
	private static volatile SimplexNoise[] noises;

	public IceCaveLiningFeature() {
		super(NoneFeatureConfiguration.CODEC);
	}

	private static SimplexNoise[] noises(long seed) {
		SimplexNoise[] n = noises;
		if (n == null || noiseSeed != seed) {
			LegacyRandomSource r = new LegacyRandomSource(seed ^ 0x1CECA7E5L);
			n = new SimplexNoise[] {new SimplexNoise(r), new SimplexNoise(r), new SimplexNoise(r), new SimplexNoise(r)};
			noises = n;
			noiseSeed = seed;
		}
		return n;
	}

	private static BlockState block(String id, BlockState fallback) {
		Block b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
		return b == null || b == Blocks.AIR ? fallback : b.defaultBlockState();
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		ChunkPos chunk = new ChunkPos(ctx.origin());
		int x0 = chunk.getMinBlockX(), z0 = chunk.getMinBlockZ();
		int minY = level.getMinBuildHeight(), maxY = level.getMaxBuildHeight() - 1;

		// the lined biome cells (4x4x4) of this chunk and their height range
		int qy0 = minY >> 2, qy1 = maxY >> 2, qh = qy1 - qy0 + 1;
		boolean[] lined = new boolean[16 * qh];
		int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE;
		for (int qy = qy0; qy <= qy1; qy++) {
			for (int qx = 0; qx < 4; qx++) {
				for (int qz = 0; qz < 4; qz++) {
					if (level.getNoiseBiome((x0 >> 2) + qx, qy, (z0 >> 2) + qz).is(LINED)) {
						lined[((qy - qy0) * 4 + qz) * 4 + qx] = true;
						lo = Math.min(lo, qy << 2);
						hi = Math.max(hi, (qy << 2) + 3);
					}
				}
			}
		}
		if (lo > hi) return false;

		// air in the padded box, then the steps from it
		int by0 = Math.max(minY, lo - PAD), by1 = Math.min(maxY, hi + PAD);
		int sx = 16 + 2 * PAD, sz = sx, sy = by1 - by0 + 1;
		boolean[] air = new boolean[sx * sy * sz];
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int y = 0; y < sy; y++) {
			for (int z = 0; z < sz; z++) {
				for (int x = 0; x < sx; x++) {
					p.set(x0 - PAD + x, by0 + y, z0 - PAD + z);
					air[(y * sz + z) * sx + x] = level.getBlockState(p).isAir();
				}
			}
		}
		byte[] dist = IceCaveMath.distances(air, sx, sy, sz, IceCaveMath.SHELL_DEPTH);

		SimplexNoise[] n = noises(level.getSeed());
		long seed = level.getSeed();
		BlockState packed = Blocks.PACKED_ICE.defaultBlockState();
		BlockState permafrost = block("immersive_weathering:permafrost", packed);
		BlockState cryosol = block("immersive_weathering:cryosol", permafrost);
		BlockState ice = Blocks.ICE.defaultBlockState(), snow = Blocks.SNOW_BLOCK.defaultBlockState();
		boolean changed = false;

		for (int lx = 0; lx < 16; lx++) {
			for (int lz = 0; lz < 16; lz++) {
				int wx = x0 + lx, wz = z0 + lz;
				int cover = 0, coverKind = IceCaveMath.ICE; // floor cover left to lay going down the column
				for (int wy = Math.min(by1, hi); wy >= Math.max(by0, lo); wy--) {
					int bx = lx + PAD, bz = lz + PAD, byy = wy - by0;
					int i = (byy * sz + bz) * sx + bx;
					int d = dist[i];
					if (d == 0) { cover = 0; continue; }
					if (d > IceCaveMath.SHELL_DEPTH) { cover = 0; continue; }
					if (!lined[(((wy >> 2) - qy0) * 4 + (lz >> 2)) * 4 + (lx >> 2)]) { cover = 0; continue; }
					p.set(wx, wy, wz);
					BlockState old = level.getBlockState(p);
					if (!old.is(LINER)) { cover = 0; continue; }

					int kind = IceCaveMath.lining(d, n[0].getValue(wx * IceCaveMath.EXPOSE_SCALE, wy * IceCaveMath.EXPOSE_SCALE, wz * IceCaveMath.EXPOSE_SCALE));
					boolean floor = byy + 1 < sy && air[i + sx * sz];
					if (floor && kind == IceCaveMath.PACKED_ICE) {
						cover = IceCaveMath.coverDepth(n[1].getValue(wx * IceCaveMath.COVER_SCALE, wz * IceCaveMath.COVER_SCALE, wy * 0.02),
								IceCaveMath.hash(seed, wx, wy, wz));
						coverKind = IceCaveMath.coverKind(n[2].getValue(wx * IceCaveMath.KIND_SCALE, wy * IceCaveMath.KIND_SCALE, wz * IceCaveMath.KIND_SCALE));
					} else if (floor && kind == IceCaveMath.PERMAFROST) {
						int open = (air[i - 1] ? 1 : 0) + (air[i + 1] ? 1 : 0) + (air[i - sx] ? 1 : 0) + (air[i + sx] ? 1 : 0);
						if (IceCaveMath.cryosol(open, n[3].getValue(wx * IceCaveMath.CRYOSOL_SCALE, wy * IceCaveMath.CRYOSOL_SCALE, wz * IceCaveMath.CRYOSOL_SCALE)))
							kind = IceCaveMath.CRYOSOL;
						cover = 0;
					}
					if (cover > 0 && (kind == IceCaveMath.PACKED_ICE || kind == IceCaveMath.PERMAFROST)) {
						kind = coverKind;
						cover--;
					} else if (!floor) {
						cover = 0;
					}

					BlockState put = switch (kind) {
						case IceCaveMath.PACKED_ICE -> packed;
						case IceCaveMath.PERMAFROST -> permafrost;
						case IceCaveMath.ICE -> ice;
						case IceCaveMath.SNOW -> snow;
						case IceCaveMath.CRYOSOL -> cryosol;
						default -> null;
					};
					if (put != null && put != old) {
						level.setBlock(p, put, 2);
						changed = true;
					}
				}
			}
		}
		return changed;
	}
}
