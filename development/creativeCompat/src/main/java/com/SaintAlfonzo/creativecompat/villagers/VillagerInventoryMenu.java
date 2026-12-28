// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.villagers;

import com.SaintAlfonzo.creativecompat.compat.VillagerAccess;
import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import com.mojang.datafixers.util.Pair;
import forge.net.mca.entity.VillagerEntityMCA;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/**
 * An MCA villager's inventory screen (mob-and-block-tweaks #11, design_mca_villager_inventory.md section 4): 27 storage
 * slots, 4 armor slots, 4 clothing slots, its temperature level and its armor setting. Every take and put asks
 * {@link VillagerAccess} again; the screen closes beyond reach, on death, or when the player loses the villager's trust.
 * A guard's issued armor stays where it is. Hands are not slots: MCA fills them from storage (the same stack) or with a
 * guard's weapon made from nothing, and empties them when the danger is over; the villager in the screen shows them.
 */
public class VillagerInventoryMenu extends AbstractContainerMenu {

	public static final int STORAGE = 27, ARMOR = 27, CLOTHES = 31, PLAYER = 35;
	/**
	 * Slot positions in the screen (VillagerInventoryScreen draws the same). WORN_X leaves room for the "Armor" and
	 * "Clothes" labels and their plaques. Title, "Armor", "Clothes" and the temperature level stand 18 px apart (y 6, 24,
	 * 42, 60), each row's slots centered on its label; STORAGE_Y leaves room for the level and the armor button.
	 */
	public static final int WORN_X = 52, ARMOR_Y = 20, CLOTHES_Y = 38, STORAGE_Y = 94, PLAYER_Y = STORAGE_Y + 67;
	/** Data: 0 the temperature level (1 freezing to 7 burning, 0 unknown), 1 the armor setting (1 always). */
	public static final int TEMPERATURE = 0, ARMOR_ALWAYS = 1;
	/** Menu button: switch the armor setting. */
	public static final int SWITCH_ARMOR = 0;

	private static final ResourceLocation[] EMPTY_ICONS = {InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
			InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS};

	@Nullable
	private final LivingEntity villager;
	private final ContainerData data;
	private final Player viewer;

	/** Server: the villager's own containers. */
	VillagerInventoryMenu(int id, Inventory inventory, VillagerEntityMCA villager) {
		this(id, inventory, villager, villager.getInventory(), new ArmorView(villager), VillagerClothes.clothes(villager),
				serverData(villager));
	}

	/** Client: plain containers the server fills; the villager only for the picture. */
	static VillagerInventoryMenu client(int id, Inventory inventory, FriendlyByteBuf buf) {
		Entity entity = inventory.player.level.getEntity(buf.readVarInt());
		return new VillagerInventoryMenu(id, inventory, entity instanceof LivingEntity l ? l : null, new SimpleContainer(STORAGE),
				new SimpleContainer(4), new SimpleContainer(4), new SimpleContainerData(2));
	}

