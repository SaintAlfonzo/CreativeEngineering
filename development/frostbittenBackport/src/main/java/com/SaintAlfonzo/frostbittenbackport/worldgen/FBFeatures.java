// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Feature types of the ported 26.4 ice caves (row {@code temperature #32}). Configured and placed features are data. */
public final class FBFeatures {
	private FBFeatures() {}

	public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, FrostbittenBackport.MOD_ID);

	/** 26.4's {@code minecraft:crevasse}, plus the pack's water to the lid and thick spots. */
	public static final RegistryObject<CrevasseFeature> CREVASSE = FEATURES.register("crevasse", () -> new CrevasseFeature(CrevasseConfig.CODEC));
	/** 26.4's icicle cluster ({@code minecraft:speleothem_cluster} with icicles), simplified. */
	public static final RegistryObject<IcicleClusterFeature> ICICLE_CLUSTER = FEATURES.register("icicle_cluster",
			() -> new IcicleClusterFeature(IcicleClusterConfig.CODEC));
	/** 26.4's {@code minecraft:large_speleothem} (large icicles of packed ice), row {@code creative-split #8}. */
	public static final RegistryObject<LargeIcicleFeature> LARGE_SPELEOTHEM = FEATURES.register("large_speleothem",
			() -> new LargeIcicleFeature(LargeIcicleConfig.CODEC));
	/** 26.4's {@code minecraft:sequence}, used by the ice cave ores. */
	public static final RegistryObject<SequenceFeature> SEQUENCE = FEATURES.register("sequence", () -> new SequenceFeature(SequenceConfig.CODEC));
	/** 26.4's ice cave band surface rule, as a feature (CS-154). */
	public static final RegistryObject<IceCaveBandsFeature> ICE_CAVE_BANDS = FEATURES.register("ice_cave_bands",
			() -> new IceCaveBandsFeature(IceCaveBandsConfig.CODEC));
}
