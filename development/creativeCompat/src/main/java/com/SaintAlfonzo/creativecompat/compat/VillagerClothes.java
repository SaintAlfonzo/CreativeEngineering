// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import com.SaintAlfonzo.creativecompat.villagers.VillagerClothesSync;
import forge.net.mca.entity.EquipmentSet;
import forge.net.mca.entity.VillagerEntityMCA;
import forge.net.mca.entity.ZombieVillagerEntityMCA;
import forge.net.mca.server.world.data.villageComponents.VillageGuardsManager;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.ToIntFunction;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * An MCA villager's four clothing slots and what its four armor slots hold (rows temperature #124, mob-and-block-tweaks
 * #11, design_mca_villager_inventory.md). Clothing lives in its own slots, saved on the villager (key
 * {@code creativecompat:clothes}) and sent to the players near it ({@link VillagerClothesSync}); the armor slots hold armor
 * only, of two kinds:
 * <ul>
 *   <li>armor: a piece moved out of the villager's storage, put back there when armor comes off;</li>
 *   <li>issued: a guard's or archer's piece made from nothing, never dropped, taken or put in storage.</li>
 * </ul>
 * Anything else found in an armor slot (own: the clothes an older villager spawned in, or a piece another mod put there)
 * moves to the clothing slot, or to storage when that is taken. Drawn: armor over clothing (client/VillagerClothesRender).
 * Versions of the saved data: 1 copied armor (MCA's own), 2 moved armor with clothes kept aside under it, 3 clothing slots.
 * Only call with MCA loaded.
 */
public final class VillagerClothes {

	private static final String KEY = "creativecompat:clothes";
	private static final String ISSUED = "_issued";
	private static final String ARMOR = "_armor";
	private static final String VERSION = "version";
	private static final int CURRENT = 3;
	/** Head, chest, legs, feet: the clothing slots in this order. */
	public static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Server and client copies, each used on its own thread only. */
	private static final Map<Entity, Worn> SERVER = new WeakHashMap<>(), CLIENT = new WeakHashMap<>();

	/**
	 * The villager's temperature level for the inventory screen: 1 freezing to 7 burning, 0 when unknown. Creative
	 * Atmosphere sets it.
	 */
	public static volatile ToIntFunction<LivingEntity> temperature = e -> 0;

	enum Kind { NONE, OWN, ARMOR, ISSUED }

	private VillagerClothes() {
	}

	/** An MCA villager or zombie villager: the entities with clothing slots. */
	public static boolean has(Entity entity) {
		return entity instanceof VillagerEntityMCA || entity instanceof ZombieVillagerEntityMCA;
	}

	/** The clothing slot of an armor slot: 0 head to 3 feet. */
	public static int index(EquipmentSlot slot) {
		return switch (slot) {
			case HEAD -> 0;
			case CHEST -> 1;
			case LEGS -> 2;
			default -> 3;
		};
	}

	/**
	 * The four clothing slots (head, chest, legs, feet), live: a change is saved and sent. On the server an older
	 * villager's armor slots are sorted out first. Only for entities {@link #has} accepts.
	 */
	public static SimpleContainer clothes(LivingEntity villager) {
		if (!villager.level.isClientSide && villager instanceof VillagerEntityMCA v) ensure(v);
		return worn(villager);
	}

	/** One clothing slot; empty for entities without clothing slots. */
	public static ItemStack clothing(LivingEntity entity, EquipmentSlot slot) {
		return has(entity) ? clothes(entity).getItem(index(slot)) : ItemStack.EMPTY;
	}

	public static void setClothing(LivingEntity entity, EquipmentSlot slot, ItemStack stack) {
		if (has(entity)) clothes(entity).setItem(index(slot), stack);
	}

	/** The villager's storage (27 slots), null for zombies. */
	@Nullable
	public static SimpleContainer storage(LivingEntity entity) {
		return entity instanceof VillagerEntityMCA v ? v.getInventory() : null;
	}

	/** A guard's issued piece: it cannot be taken out of the slot. */
	public static boolean issued(LivingEntity villager, EquipmentSlot slot) {
		return kind(data(villager), slot.getName(), villager.getItemBySlot(slot)) == Kind.ISSUED;
	}

	/** A player put a piece into an armor slot or took it out (the inventory screen): it counts as real armor. */
	public static void putArmor(LivingEntity villager, EquipmentSlot slot, ItemStack stack) {
		CompoundTag all = data(villager);
		villager.setItemSlot(slot, stack);
		if (stack.isEmpty()) unmark(all, slot.getName());
		else mark(all, slot.getName(), ARMOR, stack);
	}

	// ---- MCA's armor task --------------------------------------------------------------------------------------------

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
		if (kind == Kind.OWN) {
			if (!undress(villager, storage, slot)) return;
			worn = ItemStack.EMPTY;
			kind = Kind.NONE;
		}
		int best = bestArmor(storage, slot);
		double wornDefense = kind == Kind.ARMOR ? defense(worn) : -1;
		if (best >= 0 && defense(storage.getItem(best)) > wornDefense) {
			ItemStack piece = storage.removeItem(best, 1);
			if (kind == Kind.ARMOR) {
				ItemStack rest = storage.addItem(worn.copy());
				if (!rest.isEmpty()) villager.spawnAtLocation(rest);
			}
			villager.setItemSlot(slot, piece);
			mark(all, name, ARMOR, piece);
		} else if (best < 0 && issue != null && (kind == Kind.NONE || kind == Kind.ISSUED && !worn.is(issue))) {
			ItemStack piece = new ItemStack(issue);
			villager.setItemSlot(slot, piece);
			mark(all, name, ISSUED, piece);
		} else if (kind == Kind.ISSUED && issue == null) {
			villager.setItemSlot(slot, ItemStack.EMPTY);
			unmark(all, name);
		}
	}

	/** MCA's armor task for one slot, with armor off: real armor goes back to storage (stays on when storage is full). */
	public static void takeOff(LivingEntity villager, SimpleContainer storage, EquipmentSlot slot, Function<EquipmentSlot, Item> issues) {
		CompoundTag all = convert(villager, storage, issues);
		String name = slot.getName();
		ItemStack worn = villager.getItemBySlot(slot);
		switch (kind(all, name, worn)) {
			case ARMOR -> {
				if (!storage.canAddItem(worn)) return;
				ItemStack rest = storage.addItem(worn.copy());
				if (!rest.isEmpty()) villager.spawnAtLocation(rest);
				villager.setItemSlot(slot, ItemStack.EMPTY);
				unmark(all, name);
			}
			case ISSUED -> {
				villager.setItemSlot(slot, ItemStack.EMPTY);
				unmark(all, name);
			}
			case OWN -> undress(villager, storage, slot);
			default -> {
			}
		}
	}

	// ---- death and conversion ----------------------------------------------------------------------------------------

	/**
	 * Before MCA empties the slots on death: clothing, own pieces and real armor drop once; issued pieces and copies of
	 * storage pieces (storage drops by itself) do not.
	 */
	public static void dropOnDeath(LivingEntity villager, SimpleContainer storage) {
		CompoundTag all = data(villager);
		boolean converted = all.getInt(VERSION) >= 2;
		for (EquipmentSlot slot : SLOTS) {
			String name = slot.getName();
			ItemStack worn = villager.getItemBySlot(slot);
			// not converted yet: only own clothes drop; a worn copy drops with storage, and a piece MCA wrote may be issued
			Kind kind = converted ? kind(all, name, worn) : legacyKind(all, name, worn, storage, null);
			if (kind == Kind.OWN || converted && kind == Kind.ARMOR) villager.spawnAtLocation(worn.copy());
		}
		dropClothes(villager, villager::spawnAtLocation);
	}

	/** Hands the clothing to {@code drop} and empties the slots (death of a villager or a zombie villager). */
	public static void dropClothes(LivingEntity entity, Consumer<ItemStack> drop) {
		Worn worn = worn(entity);
		for (int i = 0; i < worn.getContainerSize(); i++) {
			ItemStack stack = worn.getItem(i);
			if (!stack.isEmpty()) drop.accept(stack.copy());
		}
		worn.clearContent();
		entity.getPersistentData().remove(KEY);
		SERVER.remove(entity);
	}

	/**
	 * A villager turning into a zombie: its real armor goes into storage first, which the zombie takes over (the game
	 * would destroy it), or drops when storage is full.
	 */
	public static void beforeInfection(VillagerEntityMCA villager) {
		CompoundTag all = data(villager);
		SimpleContainer storage = villager.getInventory();
		for (EquipmentSlot slot : SLOTS) {
			ItemStack worn = villager.getItemBySlot(slot);
			Kind kind = kind(all, slot.getName(), worn);
			if (kind == Kind.ARMOR) {
				ItemStack rest = storage.addItem(worn.copy());
				if (!rest.isEmpty()) villager.spawnAtLocation(rest);
			}
			if (kind == Kind.ARMOR || kind == Kind.ISSUED) {
				villager.setItemSlot(slot, ItemStack.EMPTY);
				unmark(all, slot.getName());
			}
		}
	}

	/** After a conversion (villager and zombie villager, both ways): the clothing goes along. */
	public static void afterConversion(LivingEntity from, @Nullable Entity to) {
		if (!(to instanceof LivingEntity target) || !has(target)) return;
		Worn source = worn(from);
		Worn dest = worn(target);
		for (int i = 0; i < source.getContainerSize(); i++) dest.setItem(i, source.getItem(i).copy());
		data(target).putInt(VERSION, Math.max(CURRENT, data(from).getInt(VERSION)));
		source.loading = true;
		source.clearContent();
		from.getPersistentData().remove(KEY);
		SERVER.remove(from);
	}

	// ---- the saved data ----------------------------------------------------------------------------------------------

	/** The live tag on the entity (created when missing, so writes to it are kept). */
	private static CompoundTag data(LivingEntity entity) {
		CompoundTag persistent = entity.getPersistentData();
		if (!persistent.contains(KEY, 10)) persistent.put(KEY, new CompoundTag());
		return persistent.getCompound(KEY);
	}

	private static Worn worn(LivingEntity entity) {
		Map<Entity, Worn> map = entity.level.isClientSide ? CLIENT : SERVER;
		return map.computeIfAbsent(entity, e -> new Worn((LivingEntity) e));
	}

	/** The client side of the sync: the four stacks the server sent. */
	public static void apply(LivingEntity entity, java.util.List<ItemStack> stacks) {
		Worn worn = worn(entity);
		worn.loading = true;
		for (int i = 0; i < worn.getContainerSize(); i++) worn.setItem(i, i < stacks.size() ? stacks.get(i) : ItemStack.EMPTY);
		worn.loading = false;
	}

	/** The four clothing slots of one entity: saved in its data, sent on each change (server). */
	private static final class Worn extends SimpleContainer {

		private final WeakReference<LivingEntity> owner;
		boolean loading = true;

		Worn(LivingEntity entity) {
			super(SLOTS.length);
			this.owner = new WeakReference<>(entity);
			if (!entity.level.isClientSide) {
				CompoundTag all = data(entity);
				for (EquipmentSlot slot : SLOTS) {
					if (all.contains(slot.getName(), 10)) setItem(index(slot), ItemStack.of(all.getCompound(slot.getName())));
				}
			}
			loading = false;
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public void setChanged() {
			super.setChanged();
			LivingEntity entity = owner.get();
			if (loading || entity == null || entity.level.isClientSide) return;
			CompoundTag all = data(entity);
			for (EquipmentSlot slot : SLOTS) {
				ItemStack stack = getItem(index(slot));
				if (stack.isEmpty()) all.remove(slot.getName());
				else all.put(slot.getName(), stack.save(new CompoundTag()));
			}
			VillagerClothesSync.changed(entity);
		}
	}

	// ---- conversion of older villagers -------------------------------------------------------------------------------

	private static final java.util.Set<Entity> CONVERTING = java.util.Collections.newSetFromMap(new WeakHashMap<>());

	/** Sorts out an older villager's armor slots outside MCA's armor task (screen, temperature). */
	private static void ensure(VillagerEntityMCA villager) {
		if (data(villager).getInt(VERSION) >= CURRENT || !CONVERTING.add(villager)) return;
		try {
			convert(villager, villager.getInventory(), issues(villager));
		} finally {
			CONVERTING.remove(villager);
		}
	}

	/** The guard set MCA's armor task would use (VillagerTasksMCA), by slot; nothing for other jobs. */
	public static Function<EquipmentSlot, Item> issues(VillagerEntityMCA villager) {
		VillagerProfession job = villager.getProfession();
		String id = String.valueOf(ForgeRegistries.VILLAGER_PROFESSIONS.getKey(job));
		if (!id.equals("mca:guard") && !id.equals("mca:archer")) return slot -> null;
		EquipmentSet set = villager.getResidency().getHomeVillage()
				.map(village -> village.getVillageGuardsManager().getGuardEquipment(job, villager.getDominantHand()))
				.orElse(VillageGuardsManager.getEquipmentFor(villager.getDominantHand(), EquipmentSet.GUARD_0, EquipmentSet.GUARD_0_LEFT));
		return slot -> piece(set, slot);
	}

	@Nullable
	public static Item piece(@Nullable EquipmentSet set, EquipmentSlot slot) {
		if (set == null) return null;
		return switch (slot) {
			case HEAD -> set.getHead();
			case CHEST -> set.getChest();
			case LEGS -> set.getLegs();
			default -> set.getFeet();
		};
	}

	/**
	 * The one-time moves: copied armor (version 1) to moved armor (version 2), then pieces that are neither armor nor
	 * issued out of the armor slots into the clothing slots (version 3).
	 */
	private static CompoundTag convert(LivingEntity villager, SimpleContainer storage, Function<EquipmentSlot, Item> issues) {
		CompoundTag all = data(villager);
		int version = all.getInt(VERSION);
		if (version >= CURRENT) return all;
		if (version < 2) {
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
		}
		all.putInt(VERSION, CURRENT);
		for (EquipmentSlot slot : SLOTS) {
			if (kind(all, slot.getName(), villager.getItemBySlot(slot)) == Kind.OWN) undress(villager, storage, slot);
		}
		return all;
	}

	/** An own piece out of the armor slot: into the clothing slot, else into storage; false when neither has room. */
	private static boolean undress(LivingEntity villager, @Nullable SimpleContainer storage, EquipmentSlot slot) {
		ItemStack worn = villager.getItemBySlot(slot);
		Worn clothes = worn(villager);
		int i = index(slot);
		if (clothes.getItem(i).isEmpty()) {
			clothes.setItem(i, worn.copy());
		} else if (storage != null && storage.canAddItem(worn)) {
			storage.addItem(worn.copy());
		} else {
			return false;
		}
		villager.setItemSlot(slot, ItemStack.EMPTY);
		unmark(data(villager), slot.getName());
		return true;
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
		unmark(all, name);
		all.putString(name + kind, id(piece));
	}

	private static void unmark(CompoundTag all, String name) {
		all.remove(name + ARMOR);
		all.remove(name + ISSUED);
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
