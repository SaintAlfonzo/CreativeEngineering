// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.compat;

import com.jkvin114.displaydelight.block.AbstractItemBlock;
import com.jkvin114.displaydelight.block.AbstractStackablePlatedFoodBlock;
import com.jkvin114.displaydelight.block.SmallPlatedFoodBlock;
import com.jkvin114.displaydelight.init.BlockAssociations;
import com.jkvin114.displaydelight.init.DisplayBlocks;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Display Delight side of the crouch-click pickup ({@code food.PlacedFoodPickup}, placeable_food.md 3.x). Loaded only
 * when Display Delight is: the pickup class names no Display Delight class.
 */
public final class DisplayDelightPickup {

	/** What a pickup gives and what the block becomes. */
	public record Take(ItemStack stack, BlockState after) {}

	private DisplayDelightPickup() {}

	/** A Display Delight placed food (dish, drink, plated or small plated); not the empty plates. */
	public static boolean isPlacedFood(Block block) {
		return block instanceof AbstractItemBlock;
	}

	/**
	 * The whole placed food: every item on a plate (the plate stays, as Display Delight's own sneak take-all leaves
	 * it), a dish or drink as its food. A block whose food is not linked falls back to its block item; null when
	 * there is nothing to give.
	 */
	public static Take take(BlockState state) {
		Block block = state.getBlock();
		if (block instanceof AbstractStackablePlatedFoodBlock plated) {
			Item item = BlockAssociations.getPlatedItemFor(plated);
			if (item == null || item == Items.AIR) return null;
			BlockState after = plated.hasPlate(state) ? DisplayBlocks.PLATE.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
			return new Take(new ItemStack(item, plated.getStacks(state)), after);
		}
		if (block instanceof SmallPlatedFoodBlock small) {
			Item item = BlockAssociations.getSmallPlatedItemFor(small);
			if (item == null || item == Items.AIR) return null;
			BlockState after = small.hasPlate(state) ? DisplayBlocks.SMALL_PLATE.get().defaultBlockState() : Blocks.AIR.defaultBlockState();
			return new Take(new ItemStack(item, 1), after);
		}
		Item item = BlockAssociations.getItemFor(block);
		if (item == null || item == Items.AIR) item = block.asItem();
		if (item == Items.AIR) return null;
		return new Take(new ItemStack(item, 1), Blocks.AIR.defaultBlockState());
	}
}
