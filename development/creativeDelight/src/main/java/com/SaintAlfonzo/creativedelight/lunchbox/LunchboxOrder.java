// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.lunchbox;

import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.Locale;

/**
 * Which slot of a lunchbox is eaten next (kitchen #43, items/storage-and-item-loss #16; owner, 2026-12-27). By default the
 * box goes slot by slot: it remembers the slot it fed from last ({@link #TAG_LAST}) and takes the next filled one, back
 * to the first after the last. A button on its screen sets a random slot, or the one that adds the most diversity (what
 * Spice of Life does itself). A box never eaten from or set back to the default has neither tag, so it compares as before.
 */
public enum LunchboxOrder {
	LOOP, RANDOM, BEST;

	/** Stack tag: the order's name in lower case; absent = {@link #LOOP}. */
	public static final String TAG_ORDER = "CELunchboxOrder";
	/** Stack tag: the slot the box fed from last, written in loop order only. */
	public static final String TAG_LAST = "CELunchboxLast";

	private static final LunchboxOrder[] ALL = values();

	public LunchboxOrder next() {
		return ALL[(ordinal() + 1) % ALL.length];
	}

	/** Lang key of the button's label. */
	public String key() {
		return "creativedelight.lunchbox.order." + name().toLowerCase(Locale.ROOT);
	}

	public static LunchboxOrder of(ItemStack box) {
		CompoundTag tag = box.getTag();
		String name = tag == null ? "" : tag.getString(TAG_ORDER);
		for (LunchboxOrder o : ALL) if (o.name().equalsIgnoreCase(name)) return o;
		return LOOP;
	}

	/** The menu button's ids are the ordinals; anything else changes nothing. */
	public static boolean set(ItemStack box, int id) {
		if (id < 0 || id >= ALL.length || !Lunchboxes.isLunchbox(box)) return false;
		if (ALL[id] == LOOP) {
			drop(box, TAG_ORDER);
		} else {
			box.getOrCreateTag().putString(TAG_ORDER, ALL[id].name().toLowerCase(Locale.ROOT));
			drop(box, TAG_LAST);
		}
		return true;
	}

	private static void drop(ItemStack box, String key) {
		CompoundTag tag = box.getTag();
		if (tag == null || !tag.contains(key)) return;
		tag.remove(key);
		if (tag.isEmpty()) box.setTag(null);
	}

	private static boolean filled(IItemHandler food, int slot) {
		ItemStack stack = food.getStackInSlot(slot);
		return !stack.isEmpty() && stack.isEdible();
	}

	/** The next filled slot after {@code last} (-1 = none yet), around the end, {@code last} itself at the end; -1 when empty. */
	public static int after(IItemHandler food, int last) {
		int n = food.getSlots();
		for (int k = 1; k <= n; k++) {
			int slot = Math.floorMod(last + k, n);
			if (filled(food, slot)) return slot;
		}
		return -1;
	}

	/** The slot a box in loop order feeds from next, or -1. */
	public static int nextInLoop(ItemStack box, IItemHandler food) {
		CompoundTag tag = box.getTag();
		return after(food, tag != null && tag.contains(TAG_LAST, 99) ? tag.getInt(TAG_LAST) : -1);
	}

	/**
	 * The slot to eat from now, -1 for none. Loop order writes it down. A random slot is the server's to pick: the client
	 * gets -1, eats nothing itself and takes the box the server sends.
	 */
	public static int eatFrom(ItemStack box, ItemStackHandler food, Player player) {
		switch (of(box)) {
			case RANDOM -> {
				return player.level.isClientSide ? -1 : random(food, player.getRandom().nextInt(Integer.MAX_VALUE));
			}
			case BEST -> {
				return FoodContainerItem.getBestFoodSlot(food, player);
			}
			default -> {
				int slot = nextInLoop(box, food);
				if (slot >= 0) box.getOrCreateTag().putInt(TAG_LAST, slot);
				return slot;
			}
		}
	}

	/** One of the filled slots, each as likely, from a non-negative {@code roll}; -1 when empty. */
	static int random(IItemHandler food, int roll) {
		int count = 0;
		for (int i = 0; i < food.getSlots(); i++) if (filled(food, i)) count++;
		if (count == 0) return -1;
		int pick = roll % count;
		for (int i = 0; i < food.getSlots(); i++) if (filled(food, i) && pick-- == 0) return i;
		return -1;
	}

	/** After a meal: an eaten-up box forgets its slot, so it compares like a new one. */
	public static void afterMeal(ItemStack box, @Nullable IItemHandler food) {
		if (food != null && after(food, -1) < 0) drop(box, TAG_LAST);
	}
}
