// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.CreativeCompat;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Floral Planter, {@code creativecompat:floral_planter} (row potions/enchanting #7, flower_pots.md 3.2.9), in place of
 * Floral Enchantment's large pot: small flowers go inside by the rules of Supplementaries' flower box (3 places), tall
 * flowers and other plants grow on top as real blocks by the rules of its planter. Drawn with Floral Enchantment's own
 * large pot texture, read from that jar. Loaded and registered only with Supplementaries and Floral Enchantment.
 */
public final class FloralPlanter {

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeCompat.NS);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeCompat.NS);
	private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
			DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CreativeCompat.NS);

	public static final RegistryObject<Block> BLOCK = BLOCKS.register("floral_planter",
			() -> new FloralPlanterBlock(BlockBehaviour.Properties.of(Material.STONE, MaterialColor.TERRACOTTA_RED)
					.strength(1.25f, 4.2f).sound(SoundType.STONE).noOcclusion()
					.lightLevel(state -> state.getValue(FloralPlanterBlock.LIGHT_LEVEL))));
	public static final RegistryObject<Item> ITEM = ITEMS.register("floral_planter",
			() -> new BlockItem(BLOCK.get(), new Item.Properties().tab(CreativeModeTab.TAB_DECORATIONS)));
	public static final RegistryObject<BlockEntityType<FloralPlanterBlockEntity>> TYPE =
			BLOCK_ENTITY_TYPES.register("floral_planter", () -> BlockEntityType.Builder.of(FloralPlanterBlockEntity::new,
					BLOCK.get()).build(null));

	private FloralPlanter() {}

	public static void register(IEventBus modEventBus) {
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);
		BLOCK_ENTITY_TYPES.register(modEventBus);
		if (FMLEnvironment.dist.isClient()) {
			modEventBus.addListener(FloralPlanterClient::onBakingCompleted);
			modEventBus.addListener(FloralPlanterClient::onBlockColors);
		}
	}
}