	private VillagerInventoryMenu(int id, Inventory inventory, @Nullable LivingEntity villager, Container storage, Container armor,
			Container clothes, ContainerData data) {
		super(VillagerInventoryMenus.TYPE.get(), id);
		this.villager = villager;
		this.data = data;
		this.viewer = inventory.player;
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) addSlot(new Guarded(storage, col + row * 9, 8 + col * 18, STORAGE_Y + row * 18));
		}
		for (int i = 0; i < 4; i++) addSlot(new Worn(armor, i, WORN_X + i * 18, ARMOR_Y, true));
		for (int i = 0; i < 4; i++) addSlot(new Worn(clothes, i, WORN_X + i * 18, CLOTHES_Y, false));
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, PLAYER_Y + row * 18));
		}
		for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, PLAYER_Y + 58));
		addDataSlots(data);
	}

	private static ContainerData serverData(VillagerEntityMCA villager) {
		return new ContainerData() {
			@Override
			public int get(int index) {
				return index == TEMPERATURE ? VillagerClothes.temperature.applyAsInt(villager)
						: villager.getVillagerBrain().getArmorWear() ? 1 : 0;
			}

			@Override
			public void set(int index, int value) {
			}

			@Override
			public int getCount() {
				return 2;
			}
		};
	}

	@Nullable
	public LivingEntity villager() {
		return villager;
	}

	public int temperature() {
		return data.get(TEMPERATURE);
	}

	public boolean armorAlways() {
		return data.get(ARMOR_ALWAYS) == 1;
	}

	/** Whether this menu shows that villager (one menu per villager at a time). */
	public boolean shows(Entity entity) {
		return villager == entity;
	}

	/** Server: the player may still use the villager's things; the client asks nothing. */
	boolean mayUse(Player player) {
		if (!(player instanceof ServerPlayer sp)) return true;
		return villager instanceof VillagerEntityMCA v && v.isAlive() && !v.isRemoved() && VillagerAccess.mayRun(v, sp, "inventory");
	}

	@Override
	public boolean stillValid(Player player) {
		return villager == null || mayUse(player);
	}

	@Override
	public boolean clickMenuButton(Player player, int id) {
		if (id != SWITCH_ARMOR || !(villager instanceof VillagerEntityMCA v) || !(player instanceof ServerPlayer sp)
				|| !VillagerAccess.mayRun(v, sp, "armor")) return false;
		v.getVillagerBrain().setArmorWear(!v.getVillagerBrain().getArmorWear());
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		Slot slot = slots.get(index);
		if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack before = stack.copy();
		if (index < PLAYER) {
			if (!moveItemStackTo(stack, PLAYER, PLAYER + 36, true)) return ItemStack.EMPTY;
		} else {
			boolean moved = false;
			for (int i = ARMOR; i < PLAYER && !moved; i++) {
				Slot worn = slots.get(i);
				if (!worn.hasItem() && worn.mayPlace(stack)) moved = moveItemStackTo(stack, i, i + 1, false);
			}
			if (!moved && !moveItemStackTo(stack, 0, STORAGE, false)) return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
		else slot.setChanged();
		if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
		slot.onTake(player, stack);
		return before;
	}

	/** A storage slot: only while the player may use it. */
	private final class Guarded extends Slot {

		Guarded(Container container, int index, int x, int y) {
			super(container, index, x, y);
		}

		@Override
		public boolean mayPickup(Player player) {
			return mayUse(player);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return mayUse(viewer);
		}
	}

	/** An armor or clothing slot: one piece that fits the slot; armor takes armor items only; issued armor stays. */
	private final class Worn extends Slot {

		private final EquipmentSlot slot;
		private final boolean armor;

		Worn(Container container, int index, int x, int y, boolean armor) {
			super(container, index, x, y);
			this.slot = VillagerClothes.SLOTS[index];
			this.armor = armor;
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			if (Mob.getEquipmentSlotForItem(stack) != slot || armor && !(stack.getItem() instanceof ArmorItem)) return false;
			if (armor && villager != null && !villager.level.isClientSide && VillagerClothes.issued(villager, slot)) return false;
			return mayUse(viewer);
		}

		@Override
		public boolean mayPickup(Player player) {
			if (armor && villager != null && !villager.level.isClientSide && VillagerClothes.issued(villager, slot)) return false;
			return mayUse(player);
		}

		/** No empty-slot icon on a clothes slot whose armor piece stands in: the screen draws that piece dimmed (R109). */
		@Override
		public Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
			if (!armor && !standIn(getContainerSlot()).isEmpty()) return null;
			return Pair.of(InventoryMenu.BLOCK_ATLAS, EMPTY_ICONS[getContainerSlot()]);
		}
	}

	/**
	 * The armor piece that stands in for the empty clothes slot {@code index} (head, chest, legs, feet): it counts for
	 * temperature there and is drawn dimmed in it (owner ruling R109, row mob-and-block-tweaks #20). Empty when the
	 * clothes slot holds clothing or no armor is worn. It is never an item of the clothes slot: shift-click and placing
	 * go on as for an empty slot.
	 */
	public ItemStack standIn(int index) {
		if (index < 0 || index >= 4 || slots.size() <= CLOTHES + index || slots.get(CLOTHES + index).hasItem()) return ItemStack.EMPTY;
		return slots.get(ARMOR + index).getItem();
	}

	/** Server: the villager's armor slots as a container; what a player puts in counts as real armor. */
	private static final class ArmorView implements Container {

		private final LivingEntity villager;

		ArmorView(LivingEntity villager) {
			this.villager = villager;
		}

		@Override
		public int getContainerSize() {
			return 4;
		}

		@Override
		public boolean isEmpty() {
			for (EquipmentSlot slot : VillagerClothes.SLOTS) if (!villager.getItemBySlot(slot).isEmpty()) return false;
			return true;
		}

		@Override
		public ItemStack getItem(int index) {
			return villager.getItemBySlot(VillagerClothes.SLOTS[index]);
		}

		@Override
		public ItemStack removeItem(int index, int count) {
			ItemStack worn = getItem(index);
			if (worn.isEmpty() || count <= 0) return ItemStack.EMPTY;
			ItemStack taken = worn.split(count);
			setItem(index, worn.isEmpty() ? ItemStack.EMPTY : worn);
			return taken;
		}

		@Override
		public ItemStack removeItemNoUpdate(int index) {
			ItemStack worn = getItem(index);
			setItem(index, ItemStack.EMPTY);
			return worn;
		}

		@Override
		public void setItem(int index, ItemStack stack) {
			VillagerClothes.putArmor(villager, VillagerClothes.SLOTS[index], stack);
		}

		@Override
		public int getMaxStackSize() {
			return 1;
		}

		@Override
		public void setChanged() {
		}

		@Override
		public boolean stillValid(Player player) {
			return true;
		}

		@Override
		public void clearContent() {
		}
	}
}
