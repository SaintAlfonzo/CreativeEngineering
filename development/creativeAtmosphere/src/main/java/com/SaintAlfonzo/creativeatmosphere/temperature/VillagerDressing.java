// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/**
 * An MCA villager dresses for the weather (mob-and-block-tweaks #11, design_mca_villager_inventory.md section 4; ruling
 * R85): at most every {@link #EVERY} ticks while it is not comfortable, it puts on one better fitting piece, first from its
 * own storage, then from a chest in its home, and puts the old piece into its storage (or back where the new one lay).
 * Cold wants warming clothing, heat cooling clothing (only such pieces are taken; a plain piece or an empty slot is in
 * between, and armor is left to MCA's armor task). In the heat a warming
 * piece also comes off with nothing to replace it. Clothes a player put on stay until they make the villager
 * uncomfortable. Nothing while a player has its inventory open.
 */
final class VillagerDressing {

	static final int EVERY = 200;
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	private VillagerDressing() {
	}

	private static int fit(ItemStack stack, boolean cold) {
		return ClothingRules.villagerFit(Clothing.familyOf(stack), cold);
	}

	/** One change, or none. */
	static void adjust(Mob mob, boolean cold) {
		SimpleContainer storage = CompatClothes.storage(mob);
		if (storage == null || CompatClothes.inUse(mob)) return;
		if (fromContainer(mob, storage, storage, cold)) return;
		for (Container chest : CompatClothes.homeChests(mob)) {
			if (fromContainer(mob, storage, chest, cold)) return;
		}
		if (!cold) takeOffWarming(mob, storage);
	}

	/** What counts in the slot now: the clothing piece, else the armor under it. */
	private static ItemStack counted(Mob mob, EquipmentSlot slot) {
		ItemStack clothing = VillagerOutfit.get(mob, slot);
		return clothing.isEmpty() ? mob.getItemBySlot(slot) : clothing;
	}

	/** The best gain any piece in {@code source} brings in any slot, put on; false when none is better. */
	private static boolean fromContainer(Mob mob, SimpleContainer storage, Container source, boolean cold) {
		int bestGain = 0, bestIndex = -1;
		EquipmentSlot bestSlot = null;
		for (int i = 0; i < source.getContainerSize(); i++) {
			ItemStack stack = source.getItem(i);
			if (stack.isEmpty()) continue;
			EquipmentSlot slot = Mob.getEquipmentSlotForItem(stack);
			// only clothing right for the weather is taken; armor stays for MCA's armor task
			if (slot.getType() != EquipmentSlot.Type.ARMOR || fit(stack, cold) < 2) continue;
			int gain = fit(stack, cold) - fit(counted(mob, slot), cold);
			if (gain <= bestGain || !roomForOld(mob, storage, source, i, slot)) continue;
			bestGain = gain;
			bestIndex = i;
			bestSlot = slot;
		}
		if (bestIndex < 0) return false;
		ItemStack old = VillagerOutfit.get(mob, bestSlot).copy();
		ItemStack piece = source.removeItem(bestIndex, 1);
		if (piece.isEmpty()) return false;
		VillagerOutfit.set(mob, bestSlot, piece);
		source.setChanged();
		if (!old.isEmpty()) putAway(mob, storage, source, bestIndex, old);
		return true;
	}

	/** The piece now worn can go into storage, or into the place the new piece leaves empty. */
	private static boolean roomForOld(Mob mob, SimpleContainer storage, Container source, int index, EquipmentSlot slot) {
		ItemStack old = VillagerOutfit.get(mob, slot);
		return old.isEmpty() || storage.canAddItem(old) || source.getItem(index).getCount() == 1;
	}

	private static void putAway(Mob mob, SimpleContainer storage, Container source, int index, ItemStack old) {
		ItemStack rest = storage.canAddItem(old) ? storage.addItem(old) : old;
		if (rest.isEmpty()) return;
		if (source.getItem(index).isEmpty()) {
			source.setItem(index, rest);
			source.setChanged();
		} else {
			mob.spawnAtLocation(rest);
		}
	}

	/** In the heat: a warming clothing piece comes off into storage when nothing better is at hand. */
	private static void takeOffWarming(Mob mob, SimpleContainer storage) {
		for (EquipmentSlot slot : SLOTS) {
			ItemStack clothing = VillagerOutfit.get(mob, slot);
			if (clothing.isEmpty() || !Clothing.familyOf(clothing).warming() || !storage.canAddItem(clothing)) continue;
			// what would count without it: the armor under it
			if (fit(mob.getItemBySlot(slot), false) <= fit(clothing, false)) continue;
			storage.addItem(clothing.copy());
			VillagerOutfit.set(mob, slot, ItemStack.EMPTY);
			return;
		}
	}
}
