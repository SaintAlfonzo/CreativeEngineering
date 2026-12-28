// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The pack's one icicle (CS-82, CS-204; row temperature #85, plan_cold_sweat.md 11.17): Frostbitten Backport always
 * registers its sharp icicle and has no icicle selection of its own, so the pack swaps it. A sharp icicle in a player's
 * inventory (from {@code /give}, a pickup or any other way in) becomes Immersive Weathering's icicle within a second,
 * count, damage and other data kept. Stacks elsewhere in the world are rewritten by the swap list merge
 * ({@code data/creativecompat/swaps/sharp_icicle.json}); JEI hides it (kubejs/startup_scripts/removed/removed_items.js).
 * Registered only while both mods are loaded.
 */
public final class SharpIcicleSwap {
	private static final ResourceLocation FROM = new ResourceLocation("frostbittenbackport", "sharp_icicle");
	private static final ResourceLocation TO = new ResourceLocation("immersive_weathering", "icicle");

	private SharpIcicleSwap() {}

	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		Player player = event.player;
		if (event.phase != TickEvent.Phase.END || player.level.isClientSide || player.tickCount % 20 != 0) return;
		Item from = ForgeRegistries.ITEMS.getValue(FROM), to = ForgeRegistries.ITEMS.getValue(TO);
		if (from == null || from == Items.AIR || to == null || to == Items.AIR) return;
		for (NonNullList<ItemStack> part : java.util.List.of(player.getInventory().items, player.getInventory().armor,
				player.getInventory().offhand)) {
			for (int i = 0; i < part.size(); i++) {
				ItemStack stack = part.get(i);
				if (stack.isEmpty() || stack.getItem() != from) continue;
				CompoundTag saved = stack.save(new CompoundTag());
				saved.putString("id", TO.toString());
				ItemStack out = ItemStack.of(saved);
				if (out.isEmpty()) continue;
				out.setCount(stack.getCount());
				part.set(i, out);
			}
		}
	}
}
