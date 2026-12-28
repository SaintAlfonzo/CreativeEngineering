// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;

import java.util.List;
import java.util.Optional;

/**
 * A floating island whose template pool follows the biome on the ground below it (sky-structures #1,
 * plan_scratchpad_1214.md R31): the first of {@code pools} whose biomes hold it, else {@code start_pool}. One structure
 * id for all of them, so its group slot, meta structure and locate entry stay as they were. One piece, no jigsaws.
 * {@code start_height} is the island's height in the world, not above the ground; high ground below pushes it up
 * ({@link SkyIslands#height}).
 */
public final class SkyIslandStructure extends Structure {

	record BiomePool(HolderSet<Biome> biomes, Holder<StructureTemplatePool> pool) {
		static final Codec<BiomePool> CODEC = RecordCodecBuilder.create(i -> i.group(
				RegistryCodecs.homogeneousList(Registry.BIOME_REGISTRY).fieldOf("biomes").forGetter(BiomePool::biomes),
				StructureTemplatePool.CODEC.fieldOf("pool").forGetter(BiomePool::pool)
		).apply(i, BiomePool::new));
	}

	public static final Codec<SkyIslandStructure> CODEC = RecordCodecBuilder.create(i -> i.group(
			settingsCodec(i),
			StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.startPool),
			BiomePool.CODEC.listOf().fieldOf("pools").forGetter(s -> s.pools),
			HeightProvider.CODEC.fieldOf("start_height").forGetter(s -> s.startHeight)
	).apply(i, SkyIslandStructure::new));

	/** The largest template: 14 blocks wide, 19 tall. It turns around its corner, so it can reach either way. */
	private static final int REACH = 14;
	private static final int SPAN = 19;

	private final Holder<StructureTemplatePool> startPool;
	private final List<BiomePool> pools;
	/** World height of the island's lowest block. */
	private final HeightProvider startHeight;

	SkyIslandStructure(StructureSettings settings, Holder<StructureTemplatePool> startPool, List<BiomePool> pools, HeightProvider startHeight) {
		super(settings);
		this.startPool = startPool;
		this.pools = pools;
		this.startHeight = startHeight;
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int x = context.chunkPos().getMinBlockX();
		int z = context.chunkPos().getMinBlockZ();
		int wanted = startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
		int ground = context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
		Holder<Biome> below = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(ground), QuartPos.fromBlock(z),
				context.randomState().sampler());
		Holder<StructureTemplatePool> pool = startPool;
		for (BiomePool p : pools) {
			if (p.biomes().contains(below)) {
				pool = p.pool();
				break;
			}
		}
		int highest = Math.max(ground, context.chunkGenerator().getSeaLevel());
		for (int dx = -REACH; dx <= REACH; dx += REACH) {
			for (int dz = -REACH; dz <= REACH; dz += REACH) {
				if (dx == 0 && dz == 0) continue;
				highest = Math.max(highest, context.chunkGenerator().getFirstFreeHeight(x + dx, z + dz, Heightmap.Types.WORLD_SURFACE_WG,
						context.heightAccessor(), context.randomState()));
			}
		}
		int y = SkyIslands.height(wanted, highest, SPAN, context.heightAccessor().getMaxBuildHeight());
		if (y == SkyIslands.NO_ROOM) return Optional.empty();
		// a start piece is set one block below the height given: its ground level (StructurePoolElement.getGroundLevelDelta) is 1
		return JigsawPlacement.addPieces(context, pool, Optional.empty(), 1, new BlockPos(x, y + 1, z), false, Optional.empty(), 80);
	}

	@Override
	public StructureType<?> type() {
		return MetaStructure.SKY_ISLAND_TYPE.get();
	}
}
