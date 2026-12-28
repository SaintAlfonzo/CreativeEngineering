// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.lang.reflect.Method;
import java.util.List;

import com.SaintAlfonzo.creativecompat.Checks;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.common.TierSortingRegistry;

/** Oak doors stand in for the waystones: like them two halves high and asking for no tool. */
public final class WaystoneBreakingTest {

	private WaystoneBreakingTest() {}

	public static void run() throws ReflectiveOperationException {
		// Forge sorts the tool tiers while the game loads
		Method sort = TierSortingRegistry.class.getDeclaredMethod("recalculateItemTiers");
		sort.setAccessible(true);
		sort.invoke(null);
		Checks.eq("the block asks for no tool", Blocks.OAK_DOOR.defaultBlockState().requiresCorrectToolForDrops(), false);
		for (String tag : new String[] {"waystones", "sharestones"}) {
			TagKey<Block> stones = TagKey.create(Registry.BLOCK_REGISTRY, new ResourceLocation("waystones", tag));
			Checks.tags(Blocks.OAK_DOOR, List.of(stones, BlockTags.MINEABLE_WITH_PICKAXE, BlockTags.NEEDS_DIAMOND_TOOL));
			for (DoubleBlockHalf half : DoubleBlockHalf.values()) {
				BlockState state = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF, half);
				String what = tag + " " + half + " ";
				Checks.eq(what + "hand", WaystoneBreaking.tooWeak(ItemStack.EMPTY, state), true);
				for (Item weak : new Item[] {Items.IRON_PICKAXE, Items.GOLDEN_PICKAXE, Items.STONE_PICKAXE, Items.NETHERITE_AXE,
						Items.NETHERITE_SHOVEL, Items.DIAMOND_SWORD, Items.SHEARS, Items.STICK}) {
					Checks.eq(what + weak, WaystoneBreaking.tooWeak(new ItemStack(weak), state), true);
				}
				Checks.eq(what + "diamond", WaystoneBreaking.tooWeak(new ItemStack(Items.DIAMOND_PICKAXE), state), false);
				Checks.eq(what + "netherite", WaystoneBreaking.tooWeak(new ItemStack(Items.NETHERITE_PICKAXE), state), false);
			}
		}
		Checks.tags(Blocks.OAK_DOOR, List.of());
		Checks.eq("other blocks", WaystoneBreaking.tooWeak(ItemStack.EMPTY, Blocks.OAK_DOOR.defaultBlockState()), false);
	}
}
