// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.glass;

import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import com.mojang.logging.LogUtils;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.resource.PathPackResources;

/**
 * Glass and heat (plan_cold_sweat.md 3.9, CSD-1 and CSD-2): heat-treated glass (row temperature #35), glass that
 * soots or shatters near lava, fire and magma ({@link GlassHeat}, temperature #34) and the soul fire drawn pointing
 * down (render half of temperature #36). The soul fire models ship as a built-in client pack
 * ({@code resourcepacks/soul_fire_down/} in this jar, required, top position) because a resource pack (SHC Enhanced
 * Fire) replaces {@code minecraft:blockstates/soul_fire.json} and would outrank a copy in the jar's assets.
 */
public final class AtmosphereGlass {

	private static final Logger LOGGER = LogUtils.getLogger();

	private AtmosphereGlass() {}

	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeAtmosphere.MOD_ID);
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeAtmosphere.MOD_ID);

	public static final RegistryObject<Block> HEAT_TREATED_GLASS = BLOCKS.register("heat_treated_glass",
			() -> new HeatTreatedGlassBlock(BlockBehaviour.Properties.copy(Blocks.GLASS)));
	public static final RegistryObject<Item> HEAT_TREATED_GLASS_ITEM = ITEMS.register("heat_treated_glass",
			() -> new BlockItem(HEAT_TREATED_GLASS.get(), new Item.Properties().tab(CreativeModeTab.TAB_BUILDING_BLOCKS)));

	/** The one entry point: registries on the mod bus, glass heat on the Forge bus, the soul fire pack. */
	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		modBus.addListener((AddPackFindersEvent event) -> builtInPack(event, "soul_fire_down", "Soul Fire Down"));
		MinecraftForge.EVENT_BUS.register(GlassHeat.class);
		MinecraftForge.EVENT_BUS.addListener(GlassFrost::onUse); // wax (row temperature #148)
	}

	/** Adds {@code resourcepacks/<dir>/} of this jar as a required client pack above all others (a copy in the jar's assets can lose). */
	public static void builtInPack(AddPackFindersEvent event, String dir, String title) {
		if (event.getPackType() != PackType.CLIENT_RESOURCES) return;
		IModFile file = ModList.get().getModFileById(CreativeAtmosphere.MOD_ID).getFile();
		Path root = file.findResource("resourcepacks", dir);
		if (!Files.isDirectory(root)) {
			LOGGER.warn("Built-in pack resourcepacks/{} is missing from the jar", dir);
			return;
		}
		event.addRepositorySource((consumer, constructor) -> {
			Pack pack = Pack.create(CreativeAtmosphere.MOD_ID + ":" + dir, true,
					() -> new PathPackResources(title, root), constructor, Pack.Position.TOP, PackSource.BUILT_IN);
			if (pack != null) consumer.accept(pack);
		});
	}
}
