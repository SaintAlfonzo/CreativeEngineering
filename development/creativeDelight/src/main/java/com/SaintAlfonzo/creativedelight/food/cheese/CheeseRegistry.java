// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.food.cheese;

import com.SaintAlfonzo.creativedelight.CreativeDelight;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Chalky Cheese (red_mushroom_cheese) and Cyan Cheese (warped_cheese) (dishes/ingredients #9), sets like Brewin' and Chewin's Flaxen and Scarlet cheese:
 * unripe wheel, wheel and wedge. Only with Brewin' and Chewin', whose Keg makes them. The textures are its art, recolored.
 * On a coaster: assets/creativedelight/brewinandchewin/coaster/.
 * Fluids: kubejs_startup/brewinandchewin/cheese_fluids.js; recipes: creativedelight/kubejs/brewinandchewin/cheeses.js.
 */
public final class CheeseRegistry {

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeDelight.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeDelight.MOD_ID);

	static {
		cheese("red_mushroom_cheese");
		cheese("warped_cheese");
	}

	private CheeseRegistry() {}

	/** Flaxen Cheese's values and stack sizes. */
	private static void cheese(String name) {
		RegistryObject<Item> wedge = ITEMS.register(name + "_wedge", () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_FOOD)
				.food(new FoodProperties.Builder().nutrition(4).saturationMod(1).build())));
		RegistryObject<Block> wheel = BLOCKS.register(name + "_wheel",
				() -> new CheeseWheelBlock(wedge, BlockBehaviour.Properties.copy(Blocks.CAKE)));
		RegistryObject<Block> unripe = BLOCKS.register("unripe_" + name + "_wheel",
				() -> new UnripeCheeseWheelBlock(wheel, BlockBehaviour.Properties.copy(Blocks.CAKE)));
		item(wheel);
		item(unripe);
	}

	private static void item(RegistryObject<Block> block) {
		ITEMS.register(block.getId().getPath(),
				() -> new BlockItem(block.get(), new Item.Properties().stacksTo(16).tab(CreativeModeTab.TAB_FOOD)));
	}

	public static void register(IEventBus modBus) {
		if (!ModList.get().isLoaded("brewinandchewin")) return;
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
	}
}
