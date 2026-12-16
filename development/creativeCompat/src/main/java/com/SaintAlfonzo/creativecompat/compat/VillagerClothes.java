// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/**
 * A villager's own clothes under MCA's armor. Armor MCA puts on is noted per slot; anything else in an armor slot is the
 * villager's own: an empty write leaves it on, real armor sets it aside, and it comes back when that armor comes off.
 */
public final class VillagerClothes {

	private static final String KEY = "creativecompat:clothes";
	private static final String ISSUED = "_issued";

	private VillagerClothes() {
	}

	/** @param issue the piece of the villager's MCA equipment set for this slot (guards), or null */
	public static void equip(LivingEntity villager, Container inventory, EquipmentSlot slot, ItemStack next, @Nullable Item issue) {
		CompoundTag all = villager.getPersistentData().getCompound(KEY);
		String name = slot.getName();
		ItemStack worn = villager.getItemBySlot(slot);
		boolean own = !worn.isEmpty() && !issued(all, name, worn, inventory, issue);
		if (next.isEmpty()) {
			if (own) return;
			villager.setItemSlot(slot, ItemStack.of(all.getCompound(name)));
			all.remove(name);
			all.remove(name + ISSUED);
		} else {
			if (own) all.put(name, worn.save(new CompoundTag()));
			villager.setItemSlot(slot, next);
			all.putString(name + ISSUED, id(next));
		}
		if (all.isEmpty()) villager.getPersistentData().remove(KEY);
		else villager.getPersistentData().put(KEY, all);
	}

	/** MCA's armor: noted here, or put on before this class existed (an inventory piece or the guard set's). */
	private static boolean issued(CompoundTag all, String name, ItemStack worn, Container inventory, @Nullable Item issue) {
		if (all.contains(name + ISSUED)) return all.getString(name + ISSUED).equals(id(worn));
		if (issue != null && worn.is(issue)) return true;
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			if (inventory.getItem(i) == worn || ItemStack.matches(inventory.getItem(i), worn)) return true;
		}
		return false;
	}

	private static String id(ItemStack stack) {
		return String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}
}
