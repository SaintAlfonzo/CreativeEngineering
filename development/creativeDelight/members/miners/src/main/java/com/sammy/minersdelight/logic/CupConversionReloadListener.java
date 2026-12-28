// SPDX-License-Identifier: GPL-3.0-only
package com.sammy.minersdelight.logic;

import net.minecraft.world.item.Item;

import java.util.HashMap;

/**
 * Upstream's table of soups the Copper Pot serves in cups, read by Create: Central Kitchen's Miner's Cooking Guide each
 * time the guide finds a recipe. The pack has no cups, so it stays empty and the guide shows the recipe's own result;
 * without the class a guide with a valid recipe crashes the game.
 */
public final class CupConversionReloadListener {
	public static final HashMap<Item, Item> BOWL_TO_CUP = new HashMap<>();

	private CupConversionReloadListener() {}
}
