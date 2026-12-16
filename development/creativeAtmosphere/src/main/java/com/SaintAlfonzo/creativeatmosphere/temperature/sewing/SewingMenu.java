// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.sewing;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The sewing table, like an anvil (row temperature #56; families doc 3c): armor top left, insulators bottom left, the
 * insulated piece on the right to hover and take (it costs 2 insulators, 4 for a chestplate). An insulated piece put
 * into the empty right slot shows its parts on the left; taking either part splits it (the other part stays), taking
 * the piece back cancels. Nothing is lost except feathers, which come back as feather fluff (CS-113). Slot places
 * match Cold Sweat's sewing_gui texture.
 */
public class SewingMenu extends AbstractContainerMenu {

	private static final ResourceLocation TABLE = new ResourceLocation("cold_sweat", "sewing_table");

	private final ContainerLevelAccess access;
	private final Player player;
	private final Container slots;
	/** The left slots show the parts of the piece on the right (not yet split). */
	private boolean unsewing;
	private boolean busy;

	public SewingMenu(int id, Inventory inv, ContainerLevelAccess access) {
		super(Sewing.MENU.get(), id);
		this.access = access;
		this.player = inv.player;
		this.slots = new SimpleContainer(3) {
			@Override
			public void setChanged() {
				super.setChanged();
				SewingMenu.this.slotsChanged(this);
			}
		};
		addSlot(new Slot(slots, 0, 43, 26) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return !unsewing && Sewing.insulatable(stack);
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public void onTake(Player p, ItemStack stack) {
				split(1);
				super.onTake(p, stack);
			}
		});
		addSlot(new Slot(slots, 1, 43, 53) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return !unsewing && Sewing.kindOfInsulator(stack) != null;
			}

			@Override
			public void onTake(Player p, ItemStack stack) {
				split(0);
				super.onTake(p, stack);
			}
		});
		addSlot(new Slot(slots, 2, 121, 39) {
			@Override
			public boolean mayPlace(ItemStack stack) {
				return !unsewing && slots.getItem(0).isEmpty() && slots.getItem(1).isEmpty()
						&& Sewing.insulation(stack) != null && !Sewing.returned(stack).isEmpty();
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}

			@Override
			public void set(ItemStack stack) {
				boolean placed = !busy && !stack.isEmpty() && slots.getItem(2).isEmpty() && !unsewing
						&& slots.getItem(0).isEmpty() && slots.getItem(1).isEmpty();
				if (placed) unsewing = true;
				super.set(stack);
				if (placed) showParts(stack);
			}

			@Override
			public void onTake(Player p, ItemStack stack) {
				if (unsewing) {
					clearParts();
				} else {
					sewTaken();
				}
				super.onTake(p, stack);
			}
		});
		for (int r = 0; r < 3; r++)
			for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
		for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
	}

	public boolean unsewing() {
		return unsewing;
	}

	@Override
	public void slotsChanged(Container c) {
		super.slotsChanged(c);
		if (busy || unsewing || c != slots) return;
		busy = true;
		try {
			slots.setItem(2, Sewing.sew(slots.getItem(0), slots.getItem(1)));
		} finally {
			busy = false;
		}
	}

	/** An insulated piece went into the right slot: its parts show on the left. */
	private void showParts(ItemStack insulated) {
		busy = true;
		try {
			unsewing = true;
			slots.setItem(0, Sewing.plain(insulated));
			slots.setItem(1, Sewing.returned(insulated));
		} finally {
			busy = false;
		}
		broadcastChanges();
	}

	/** The piece was taken back off the right before splitting: the shown parts go. */
	private void clearParts() {
		busy = true;
		try {
			unsewing = false;
			slots.setItem(0, ItemStack.EMPTY);
			slots.setItem(1, ItemStack.EMPTY);
		} finally {
			busy = false;
		}
	}

	/** A part was taken from the left: in unsewing the piece is split (the other part stays real). */
	private void split(int other) {
		if (!unsewing) return;
		busy = true;
		try {
			unsewing = false;
			slots.setItem(2, ItemStack.EMPTY);
		} finally {
			busy = false;
		}
		slotsChanged(slots);
		sound();
	}

	/** The sewn piece was taken: the armor and the insulators it cost are used up. */
	private void sewTaken() {
		busy = true;
		try {
			ItemStack armor = slots.getItem(0);
			int cost = Sewing.cost(armor);
			slots.setItem(0, ItemStack.EMPTY);
			slots.removeItem(1, cost);
		} finally {
			busy = false;
		}
		slotsChanged(slots);
		sound();
	}

	private void sound() {
		access.execute((level, pos) -> level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 1f, 1f));
	}

	@Override
	public boolean stillValid(Player p) {
		return access.evaluate((level, pos) -> TABLE.equals(ForgeRegistries.BLOCKS.getKey(level.getBlockState(pos).getBlock()))
				&& p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64, true);
	}

	@Override
	public void removed(Player p) {
		super.removed(p);
		access.execute((level, pos) -> {
			if (unsewing) {
				giveBack(p, slots.getItem(2));
			} else {
				giveBack(p, slots.getItem(0));
				giveBack(p, slots.getItem(1));
			}
		});
		busy = true;
		for (int i = 0; i < 3; i++) slots.setItem(i, ItemStack.EMPTY);
		busy = false;
	}

	private static void giveBack(Player p, ItemStack stack) {
		if (stack.isEmpty()) return;
		if (!p.isAlive() || p instanceof net.minecraft.server.level.ServerPlayer sp && sp.hasDisconnected()) p.drop(stack, false);
		else p.getInventory().placeItemBackInInventory(stack);
	}

	@Override
	public ItemStack quickMoveStack(Player p, int index) {
		Slot slot = getSlot(index);
		if (!slot.hasItem()) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack copy = stack.copy();
		if (index < 3) {
			// out of the table: the same as taking it (sews, splits or cancels)
			if (!moveItemStackTo(stack, 3, 39, true)) return ItemStack.EMPTY;
		} else if (!unsewing && Sewing.insulatable(stack) && !getSlot(0).hasItem()) {
			if (!moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
		} else if (!unsewing && Sewing.kindOfInsulator(stack) != null) {
			if (!moveItemStackTo(stack, 1, 2, false)) return ItemStack.EMPTY;
		} else if (getSlot(2).mayPlace(stack)) {
			getSlot(2).set(stack.split(1));
		} else {
			return ItemStack.EMPTY;
		}
		if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
		else slot.setChanged();
		if (stack.getCount() == copy.getCount()) return ItemStack.EMPTY;
		if (index < 3) slot.onTake(p, copy);
		return copy;
	}
}
