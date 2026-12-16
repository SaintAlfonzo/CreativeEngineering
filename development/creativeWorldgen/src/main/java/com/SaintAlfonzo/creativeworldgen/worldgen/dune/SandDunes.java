// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.dune;

import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** Registration of {@link SandDuneFeature} and its biome tag {@code #creativeworldgen:sand_dunes}. */
public final class SandDunes {

	private SandDunes() {}

	static final TagKey<Biome> BIOMES = TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(CreativeWorldgen.NS, "sand_dunes"));
	private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CreativeWorldgen.NS);

	public static void register(IEventBus modBus) {
		FEATURES.register("sand_dune", SandDuneFeature::new);
		FEATURES.register(modBus);
	}
}
