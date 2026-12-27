// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** What one dropped item remembers between its checks ({@link LootPiles}); never saved. */
public final class ItemRest {

	/** Implemented by ItemEntity (mixin {@code ItemEntityRestMixin}). */
	public interface Holder {
		ItemRest creativeatmosphere$rest();
	}

	/** One position and the tick it was checked at. */
	static final class Spot {
		private static final int NEVER = Integer.MIN_VALUE / 2;
		int at = NEVER;
		private double x, y, z;

		boolean moved(ItemEntity item) {
			return item.getX() != x || item.getY() != y || item.getZ() != z;
		}

		void set(ItemEntity item) {
			at = item.tickCount;
			x = item.getX();
			y = item.getY();
			z = item.getZ();
		}

		void clear() {
			at = NEVER;
		}
	}

	/** The last stuck check, and whether the item was free. */
	final Spot stuck = new Spot();
	boolean free;
	/** The last look for fluids that found none. */
	final Spot dry = new Spot();
	/** The last look for lava at and under the item that found none. */
	final Spot noLava = new Spot();

	/** The stack the rules below belong to, and the tick they were worked out at. */
	private ItemStack stack;
	private CompoundTag tag;
	private int rulesAt = Spot.NEVER;
	/** Rule bits worked out, and their answers. */
	private int known, answers;

	/** Forgets the rules of another stack or tag, and after the wait. */
	void rules(ItemEntity item, ItemStack now, int wait) {
		if (now == stack && now.getTag() == tag && RestRule.fresh(rulesAt, item.tickCount, item.getId(), wait)) return;
		if (now == stack && now.getTag() == tag && rulesAt == item.tickCount) return;
		stack = now;
		tag = now.getTag();
		rulesAt = item.tickCount;
		known = 0;
	}

	boolean knows(int bit) {
		return (known & bit) != 0;
	}

	boolean answer(int bit) {
		return (answers & bit) != 0;
	}

	boolean learn(int bit, boolean value) {
		known |= bit;
		answers = value ? answers | bit : answers & ~bit;
		return value;
	}
}
