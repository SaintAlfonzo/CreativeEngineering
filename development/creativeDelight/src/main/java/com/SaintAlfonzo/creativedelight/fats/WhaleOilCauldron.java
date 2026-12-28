// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.fats;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers {@code creativedelight:whale_oil_cauldron} ({@link WhaleOilCauldronBlock}, no item). */
public final class WhaleOilCauldron {

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeDelight.MOD_ID);

	public static final RegistryObject<Block> BLOCK = BLOCKS.register("whale_oil_cauldron",
			() -> new WhaleOilCauldronBlock(Block.Properties.copy(Blocks.CAULDRON).strength(2.0F, 3.0F).sound(SoundType.METAL)));

	private WhaleOilCauldron() {}

	public static void register(IEventBus modBus) {
		BLOCKS.register(modBus);
		MinecraftForge.EVENT_BUS.addListener(WhaleOilCauldronBlock::onRightClickBlock);
	}
}
