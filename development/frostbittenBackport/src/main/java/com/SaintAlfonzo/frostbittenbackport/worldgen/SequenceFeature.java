// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * 26.4's {@code minecraft:sequence} feature (row {@code creative-split #8}): every listed placed feature runs at the same
 * origin, in order. The ice cave ores use it to clear a stone blob out of the packed ice and calcite first, then place
 * the ore inside it. Placed if any member placed.
 */
public class SequenceFeature extends Feature<SequenceConfig> {
	public SequenceFeature(Codec<SequenceConfig> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<SequenceConfig> ctx) {
		boolean any = false;
		for (Holder<PlacedFeature> f : ctx.config().features()) {
			any |= f.value().place(ctx.level(), ctx.chunkGenerator(), ctx.random(), ctx.origin());
		}
		return any;
	}
}
