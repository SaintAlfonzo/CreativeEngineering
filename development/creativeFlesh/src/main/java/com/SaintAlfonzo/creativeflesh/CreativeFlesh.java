// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh;

import com.SaintAlfonzo.creativeflesh.conversion.ConversionNet;
import com.SaintAlfonzo.creativeflesh.entrails.Entrails;
import com.SaintAlfonzo.creativeflesh.harvest.Harvesting;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Creative Flesh (feature_writeup/creative_flesh.md, plan_creative_flesh.md): the pack's flesh content. Flesh That Hates
 * and Biomancy are required, untouched jars (R1), patched at runtime only, so no code of theirs is copied here.
 *
 * <p>The gate (A3): while this mod is loaded, Creative Worldgen turns on the Visceral Heap (Nether layout entry, surface
 * rule and biome tags in its {@code packs/biomesoplenty+creativeflesh/}), the flesh recipes, the Heap's Ancient Remains
 * and the flesh walk tiers. Creative Worldgen keeps the Biomes O' Plenty containment without this mod. Java callers check
 * {@link #loaded()}; KubeJS scripts use {@code // requires: creativeflesh} or {@code Platform.isLoaded('creativeflesh')}.
 */
@Mod(CreativeFlesh.MOD_ID)
public class CreativeFlesh {

	public static final String MOD_ID = "creativeflesh";
	public static final Logger LOGGER = LogUtils.getLogger();

	public CreativeFlesh() {
		// Harvesting loot types and modifier (plan_creative_flesh.md section 7, D4).
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		Harvesting.register(modBus);
		// Flesh mob type, Entrails (D5): config, the wall vein feature, Entrails map color.
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CFConfig.SPEC, MOD_ID + "-common.toml");
		Entrails.register(modBus);
		// Conversions in the Heap (D6): the effect and shake packets; the events are @EventBusSubscriber classes.
		ConversionNet.register();
		LOGGER.info("[creativeflesh] loaded: Visceral Heap and flesh content on");
	}

	/** Whether Creative Flesh is loaded (the Heap gate); safe to call from any mod once FML has built its mod list. */
	public static boolean loaded() {
		ModList list = ModList.get();
		return list != null && list.isLoaded(MOD_ID);
	}
}
