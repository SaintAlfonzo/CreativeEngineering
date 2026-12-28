// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.minecraft;

import com.SaintAlfonzo.creativedelight.food.Flavors;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeItem;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Flavors that change the food itself (eaten fast, edible when full, effect changes) work on every flavored food, not
 * only on skewers (food/seasoning #22: cooked meat takes the skewers' flavors). Gives Item its own copy of Forge's
 * default {@code IForgeItem.getFoodProperties(stack, entity)}, which returned the item's plain food. An item that
 * overrides the method keeps its own answer. {@link Flavors#foodProperties} returns the food unchanged when the stack
 * carries no such flavor.
 */
@Mixin(Item.class)
public abstract class ItemFlavorFoodMixin implements IForgeItem {

	@Override
	@Nullable
	public FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity entity) {
		return Flavors.foodProperties(stack, ((Item) (Object) this).getFoodProperties());
	}
}
