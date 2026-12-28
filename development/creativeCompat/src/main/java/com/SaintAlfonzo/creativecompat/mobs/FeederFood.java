// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mobs;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What fills the hummingbird feeder of Alex's Mobs ({@code mixin.AmHummingbirdFeederMixin}): every sweetener a drink
 * takes, honey bottles included, not only sugar. Creative Delight fills the tag; without it sugar and honey count.
 */
public final class FeederFood {

	private static final TagKey<Item> SWEETENERS =
			TagKey.create(Registry.ITEM_REGISTRY, new ResourceLocation("creativedelight", "sweeteners/drink"));
	/** The feeder's {@code contents}: 0 empty, 1 water, 2 sugar, 3 both. */
	private static final int SUGAR = 2;

	private FeederFood() {}

	/** The new contents after a sweetener, or -1 when the feeder has one already or the item is none. */
	public static int fill(int contents, ItemStack stack) {
		return (contents & SUGAR) == 0 && isSweetener(stack) ? contents | SUGAR : -1;
	}

	public static boolean isSweetener(ItemStack stack) {
		return stack.is(Items.SUGAR) || stack.is(Items.HONEY_BOTTLE) || stack.is(SWEETENERS);
	}

	/** Takes one item; its bottle goes back to the player, or to the ground with a full inventory. */
	public static void take(Player player, ItemStack stack) {
		if (player.getAbilities().instabuild) return;
		ItemStack bottle = stack.is(Items.POTION) ? new ItemStack(Items.GLASS_BOTTLE)
				: stack.hasCraftingRemainingItem() ? stack.getCraftingRemainingItem().copy() : ItemStack.EMPTY;
		stack.shrink(1);
		if (!bottle.isEmpty() && !player.getInventory().add(bottle)) player.drop(bottle, false);
	}
}
