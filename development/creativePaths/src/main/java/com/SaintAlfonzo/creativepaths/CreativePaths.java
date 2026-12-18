// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths;

import com.SaintAlfonzo.creativepaths.client.ClientPaths;
import com.SaintAlfonzo.creativepaths.command.PathsCommand;
import com.SaintAlfonzo.creativepaths.donor.Donor;
import com.SaintAlfonzo.creativepaths.item.ChartingMapItem;
import com.SaintAlfonzo.creativepaths.net.PathsNet;
import com.SaintAlfonzo.creativepaths.world.PathsServer;
import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

/**
 * Creative Paths: the Via Romana 1.1.3 addon (mod-integration #212; design feature_writeup/design_via_romana_addon.md,
 * brief feature_writeup/briefs/misc_2026-12-17.md section 13). Charted paths
 * form one saved network per dimension; signs on it get names, icons and access; a left click on one lists the signs
 * the player discovered, and picking one travels there with 1.1.3's own fade and fatigue. Needs the Via Romana 2.2.3
 * file as art donor (R78): without it the item is registered and nothing else changes.
 */
@Mod(CreativePaths.MOD_ID)
public final class CreativePaths {

	public static final String MOD_ID = "creativepaths";
	public static final Logger LOGGER = LogUtils.getLogger();

	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
	public static final RegistryObject<Item> CHARTING_MAP = ITEMS.register("charting_map",
			() -> new ChartingMapItem(new Item.Properties().tab(CreativeModeTab.TAB_TOOLS).stacksTo(1)));

	public CreativePaths() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, PathsConfig.SPEC);
		ITEMS.register(modBus);
		Donor.start();
		modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(PathsNet::register));
		PathsServer.register();
		MinecraftForge.EVENT_BUS.addListener(PathsCommand::register);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPaths.init(modBus));
	}
}
