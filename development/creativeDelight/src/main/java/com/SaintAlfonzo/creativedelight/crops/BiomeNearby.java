// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import com.SaintAlfonzo.creativeatmosphere.seasons.NeighborBiomes;
import com.SaintAlfonzo.creativeatmosphere.seasons.SeasonTypes;
import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Placement modifier {@code creativedelight:biome_nearby}, for plants of a river that depend on the land beside it (rivers
 * are one biome everywhere). Passes where the chunk holds both a biome of {@code chunk_with} (a tag, the rivers) and one of
 * {@code biomes} (a tag, the jungles), and the river weather's neighbor search ({@link NeighborBiomes}) gives that
 * spot a land of {@code biomes}: the plants stand where the weather is a jungle's (owner).
 */
public final class BiomeNearby extends PlacementFilter {

	public static final Codec<BiomeNearby> CODEC = RecordCodecBuilder.create(inst -> inst.group(
			TagKey.hashedCodec(Registry.BIOME_REGISTRY).fieldOf("biomes").forGetter(f -> f.biomes),
			TagKey.hashedCodec(Registry.BIOME_REGISTRY).optionalFieldOf("chunk_with", BiomeTags.IS_RIVER).forGetter(f -> f.chunkWith))
			.apply(inst, BiomeNearby::new));

	private static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS =
			DeferredRegister.create(Registry.PLACEMENT_MODIFIER_REGISTRY, CreativeDelight.MOD_ID);
	private static final RegistryObject<PlacementModifierType<BiomeNearby>> TYPE = PLACEMENTS.register("biome_nearby", () -> () -> CODEC);

	/** The other side of a chunk is 21 blocks away at most, so its land is in the rings up to here. */
	private static final int SEARCH = 32;

	private final TagKey<Biome> biomes;
	private final TagKey<Biome> chunkWith;

	private BiomeNearby(TagKey<Biome> biomes, TagKey<Biome> chunkWith) {
		this.biomes = biomes;
		this.chunkWith = chunkWith;
	}

	public static void register(IEventBus modBus) {
		PLACEMENTS.register(modBus);
	}

	@Override
	protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
		WorldGenLevel level = context.getLevel();
		int y = QuartPos.fromBlock(pos.getY());
		// a chunk outside the generating region answers from the biome source, so any distance is safe
		return passes(pos.getX(), pos.getZ(), (x, z) -> level.getNoiseBiome(QuartPos.fromBlock(x), y, QuartPos.fromBlock(z)),
				b -> b.is(chunkWith), b -> b.is(biomes), SeasonTypes::land);
	}

	/** The rule, on any kind of biome. */
	static <T> boolean passes(int x, int z, NeighborBiomes.LandAt<T> biomeAt, Predicate<T> river, Predicate<T> wanted, UnaryOperator<T> land) {
		boolean hasRiver = false, hasWanted = false;
		int cx = x & ~15, cz = z & ~15;
		for (int i = 0; i < 16 && !(hasRiver && hasWanted); i++) {   // biomes are stored per 4 blocks
			T biome = biomeAt.land(cx + (i & 3) * 4, cz + (i >> 2) * 4);
			hasRiver |= river.test(biome);
			hasWanted |= wanted.test(biome);
		}
		if (!hasRiver || !hasWanted) return false;
		T nearest = NeighborBiomes.nearest(x, z, SEARCH, (sx, sz) -> land.apply(biomeAt.land(sx, sz)));
		return nearest != null && wanted.test(nearest);
	}

	@Override
	public PlacementModifierType<?> type() {
		return TYPE.get();
	}
}
