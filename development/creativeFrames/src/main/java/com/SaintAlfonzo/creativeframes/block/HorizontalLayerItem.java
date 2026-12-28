// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.block;

import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;

/**
 * Places the copycat layer against walls; the layer's own item places it on floors and ceilings (plan CF29, CF30). The block
 * keeps its own item: broken layers drop that one, and the two turn into each other by crafting.
 */
public class HorizontalLayerItem extends BlockItem {

	public HorizontalLayerItem(Block layer, Properties properties) {
		super(layer, properties);
	}

	@Override
	public void registerBlocks(Map<Block, Item> items, Item item) {}

	@Override
	public void removeFromBlockToItemMap(Map<Block, Item> items, Item item) {}

	@Override
	public String getDescriptionId() {
		return getOrCreateDescriptionId();
	}

	@Override
	public void fillItemCategory(CreativeModeTab tab, NonNullList<ItemStack> items) {
		if (allowedIn(tab)) items.add(new ItemStack(this));
	}

	/** The side the layers grow toward, for the item that is being placed. */
	public static Direction growth(BlockPlaceContext context) {
		Direction face = context.getClickedFace();
		if (context.getItemInHand().getItem() instanceof HorizontalLayerItem) {
			return face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite();
		}
		if (face.getAxis().isVertical()) return face;
		return context.getClickLocation().y - context.getClickedPos().getY() > 0.5 ? Direction.DOWN : Direction.UP;
	}
}
