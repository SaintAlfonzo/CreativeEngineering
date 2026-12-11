// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

/**
 * 26.4's crevasse fields (same names and ranges), plus three optional pack fields:
 * {@code fill_to_surface} (water up to just under each column's lid), {@code air_gap} (a flat water level 0 to 3 blocks
 * under the lids, CS-92; wins over fill_to_surface) and {@code thick_spots} (stacked lid layers at the edges of large
 * crevasses, FB-3, FB-4).
 */
public record CrevasseConfig(int maxWidth, int maxLength, int minFootprint, int cursorSurfaceSearchRange, int columnSurfaceSearchRange,
		float twistiness, float tapering, float turnFactor, IntProvider carveDepth, IntProvider fillDepth, BlockStateProvider surfaceBlock,
		BlockStateProvider fillBlock, BlockPredicate carvableBlocks, BlockPredicate acceptableBarrier, boolean fillToSurface,
		Optional<IntProvider> airGap, Optional<ThickSpots> thickSpots) implements FeatureConfiguration {

	public static final Codec<CrevasseConfig> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.intRange(2, 8).fieldOf("max_width").forGetter(CrevasseConfig::maxWidth),
			Codec.intRange(4, 16).fieldOf("max_length").forGetter(CrevasseConfig::maxLength),
			Codec.intRange(1, 32).fieldOf("min_footprint").forGetter(CrevasseConfig::minFootprint),
			ExtraCodecs.POSITIVE_INT.fieldOf("cursor_surface_search_range").forGetter(CrevasseConfig::cursorSurfaceSearchRange),
			ExtraCodecs.POSITIVE_INT.fieldOf("column_surface_search_range").forGetter(CrevasseConfig::columnSurfaceSearchRange),
			Codec.floatRange(0.0F, 16.0F).fieldOf("twistiness").forGetter(CrevasseConfig::twistiness),
			Codec.floatRange(0.0F, 1.0F).fieldOf("tapering").forGetter(CrevasseConfig::tapering),
			Codec.floatRange(0.0F, 1.0F).fieldOf("turn_factor").forGetter(CrevasseConfig::turnFactor),
			IntProvider.POSITIVE_CODEC.fieldOf("carve_depth").forGetter(CrevasseConfig::carveDepth),
			IntProvider.POSITIVE_CODEC.fieldOf("fill_depth").forGetter(CrevasseConfig::fillDepth),
			BlockStateProvider.CODEC.fieldOf("surface_block").forGetter(CrevasseConfig::surfaceBlock),
			BlockStateProvider.CODEC.fieldOf("fill_block").forGetter(CrevasseConfig::fillBlock),
			BlockPredicate.CODEC.fieldOf("carvable_blocks").forGetter(CrevasseConfig::carvableBlocks),
			BlockPredicate.CODEC.fieldOf("acceptable_barrier").forGetter(CrevasseConfig::acceptableBarrier),
			PackFill.MAP_CODEC.forGetter(c -> new PackFill(c.fillToSurface(), c.airGap())),
			ThickSpots.CODEC.optionalFieldOf("thick_spots").forGetter(CrevasseConfig::thickSpots)
	).apply(i, (w, l, f, cs, cols, tw, ta, tu, cd, fd, sb, fb, cb, ab, pf, ts) ->
			new CrevasseConfig(w, l, f, cs, cols, tw, ta, tu, cd, fd, sb, fb, cb, ab, pf.toSurface(), pf.airGap(), ts)));

	/** The pack's fill fields, read inline (same JSON level): RecordCodecBuilder takes at most 16 fields. */
	record PackFill(boolean toSurface, Optional<IntProvider> airGap) {
		static final MapCodec<PackFill> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
				Codec.BOOL.optionalFieldOf("fill_to_surface", false).forGetter(PackFill::toSurface),
				IntProvider.codec(0, 8).optionalFieldOf("air_gap").forGetter(PackFill::airGap)
		).apply(i, PackFill::new));
	}

	/**
	 * Thick lid spots: in a crevasse of at least {@code min_footprint} columns, each edge column (one with a side
	 * outside the crevasse) gets {@code layers} more lid layers under the surface with {@code chance}, made of
	 * {@code lower_block} (the pack: thin ice already cracked, FB-4).
	 */
	public record ThickSpots(int minFootprint, float chance, IntProvider layers, BlockStateProvider lowerBlock) {
		public static final Codec<ThickSpots> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.intRange(1, 512).fieldOf("min_footprint").forGetter(ThickSpots::minFootprint),
				Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(ThickSpots::chance),
				IntProvider.codec(0, 8).optionalFieldOf("layers", ConstantInt.of(1)).forGetter(ThickSpots::layers),
				BlockStateProvider.CODEC.fieldOf("lower_block").forGetter(ThickSpots::lowerBlock)
		).apply(i, ThickSpots::new));
	}
}
