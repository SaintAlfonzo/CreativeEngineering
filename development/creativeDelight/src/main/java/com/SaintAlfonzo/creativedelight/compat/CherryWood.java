// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat;

import com.SaintAlfonzo.creativedelight.CreativeDelight;
import com.SaintAlfonzo.creativedelight.farm.composter.WoodComposterItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

/**
 * Cherry ladder and bookshelf (plan_wood_kitchen.md R15): Quark's Blossom ones in the colors of Vinery's cherry planks, made
 * on the client (compat/art/WoodArt). They replace Every Compat's two, whose ids load as these (Creative Common
 * swaps/block_cuts.json); states are vanilla's, so a placed ladder keeps its side and its water. Only with both mods.
 * Recipes and tags: {@code kubejs/data/creativedelight/kubejs/vinery/cherry_wood.js}.
 */
public final class CherryWood {

	/** Furnace fuel, as vanilla's ladder and bookshelf. */
	private static final int BURN_TIME = 300;

	private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CreativeDelight.MOD_ID);
	private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, CreativeDelight.MOD_ID);

	private CherryWood() {}

	public static void register(IEventBus modEventBus) {
		if (!Compartments.loaded("vinery") || !Compartments.loaded("quark")) return;
		add("cherry_ladder", () -> new LadderBlock(BlockBehaviour.Properties.copy(Blocks.LADDER)) {}, CreativeModeTab.TAB_DECORATIONS);
		add("cherry_bookshelf", () -> new Bookshelf(BlockBehaviour.Properties.copy(Blocks.BOOKSHELF)), CreativeModeTab.TAB_BUILDING_BLOCKS);
		BLOCKS.register(modEventBus);
		ITEMS.register(modEventBus);
	}

	private static void add(String id, Supplier<Block> make, CreativeModeTab tab) {
		RegistryObject<Block> block = BLOCKS.register(id, make);
		ITEMS.register(id, () -> new WoodComposterItem(block.get(), new Item.Properties().tab(tab), BURN_TIME));
	}

	/** Vanilla names its bookshelf in code for the enchanting table and for fire; the same values here. */
	private static final class Bookshelf extends Block {

		private Bookshelf(Properties props) {
			super(props);
		}

		@Override
		public float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
			return 1;
		}

		@Override
		public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
			return 20;
		}

		@Override
		public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
			return 30;
		}
	}
}
