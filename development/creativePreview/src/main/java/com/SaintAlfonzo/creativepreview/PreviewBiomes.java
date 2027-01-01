// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

import java.util.Arrays;
import java.util.Objects;

/** The biomes of a world file, the same at every height: cave biomes are left out. */
public final class PreviewBiomes extends BiomeSource {
	private final PreviewWorld world;
	private final Holder<Biome>[] biomes;

	private PreviewBiomes(PreviewWorld world, Holder<Biome>[] biomes) {
		super(Arrays.stream(biomes).filter(Objects::nonNull));
		this.world = world;
		this.biomes = biomes;
	}

	@SuppressWarnings("unchecked")
	static PreviewBiomes of(PreviewWorld world, Registry<Biome> registry) {
		Holder<Biome>[] all = new Holder[world.biomes.length];
		boolean[] used = world.used();
		for (int i = 0; i < all.length; i++) {
			if (!used[i]) continue;
			ResourceKey<Biome> key = ResourceKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(world.biomes[i]));
			all[i] = registry.getHolder(key).orElse(null);
			if (all[i] == null) {
				CreativePreview.LOG.warn("world {}: biome {} is not in this instance, plains instead", world.name, world.biomes[i]);
				all[i] = registry.getHolderOrThrow(Biomes.PLAINS);
			}
		}
		return new PreviewBiomes(world, all);
	}

	@Override
	protected Codec<? extends BiomeSource> codec() {
		return Codec.unit(this);      // never written: the generator writes only the name of its world
	}

	@Override
	public Holder<Biome> getNoiseBiome(int x, int y, int z, Climate.Sampler sampler) {
		return biomes[world.biome(x * 4 + 2, z * 4 + 2)];
	}
}
