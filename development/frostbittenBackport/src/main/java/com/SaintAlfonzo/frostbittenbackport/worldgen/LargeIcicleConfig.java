// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Settings of {@link LargeIcicleFeature}, the JSON keys of 26.4's {@code minecraft:large_speleothem}: the block the
 * columns are made of, the blocks they may start from, and the shape ranges of 1.19.2's large dripstone.
 */
public record LargeIcicleConfig(BlockState baseBlock, HolderSet<Block> replaceableBlocks, int floorToCeilingSearchRange,
		IntProvider columnRadius, FloatProvider heightScale, float maxColumnRadiusToCaveHeightRatio,
		FloatProvider stalactiteBluntness, FloatProvider stalagmiteBluntness, FloatProvider windSpeed, int minRadiusForWind,
		float minBluntnessForWind) implements FeatureConfiguration {
	public static final Codec<LargeIcicleConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
			BlockState.CODEC.fieldOf("base_block").forGetter(LargeIcicleConfig::baseBlock),
			RegistryCodecs.homogeneousList(Registry.BLOCK_REGISTRY).fieldOf("replaceable_blocks").forGetter(LargeIcicleConfig::replaceableBlocks),
			Codec.intRange(1, 512).optionalFieldOf("floor_to_ceiling_search_range", 30).forGetter(LargeIcicleConfig::floorToCeilingSearchRange),
			IntProvider.codec(1, 16).fieldOf("column_radius").forGetter(LargeIcicleConfig::columnRadius),
			FloatProvider.codec(0.0F, 20.0F).fieldOf("height_scale").forGetter(LargeIcicleConfig::heightScale),
			Codec.floatRange(0.1F, 1.0F).fieldOf("max_column_radius_to_cave_height_ratio").forGetter(LargeIcicleConfig::maxColumnRadiusToCaveHeightRatio),
			FloatProvider.codec(0.1F, 10.0F).fieldOf("stalactite_bluntness").forGetter(LargeIcicleConfig::stalactiteBluntness),
			FloatProvider.codec(0.1F, 10.0F).fieldOf("stalagmite_bluntness").forGetter(LargeIcicleConfig::stalagmiteBluntness),
			FloatProvider.codec(0.0F, 2.0F).fieldOf("wind_speed").forGetter(LargeIcicleConfig::windSpeed),
			Codec.intRange(0, 100).fieldOf("min_radius_for_wind").forGetter(LargeIcicleConfig::minRadiusForWind),
			Codec.floatRange(0.0F, 5.0F).fieldOf("min_bluntness_for_wind").forGetter(LargeIcicleConfig::minBluntnessForWind)
	).apply(i, LargeIcicleConfig::new));
}
