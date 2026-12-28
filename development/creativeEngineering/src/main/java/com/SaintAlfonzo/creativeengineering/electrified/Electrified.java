// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import java.util.function.Supplier;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Electrified metal rows, pylons and insulated blocks (TODO electrified-blocks #1, #3, #4), on Immersive Engineering's connectors.
 * Registered only with Immersive Engineering.
 */
public final class Electrified {

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeEngineering.MODID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeEngineering.MODID);

	private Electrified() {}

	public static void register(IEventBus modBus) {
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ElectrifiedConfig.SPEC, "creativeengineering-electrified.toml");
		String[] tiers = {"lv", "mv", "hv"};
		for (int i = 0; i < tiers.length; i++) {
			int tier = i + 1;
			var block = BLOCKS.register("pylon_" + tiers[i], () -> new PylonBlock(tier,
					BlockBehaviour.Properties.of(Material.METAL).strength(3, 15).requiresCorrectToolForDrops().sound(SoundType.METAL)));
			ITEMS.register("pylon_" + tiers[i], () -> new BlockItem(block.get(), new Item.Properties().tab(CreativeModeTab.TAB_REDSTONE)));
		}
		insulated("block", () -> new Block(metal()));
		insulated("fence", () -> new FenceBlock(metal()));
		insulated("bars", () -> new IronBarsBlock(metal().noOcclusion()) {});
		insulated("door", () -> new DoorBlock(metal().noOcclusion()) {});
		insulated("trapdoor", () -> new TrapDoorBlock(metal().noOcclusion()) {});
		insulated("fence_gate", () -> new FenceGateBlock(metal()));
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		RowSync.register();
		MinecraftForge.EVENT_BUS.register(Rows.class);
		MinecraftForge.EVENT_BUS.register(RowSync.class);
		// player lines touching live rows, pylons and wires (electrified-blocks #8, R100)
		com.SaintAlfonzo.creativecommon.effect.LineShocks.addSource(new RowLines());
		if (FMLEnvironment.dist.isClient()) EmbedClient.register(modBus);
	}

	private static BlockBehaviour.Properties metal() {
		return BlockBehaviour.Properties.of(Material.METAL).strength(5, 6).requiresCorrectToolForDrops().sound(SoundType.METAL);
	}

	private static void insulated(String shape, Supplier<Block> factory) {
		var block = BLOCKS.register("insulated_" + shape, factory);
		Item.Properties properties = new Item.Properties().tab(CreativeModeTab.TAB_BUILDING_BLOCKS);
		ITEMS.register("insulated_" + shape, () -> shape.equals("door")
				? new DoubleHighBlockItem(block.get(), properties) : new BlockItem(block.get(), properties));
	}
}
