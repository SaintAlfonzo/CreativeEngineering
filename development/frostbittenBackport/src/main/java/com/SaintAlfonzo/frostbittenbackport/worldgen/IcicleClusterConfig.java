// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * A ceiling icicle cluster (26.4's icicle_cluster numbers; field names follow its speleothem cluster): {@code radius},
 * {@code height} (column length at the center), {@code density} (chance of a column near the center),
 * {@code chance_of_speleothem_at_max_distance_from_center} (its share at the rim),
 * {@code max_distance_from_edge_affecting_chance_of_speleothem}, {@code floor_to_ceiling_search_range}.
 */
public record IcicleClusterConfig(IntProvider radius, IntProvider height, FloatProvider density, float rimChance, int edge, int searchRange)
		implements FeatureConfiguration {
	public static final Codec<IcicleClusterConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
			IntProvider.codec(1, 16).fieldOf("radius").forGetter(IcicleClusterConfig::radius),
			IntProvider.codec(1, 16).fieldOf("height").forGetter(IcicleClusterConfig::height),
			FloatProvider.codec(0.0F, 1.0F).fieldOf("density").forGetter(IcicleClusterConfig::density),
			Codec.floatRange(0.0F, 1.0F).fieldOf("chance_of_speleothem_at_max_distance_from_center").forGetter(IcicleClusterConfig::rimChance),
			Codec.intRange(1, 16).fieldOf("max_distance_from_edge_affecting_chance_of_speleothem").forGetter(IcicleClusterConfig::edge),
			Codec.intRange(1, 64).fieldOf("floor_to_ceiling_search_range").forGetter(IcicleClusterConfig::searchRange)
	).apply(i, IcicleClusterConfig::new));
}
