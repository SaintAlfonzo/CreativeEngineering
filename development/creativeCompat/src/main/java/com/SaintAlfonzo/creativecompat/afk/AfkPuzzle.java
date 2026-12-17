// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.afk;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * One AFK test (row misc-gameplay #11): nine items in a 3 x 3 grid, two to four of one kind. Plain ids and bits, so the
 * rule can be checked without the game ({@code tools/test_afk.sh}). The right bits stay on the server.
 */
public final class AfkPuzzle {

	/** A kind: its name (lang key part) and its item ids. */
	public record Kind(String name, List<String> items) {}

	public static final List<Kind> KINDS = List.of(
			new Kind("boats", List.of("minecraft:oak_boat", "minecraft:spruce_boat", "minecraft:birch_boat", "minecraft:jungle_boat",
					"minecraft:acacia_boat", "minecraft:dark_oak_boat", "minecraft:mangrove_boat", "minecraft:oak_chest_boat",
					"minecraft:birch_chest_boat")),
			new Kind("minecarts", List.of("minecraft:minecart", "minecraft:chest_minecart", "minecraft:furnace_minecart",
					"minecraft:hopper_minecart", "minecraft:tnt_minecart")),
			new Kind("bells", List.of("minecraft:bell")));

	/** Other items, none of any kind. */
	public static final List<String> OTHERS = List.of("minecraft:apple", "minecraft:bread", "minecraft:carrot", "minecraft:stick",
			"minecraft:iron_ingot", "minecraft:gold_ingot", "minecraft:diamond", "minecraft:emerald", "minecraft:book",
			"minecraft:feather", "minecraft:bone", "minecraft:string", "minecraft:compass", "minecraft:clock", "minecraft:bucket",
			"minecraft:shears", "minecraft:flint_and_steel", "minecraft:fishing_rod", "minecraft:wheat", "minecraft:egg",
			"minecraft:sugar", "minecraft:paper", "minecraft:leather", "minecraft:glass_bottle", "minecraft:lantern",
			"minecraft:torch", "minecraft:cake", "minecraft:cookie", "minecraft:pumpkin_pie", "minecraft:saddle");

	public static final int SIZE = 9;

	public final String kind;
	public final List<String> items;
	/** Bit i set: item i is of the kind. */
	public final int answer;

	private AfkPuzzle(String kind, List<String> items, int answer) {
		this.kind = kind;
		this.items = items;
		this.answer = answer;
	}

	public static AfkPuzzle make(Random random) {
		Kind kind = KINDS.get(random.nextInt(KINDS.size()));
		int right = 2 + random.nextInt(3);
		List<Integer> places = new ArrayList<>();
		for (int i = 0; i < SIZE; i++) places.add(i);
		Collections.shuffle(places, random);
		List<String> others = new ArrayList<>(OTHERS);
		Collections.shuffle(others, random);
		String[] grid = new String[SIZE];
		int answer = 0;
		for (int n = 0; n < SIZE; n++) {
			int at = places.get(n);
			if (n < right) {
				grid[at] = kind.items().get(random.nextInt(kind.items().size()));
				answer |= 1 << at;
			} else {
				grid[at] = others.get(n - right);
			}
		}
		return new AfkPuzzle(kind.name(), List.of(grid), answer);
	}

	public boolean right(int bits) {
		return (bits & ((1 << SIZE) - 1)) == answer;
	}
}
