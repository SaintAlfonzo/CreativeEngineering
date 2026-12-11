// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** Settings of {@link SequenceFeature}: placed features (ids or inline) run in order at one origin. */
public record SequenceConfig(List<Holder<PlacedFeature>> features) implements FeatureConfiguration {
	public static final Codec<SequenceConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
			PlacedFeature.CODEC.listOf().fieldOf("features").forGetter(SequenceConfig::features)
	).apply(i, SequenceConfig::new));
}
