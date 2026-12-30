// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.lunchbox;

import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

/**
 * The food of a lunchbox on its way to a client. Spice of Life keeps it in an item capability, which no packet carries, so
 * on a dedicated server the client saw an empty box until its screen was open, and the "Next" line had nothing to name.
 * Forge's share tag is what a packet writes and reads for a stack: here a copy of the stack's tag plus the food under
 * {@link #TAG_FOOD}. Reading takes the key out again, so it is never on a stack, and saves, recipes and compares see the
 * tag they always did. A client sends it back only from the creative menu ({@code LunchboxCreativePacketMixin}).
 */
public final class LunchboxSync {
	/** Only ever in a packet. */
	static final String TAG_FOOD = "CELunchboxFood";

	private LunchboxSync() {}

	/** The stack's own tag for an empty box, else a copy with the food in it. */
	@Nullable
	public static CompoundTag write(ItemStack box) {
		CompoundTag tag = box.getTag();
		ItemStackHandler food = FoodContainerItem.getInventory(box);
		if (food == null) return tag;
		boolean any = false;
		for (int i = 0; i < food.getSlots() && !any; i++) any = !food.getStackInSlot(i).isEmpty();
		if (!any) return tag;
		CompoundTag out = tag == null ? new CompoundTag() : tag.copy();
		out.put(TAG_FOOD, food.serializeNBT());
		return out;
	}

	/** Whether the creative menu has to send this stack with {@link #write}: its plain tag lacks the food. */
	public static boolean carries(ItemStack stack) {
		return Lunchboxes.isLunchbox(stack);
	}

	/** Sets the stack's tag, and its food when the packet names any. */
	public static void read(ItemStack box, @Nullable CompoundTag shared) {
		if (shared == null || !shared.contains(TAG_FOOD, Tag.TAG_COMPOUND)) {
			box.setTag(shared);
			return;
		}
		CompoundTag tag = shared.copy();
		CompoundTag content = tag.getCompound(TAG_FOOD);
		tag.remove(TAG_FOOD);
		box.setTag(tag.isEmpty() ? null : tag);
		ItemStackHandler food = FoodContainerItem.getInventory(box);
		if (food == null) return;
		// the box's own size, never the sender's: a client writes these packets too
		content.putInt("Size", food.getSlots());
		food.deserializeNBT(content);
	}
}
