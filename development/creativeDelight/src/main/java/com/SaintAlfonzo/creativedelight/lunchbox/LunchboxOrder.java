// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.lunchbox;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.Locale;
import java.util.function.ToDoubleFunction;

/**
 * Which slot of a lunchbox is eaten next (kitchen #43, items/storage-and-item-loss #16). By default the
 * box goes slot by slot: it remembers the slot it fed from last ({@link #TAG_LAST}) and takes the next filled one, back
 * to the first after the last. A button on its screen sets a random slot, or the one that adds the most diversity (what
 * Spice of Life does itself). A box never eaten from or set back to the default has none of the tags, so it compares as
 * before.
 * <p>
 * {@link #next} is the one place that picks the slot: the tooltip names it and the meal feeds from it, on the client and
 * the server alike. The random slot is therefore known before the meal: it follows from a seed on the box
 * ({@link #TAG_SEED}) and the filled slots, and the server rolls a new seed after every meal.
 */
public enum LunchboxOrder {
	LOOP, RANDOM, BEST;

	/** Stack tag: the order's name in lower case; absent = {@link #LOOP}. */
	public static final String TAG_ORDER = "CELunchboxOrder";
	/** Stack tag: the slot the box fed from last, written in loop order only. */
	public static final String TAG_LAST = "CELunchboxLast";

	/** Stack tag: picks the next slot in random order; only the server writes it. A random box without one counts as 0. */
	public static final String TAG_SEED = "CELunchboxSeed";
	/** Diversity gains closer than this are equal, and the first slot wins: both sides add them up in their own order. */
	private static final double SAME = 1.0E-6;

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

	/** The menu button's ids are the ordinals; anything else changes nothing. The server then calls {@link #settle}. */
	public static boolean set(ItemStack box, int id) {
		if (id < 0 || id >= ALL.length || !Lunchboxes.isLunchbox(box)) return false;
		if (ALL[id] != RANDOM) drop(box, TAG_SEED);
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

	/** The filled slot that adds the most diversity, the first of equals, or -1 when empty. */
	static int best(IItemHandler food, ToDoubleFunction<ItemStack> gain) {
		int slot = -1;
		double top = 0;
		for (int i = 0; i < food.getSlots(); i++) {
			if (!filled(food, i)) continue;
			double g = gain.applyAsDouble(food.getStackInSlot(i));
			if (slot >= 0 && g <= top + SAME) continue;
			slot = i;
			top = g;
		}
		return slot;
	}

	/** One of the filled slots, each as likely over all seeds; -1 when empty. */
	static int random(IItemHandler food, int seed) {
		int count = 0;
		for (int i = 0; i < food.getSlots(); i++) if (filled(food, i)) count++;
		if (count == 0) return -1;
		int pick = Math.floorMod(seed, count);
		for (int i = 0; i < food.getSlots(); i++) if (filled(food, i) && pick-- == 0) return i;
		return -1;
	}

	/** The slot the box feeds from next in its order, -1 for none. {@code gain}: the diversity a food adds for the eater. */
	public static int next(ItemStack box, IItemHandler food, ToDoubleFunction<ItemStack> gain) {
		return switch (of(box)) {
			case RANDOM -> random(food, box.getTag() == null ? 0 : box.getTag().getInt(TAG_SEED));
			case BEST -> best(food, gain);
			default -> nextInLoop(box, food);
		};
	}

	/** {@link #next} for a meal: loop order writes the slot down. */
	public static int eatFrom(ItemStack box, IItemHandler food, ToDoubleFunction<ItemStack> gain) {
		int slot = next(box, food, gain);
		if (slot >= 0 && of(box) == LOOP) box.getOrCreateTag().putInt(TAG_LAST, slot);
		return slot;
	}

	/** An emptied box forgets its slot and its seed, so it compares like a new one. */
	private static boolean forgetWhenEmpty(ItemStack box, @Nullable IItemHandler food) {
		if (food == null || after(food, -1) >= 0) return false;
		drop(box, TAG_LAST);
		drop(box, TAG_SEED);
		return true;
	}

	/** After a meal, both sides. The client keeps the old seed until the box comes from the server. */
	public static void afterMeal(ItemStack box, @Nullable IItemHandler food, boolean client, RandomSource random) {
		if (food == null || forgetWhenEmpty(box, food) || client || of(box) != RANDOM) return;
		box.getOrCreateTag().putInt(TAG_SEED, random.nextInt());
	}

	/** Server, after the order button and when the box's screen closes: a random box with food gets a seed if it has none. */
	public static void settle(ItemStack box, @Nullable IItemHandler food, RandomSource random) {
		if (food == null || forgetWhenEmpty(box, food) || of(box) != RANDOM) return;
		if (!box.getOrCreateTag().contains(TAG_SEED)) box.getOrCreateTag().putInt(TAG_SEED, random.nextInt());
	}
}
