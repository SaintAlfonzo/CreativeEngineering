// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * What an MCA villager wears in its four armor slots, and where it came from (rows temperature #124, mob-and-block-tweaks
 * #11). Each slot holds one of three kinds:
 * <ul>
 *   <li>armor: a piece moved out of the villager's storage, put back there when armor comes off;</li>
 *   <li>issued: a guard's or archer's piece made from nothing, never dropped or put in storage;</li>
 *   <li>own: anything else, such as the clothes the villager spawned in.</li>
 * </ul>
 * Own clothes are kept aside while armor or an issued piece covers them and come back when it comes off. Until
 * 2026-12-17 MCA copied the best armor out of storage and left it there as well; {@link #convert} turns that worn copy into
 * the real piece once per villager (version 2).
 */
public final class VillagerClothes {

	private static final String KEY = "creativecompat:clothes";
	private static final String ISSUED = "_issued";
	private static final String ARMOR = "_armor";
	private static final String VERSION = "version";
	private static final int CURRENT = 2;
	private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	enum Kind { NONE, OWN, ARMOR, ISSUED }

	private VillagerClothes() {
	}

	/**
	 * MCA's armor task for one slot, with armor on: the best storage piece moves onto the villager when it beats what the
	 * villager wears; a guard's issued piece is used when storage has none.
	 *
	 * @param issue the slot's piece of the villager's MCA equipment set (guards), or null
	 * @param issues the whole set by slot, for the one-time conversion
	 */
	public static void wearBest(LivingEntity villager, SimpleContainer storage, EquipmentSlot slot, @Nullable Item issue,
			Function<EquipmentSlot, Item> issues) {
		CompoundTag all = convert(villager, storage, issues);
		String name = slot.getName();
		ItemStack worn = villager.getItemBySlot(slot);
		Kind kind = kind(all, name, worn);
		int best = bestArmor(storage, slot);
		double wornDefense = kind == Kind.ARMOR ? defense(worn) : -1;
		if (best >= 0 && defense(storage.getItem(best)) > wornDefense) {
			ItemStack piece = storage.removeItem(best, 1);
			takeOffWorn(villager, storage, all, name, worn, kind);
			villager.setItemSlot(slot, piece);
			mark(all, name, ARMOR, piece);
		} else if (best < 0 && issue != null && (kind == Kind.NONE || kind == Kind.OWN
				|| kind == Kind.ISSUED && !worn.is(issue))) {
			if (kind == Kind.OWN) all.put(name, worn.save(new CompoundTag()));
			ItemStack piece = new ItemStack(issue);
			villager.setItemSlot(slot, piece);
			mark(all, name, ISSUED, piece);
		} else if (kind == Kind.ISSUED && issue == null) {
			restore(villager, all, name, slot);
		}
		save(villager, all);
	}

	/** MCA's armor task for one slot, with armor off: real armor goes back to storage (stays on when storage is full). */
	public static void takeOff(LivingEntity villager, SimpleContainer storage, EquipmentSlot slot, Function<EquipmentSlot, Item> issues) {
		CompoundTag all = convert(villager, storage, issues);
		String name = slot.getName();
		ItemStack worn = villager.getItemBySlot(slot);
		Kind kind = kind(all, name, worn);
		if (kind == Kind.ARMOR || kind == Kind.ISSUED) {
			if (takeOffWorn(villager, storage, all, name, worn, kind)) restore(villager, all, name, slot);
		}
		save(villager, all);
	}

	/**
	 * Before MCA empties the slots on death: own clothes, the clothes kept aside under armor and real armor drop once;
	 * issued pieces and copies of storage pieces (storage drops by itself) do not.
	 */
	public static void dropOnDeath(LivingEntity villager, SimpleContainer storage) {
		CompoundTag all = villager.getPersistentData().getCompound(KEY);
		boolean converted = all.getInt(VERSION) >= CURRENT;
		for (EquipmentSlot slot : SLOTS) {
			String name = slot.getName();
			ItemStack worn = villager.getItemBySlot(slot);
			// not converted yet: only own clothes drop; a worn copy drops with storage, and a piece MCA wrote may be issued
			Kind kind = converted ? kind(all, name, worn) : legacyKind(all, name, worn, storage, null);
			if (kind == Kind.OWN || converted && kind == Kind.ARMOR) villager.spawnAtLocation(worn.copy());
			if (all.contains(name, 10)) villager.spawnAtLocation(ItemStack.of(all.getCompound(name)));
		}
		villager.getPersistentData().remove(KEY);
	}

	/** Puts what covers the slot back (armor into storage, issued away); false when storage has no room. */
	private static boolean takeOffWorn(LivingEntity villager, SimpleContainer storage, CompoundTag all, String name,
			ItemStack worn, Kind kind) {
		if (kind == Kind.ARMOR) {
			if (!storage.canAddItem(worn)) return false;
			ItemStack rest = storage.addItem(worn.copy());
			if (!rest.isEmpty()) villager.spawnAtLocation(rest);
		} else if (kind == Kind.OWN) {
			all.put(name, worn.save(new CompoundTag()));
		}
		all.remove(name + ARMOR);
		all.remove(name + ISSUED);
		return true;
	}

	private static void restore(LivingEntity villager, CompoundTag all, String name, EquipmentSlot slot) {
		villager.setItemSlot(slot, all.contains(name, 10) ? ItemStack.of(all.getCompound(name)) : ItemStack.EMPTY);
		all.remove(name);
		all.remove(name + ARMOR);
		all.remove(name + ISSUED);
	}

	/** The one-time move from copied armor (version 1) to moved armor (version 2). */
	private static CompoundTag convert(LivingEntity villager, SimpleContainer storage, Function<EquipmentSlot, Item> issues) {
		CompoundTag all = villager.getPersistentData().getCompound(KEY);
		if (all.getInt(VERSION) >= CURRENT) return all;
		for (EquipmentSlot slot : SLOTS) {
			String name = slot.getName();
			ItemStack worn = villager.getItemBySlot(slot);
			Kind kind = legacyKind(all, name, worn, storage, issues.apply(slot));
			all.remove(name + ISSUED);
			if (kind == Kind.ARMOR) {
				int copy = indexOf(storage, worn);
				if (copy >= 0) storage.removeItem(copy, 1);
				mark(all, name, ARMOR, worn);
			} else if (kind == Kind.ISSUED) {
				mark(all, name, ISSUED, worn);
			}
		}
		all.putInt(VERSION, CURRENT);
		return all;
	}

	/**
	 * Version 1 noted every MCA write as issued. A worn piece that storage also holds was MCA's copy; one MCA wrote that
	 * storage no longer holds is the guard set's (when it matches) or real armor a player took the copy of.
	 */
	private static Kind legacyKind(CompoundTag all, String name, ItemStack worn, SimpleContainer storage, @Nullable Item issue) {
		if (worn.isEmpty()) return Kind.NONE;
		if (indexOf(storage, worn) >= 0) return Kind.ARMOR;
		if (issue != null && worn.is(issue)) return Kind.ISSUED;
		if (all.getString(name + ISSUED).equals(id(worn))) return Kind.ARMOR;
		return Kind.OWN;
	}

	static Kind kind(CompoundTag all, String name, ItemStack worn) {
		if (worn.isEmpty()) return Kind.NONE;
		String id = id(worn);
		if (all.getString(name + ARMOR).equals(id)) return Kind.ARMOR;
		if (all.getString(name + ISSUED).equals(id)) return Kind.ISSUED;
		return Kind.OWN;
	}

	private static void mark(CompoundTag all, String name, String kind, ItemStack piece) {
		all.remove(name + ARMOR);
		all.remove(name + ISSUED);
		all.putString(name + kind, id(piece));
	}

	private static void save(LivingEntity villager, CompoundTag all) {
		villager.getPersistentData().put(KEY, all);
	}

	private static int bestArmor(SimpleContainer storage, EquipmentSlot slot) {
		int best = -1;
		for (int i = 0; i < storage.getContainerSize(); i++) {
			ItemStack s = storage.getItem(i);
			if (s.getItem() instanceof ArmorItem a && a.getSlot() == slot
					&& (best < 0 || a.getDefense() > defense(storage.getItem(best)))) best = i;
		}
		return best;
	}

	private static double defense(ItemStack stack) {
		return stack.getItem() instanceof ArmorItem a ? a.getDefense() : -1;
	}

	private static int indexOf(SimpleContainer storage, ItemStack worn) {
		for (int i = 0; i < storage.getContainerSize(); i++) {
			if (ItemStack.matches(storage.getItem(i), worn)) return i;
		}
		return -1;
	}

	private static String id(ItemStack stack) {
		return String.valueOf(ForgeRegistries.ITEMS.getKey(stack.getItem()));
	}
}
