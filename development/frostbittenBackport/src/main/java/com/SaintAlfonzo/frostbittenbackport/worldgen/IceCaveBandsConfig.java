// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * Settings of {@link IceCaveBandsFeature}: the 3D gradient noise, the biome whose blocks change (a key, not a holder,
 * so the biome and its feature do not reference each other), the blocks that may change, and the two band blocks
 * (26.4: calcite and packed ice).
 */
public record IceCaveBandsConfig(ResourceKey<NormalNoise.NoiseParameters> noise, ResourceKey<Biome> biome,
		HolderSet<Block> replaceable, BlockState thinBand, BlockState wideBand) implements FeatureConfiguration {
	public static final Codec<IceCaveBandsConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
			ResourceKey.codec(Registry.NOISE_REGISTRY).fieldOf("noise").forGetter(IceCaveBandsConfig::noise),
			ResourceKey.codec(Registry.BIOME_REGISTRY).fieldOf("biome").forGetter(IceCaveBandsConfig::biome),
			RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("replaceable").forGetter(IceCaveBandsConfig::replaceable),
			BlockState.CODEC.fieldOf("thin_band").forGetter(IceCaveBandsConfig::thinBand),
			BlockState.CODEC.fieldOf("wide_band").forGetter(IceCaveBandsConfig::wideBand)
	).apply(i, IceCaveBandsConfig::new));
}
