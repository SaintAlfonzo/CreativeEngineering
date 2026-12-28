// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.solapplepie;

import com.SaintAlfonzo.creativedelight.lunchbox.LunchboxSync;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

import javax.annotation.Nullable;

/** Every lunchbox's food goes to the client with the stack ({@link LunchboxSync}). Both methods are Forge's. */
@Mixin(value = FoodContainerItem.class, remap = false)
public abstract class LunchboxSyncMixin extends Item {

	protected LunchboxSyncMixin(Properties properties) {
		super(properties);
	}

	@Nullable
	@Override
	public CompoundTag getShareTag(ItemStack stack) {
		return LunchboxSync.write(stack);
	}

	@Override
	public void readShareTag(ItemStack stack, @Nullable CompoundTag nbt) {
		LunchboxSync.read(stack, nbt);
	}
}
