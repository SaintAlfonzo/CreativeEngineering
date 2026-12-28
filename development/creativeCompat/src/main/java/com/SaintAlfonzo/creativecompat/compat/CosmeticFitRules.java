// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.Collection;

/**
 * Which armor place a cosmetic Curios item is shown in, from its Curios slot types (creative-compat-publish #55). Plain
 * Java, checked by tools/test_cosmetic_fit.sh. Places are armor indices: 0 feet, 1 legs, 2 chest, 3 head.
 */
public final class CosmeticFitRules {

	public static final int FEET = 0, LEGS = 1, CHEST = 2, HEAD = 3;

	private CosmeticFitRules() {
	}

	/** Whether an item of these Curios types is shown in armor place {@code index}. */
	public static boolean fits(Collection<String> types, int index) {
		for (String type : types) {
			switch (type) {
				case "head", "eyes", "mouth" -> {
					if (index == HEAD) return true;
				}
				case "body", "back", "necklace", "hands" -> {
					if (index == CHEST) return true;
				}
				case "belt" -> {
					if (index == LEGS) return true;
				}
				case "feet" -> {
					if (index == FEET) return true;
				}
				// the type that fits every Curios slot: Botania's bows, ties and tails
				case "curio" -> {
					if (index == HEAD || index == CHEST) return true;
				}
				default -> {
				}
			}
		}
		return false;
	}

	/**
	 * The place on an armor stand: the topmost one that fits and is free, else the topmost that fits (the stand swaps),
	 * -1 for none. {@code taken} is indexed like the places.
	 */
	public static int place(Collection<String> types, boolean[] taken) {
		int first = -1;
		for (int index = HEAD; index >= FEET; index--) {
			if (!fits(types, index)) continue;
			if (!taken[index]) return index;
			if (first < 0) first = index;
		}
		return first;
	}
}
