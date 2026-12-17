// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapServer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleRecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Parts of Create 6 on Create 0.5.1 (feature_writeup/create_6.md; mod-integration #218, #219, #220, #223, #224, #225), from Create 6's MIT code
 * (NOTICE-thirdparty-create6.txt). Registered only with Create.
 */
public final class Create6Parts {
	private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, CreativeEngineering.MODID);

	static final RegistryObject<RecipeSerializer<ItemCopyingRecipe>> ITEM_COPYING =
			SERIALIZERS.register("item_copying", () -> new SimpleRecipeSerializer<>(ItemCopyingRecipe::new));

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeEngineering.MODID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeEngineering.MODID);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreativeEngineering.MODID);

	private static final String HATCH_ID = "item_hatch";
	static final RegistryObject<ItemHatchBlock> ITEM_HATCH = BLOCKS.register(HATCH_ID, () -> new ItemHatchBlock(
			BlockBehaviour.Properties.copy(Blocks.GOLD_BLOCK).color(MaterialColor.TERRACOTTA_BLUE).sound(SoundType.NETHERITE_BLOCK).noOcclusion()));
	static final RegistryObject<BlockEntityType<ItemHatchBlockEntity>> ITEM_HATCH_ENTITY = BLOCK_ENTITIES.register(HATCH_ID,
			() -> BlockEntityType.Builder.of(ItemHatchBlockEntity::new, ITEM_HATCH.get()).build(null));

	static {
		ITEMS.register(HATCH_ID, () -> new BlockItem(ITEM_HATCH.get(), new Item.Properties().tab(CreativeModeTab.TAB_DECORATIONS)));
	}

	private Create6Parts() {
	}

	public static void register(IEventBus modBus) {
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Create6Config.SPEC, "creativeengineering-create6.toml");
		SERIALIZERS.register(modBus);
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
		BLOCK_ENTITIES.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, ItemHatchBlock::onRightClickBlock);
		Create6Net.register();
		if (ModList.get().isLoaded("dustrial_decor")) MinecraftForge.EVENT_BUS.register(CardboardStealth.class);
		if (ModList.get().isLoaded("computercraft")) com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts.register();
		MinecraftForge.EVENT_BUS.register(TrainMapServer.class);
		if (FMLEnvironment.dist.isClient()) {
			ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Create6ClientConfig.SPEC, "creativeengineering-create6-client.toml");
			Create6Client.register(modBus);
		}
	}
}
