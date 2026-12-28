// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.crops;

import java.util.function.IntPredicate;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Registry;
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
 * Placement modifier {@code creativedelight:biome_nearby}: passes where a biome of {@code biomes} (a tag) lies within
 * {@code distance} blocks. For plants of a river that depend on the land beside it: rivers are one biome everywhere.
 */
public final class BiomeNearby extends PlacementFilter {

	public static final Codec<BiomeNearby> CODEC = RecordCodecBuilder.create(inst -> inst.group(
			TagKey.hashedCodec(Registry.BIOME_REGISTRY).fieldOf("biomes").forGetter(f -> f.biomes),
			Codec.intRange(1, 128).fieldOf("distance").forGetter(f -> f.distance)).apply(inst, BiomeNearby::new));

	private static final DeferredRegister<PlacementModifierType<?>> PLACEMENTS =
			DeferredRegister.create(Registry.PLACEMENT_MODIFIER_REGISTRY, CreativeDelight.MOD_ID);
	private static final RegistryObject<PlacementModifierType<BiomeNearby>> TYPE = PLACEMENTS.register("biome_nearby", () -> () -> CODEC);

	/** Biomes are stored per 4 blocks; every second one is enough for anything as wide as a jungle. */
	private static final int STEP = 2;

	private final TagKey<Biome> biomes;
	private final int distance;

	private BiomeNearby(TagKey<Biome> biomes, int distance) {
		this.biomes = biomes;
		this.distance = distance;
	}

	public static void register(IEventBus modBus) {
		PLACEMENTS.register(modBus);
	}

	@Override
	protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
		WorldGenLevel level = context.getLevel();
		int x = QuartPos.fromBlock(pos.getX());
		int y = QuartPos.fromBlock(pos.getY());
		int z = QuartPos.fromBlock(pos.getZ());
		// a chunk outside the generating region answers from the biome source, so any distance is safe
		return anyWithin(QuartPos.fromBlock(distance), (dx, dz) -> level.getNoiseBiome(x + dx, y, z + dz).is(biomes));
	}

	/** A test of an offset. */
	interface At {
		boolean test(int dx, int dz);
	}

	/** Looks at the offsets of a disk, the nearest ring first. */
	static boolean anyWithin(int radius, At at) {
		if (at.test(0, 0)) return true;
		for (int ring = STEP; ring <= radius; ring += STEP) {
			int r = ring;
			IntPredicate sides = i -> at.test(i, -r) || at.test(-i, r) || at.test(r, i) || at.test(-r, -i);
			for (int i = -ring; i < ring; i += STEP) {
				if (i * i + ring * ring <= radius * radius && sides.test(i)) return true;
			}
		}
		return false;
	}

	@Override
	public PlacementModifierType<?> type() {
		return TYPE.get();
	}
}
