// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.worldgen;

import com.SaintAlfonzo.frostbittenbackport.FBConfig;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenBackport;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

/**
 * Places {@code frostbittenbackport:ice_caves} in the overworld without TerraBlender (row {@code creative-split #8},
 * CS-93, CS-155). Before the levels load, when {@code [iceCaves] generate} is on and the overworld uses a multi-noise
 * biome source, that source gets a second parameter list: its own entries plus 26.4's ice caves point (cold, not
 * humid, ocean continentalness, underground depth, high weirdness). A mixin makes the source answer from it; the saved
 * world settings keep the plain source, so a world never needs this jar to load. The biome joins the source's possible
 * biomes before the generator first reads them, so its features have their place in the feature order.
 */
public final class IceCaveBiomes {
	private IceCaveBiomes() {}

	private static final Logger LOG = LogUtils.getLogger();
	public static final ResourceKey<Biome> ICE_CAVES = ResourceKey.create(Registry.BIOME_REGISTRY,
			new ResourceLocation(FrostbittenBackport.MOD_ID, "ice_caves"));

	/** 26.4's ice caves climate point (OverworldBiomeBuilder.addUndergroundBiomes, written out). */
	public static Climate.ParameterPoint point() {
		return Climate.parameters(Climate.Parameter.span(-1.0F, -0.8F), Climate.Parameter.span(-1.0F, 0.7F),
				Climate.Parameter.span(-1.05F, -0.19F), Climate.Parameter.span(-1.0F, 1.0F), Climate.Parameter.span(0.2F, 0.9F),
				Climate.Parameter.span(0.5F, 1.1F), 0.0F);
	}

	/** The duck interface the multi-noise mixin adds. */
	public interface Extended {
		Climate.ParameterList<Holder<Biome>> frostbittenbackport$parameters();

		void frostbittenbackport$extend(Climate.ParameterList<Holder<Biome>> list);
	}

	@SubscribeEvent
	public static void serverAboutToStart(ServerAboutToStartEvent e) {
		if (!FBConfig.ICE_CAVES.get()) return;
		MinecraftServer server = e.getServer();
		LevelStem stem = server.getWorldData().worldGenSettings().dimensions().get(LevelStem.OVERWORLD);
		if (stem == null) return;
		BiomeSource source = stem.generator().getBiomeSource();
		if (!(source instanceof MultiNoiseBiomeSource) || !(source instanceof Extended ext)) {
			LOG.info("Frostbitten Backport: overworld biome source is {}, not multi-noise; no ice caves", source.getClass().getSimpleName());
			return;
		}
		Optional<Holder<Biome>> ice = server.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).getHolder(ICE_CAVES);
		if (ice.isEmpty()) return;
		List<Pair<Climate.ParameterPoint, Holder<Biome>>> values = new ArrayList<>(ext.frostbittenbackport$parameters().values());
		if (values.stream().anyMatch(v -> v.getSecond().is(ICE_CAVES))) return;
		values.add(Pair.of(point(), ice.get()));
		ext.frostbittenbackport$extend(new Climate.ParameterList<>(values));
		source.possibleBiomes().add(ice.get());
		LOG.info("Frostbitten Backport: ice caves added to the overworld ({} biome points)", values.size());
	}
}
