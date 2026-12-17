// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation;

import com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock;
import com.SaintAlfonzo.creativeoxidation.cauldron.CopperCauldronBlock.Content;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Creative Oxidation's own content: the copper cauldron (blocks/new #16). */
public final class OxidationRegistry {
	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeOxidation.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeOxidation.MOD_ID);

	public static final RegistryObject<Block> COPPER_CAULDRON = BLOCKS.register("copper_cauldron", () -> new CopperCauldronBlock(
			BlockBehaviour.Properties.of(Material.METAL, MaterialColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(2.0F)
					.sound(SoundType.COPPER).noOcclusion()
					.lightLevel(state -> CopperCauldronBlock.holds(state, Content.LAVA) ? 15 : 0)));

	static {
		ITEMS.register("copper_cauldron", () -> new BlockItem(COPPER_CAULDRON.get(), new Item.Properties().tab(CreativeModeTab.TAB_BREWING)));
	}

	private OxidationRegistry() {
	}

	static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		ITEMS.register(modBus);
	}
}
