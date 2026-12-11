// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen.drift;

import com.SaintAlfonzo.creativeworldgen.CWGConfig;
import com.SaintAlfonzo.creativeworldgen.CreativeWorldgen;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Snow drifts (plan_cold_sweat.md 6.6; rows {@code biomes #18} to {@code #21}): the feature type
 * {@code creativeworldgen:snow_drift}, its data ({@code data/creativeworldgen/worldgen/configured_feature} and
 * {@code placed_feature/snow_drift.json}, biome modifier {@code forge/biome_modifier/snow_drifts.json} on the biome tag
 * {@code #creativeworldgen:snow_drifts/any}, step top_layer_modification) and the tags it reads. Config
 * {@code [worldgen.snow_drifts]} in creativeworldgen-common.toml.
 */
public final class SnowDrifts {
	private SnowDrifts() {}

	static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, CreativeWorldgen.NS);
	public static final RegistryObject<Feature<NoneFeatureConfiguration>> SNOW_DRIFT = FEATURES.register("snow_drift", SnowDriftFeature::new);

	/** Biome groups (6.6.1); {@code any} holds them all and carries the biome modifier. */
	static final TagKey<Biome> OPEN = biomes("snow_drifts/open");
	static final TagKey<Biome> FOREST = biomes("snow_drifts/forest");
	static final TagKey<Biome> MOUNTAIN = biomes("snow_drifts/mountain");
	static final TagKey<Biome> MARSH = biomes("snow_drifts/marsh");

	/** Ground a drift may turn into snow (dirts, snow blocks, powder snow, cryosol, permafrost, ice (CS-97); Worldgen blocktags.js). */
	static final TagKey<Block> GROUND = BlockTags.create(new ResourceLocation(CreativeWorldgen.NS, "snow_drift/ground"));
	/** Soil the support block replaces with cryosol or permafrost (the grass and dirt family). */
	static final TagKey<Block> SOIL = BlockTags.create(new ResourceLocation(CreativeWorldgen.NS, "snow_drift/soil"));
	/** The only structures a drift may overlap (WD-H2): ruins. */
	static final TagKey<Structure> RUINS = TagKey.create(Registry.STRUCTURE_REGISTRY, new ResourceLocation(CreativeWorldgen.NS, "type/ruin"));

	private static TagKey<Biome> biomes(String path) {
		return TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation(CreativeWorldgen.NS, path));
	}

	public static void register(IEventBus modBus) {
		FEATURES.register(modBus);
	}

	/** Config values with the defaults before the file loads. */
	record Cfg(boolean enabled, boolean debugGlass, int snowfield, int forestPatch, int forestBall, int mountainBall,
			int mound, int attempts, double minFit, int spawnSafe, int corpseOneIn, int strayWeight, int bittenWeight,
			int frostWeight, double boots, double chestplate, double iron) {

		static final Cfg DEFAULTS = new Cfg(true, false, 8, 12, 20, 8, 20, 6, 0.6, 128, 10, 1, 1, 1, 0.5, 0.5, 0.25);

		static Cfg get() {
			if (!CWGConfig.SPEC.isLoaded()) return DEFAULTS;
			CWGConfig.SnowDriftsCfg c = CWGConfig.WORLDGEN.snowDrifts;
			return new Cfg(c.enabled.get(), c.debugGlass.get(), c.snowfieldChunks.get(), c.forestPatchChunks.get(),
					c.forestBallChunks.get(), c.mountainBallChunks.get(), c.moundChunks.get(), c.attempts.get(), c.minFit.get(),
					c.spawnSafeRadius.get(), c.corpseOneIn.get(), c.corpseStrayWeight.get(), c.corpseFrostbittenWeight.get(),
					c.corpseFrostbittenFrostWeight.get(), c.corpseBootsChance.get(), c.corpseChestplateChance.get(),
					c.corpseIronShare.get());
		}
	}
}
