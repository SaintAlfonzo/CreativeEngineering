// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.backpackskin;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/**
 * What a placed storage pot backpack shows inside: one item per filled slot, the first slot filled at the bottom, as
 * Vinery's own pot does. The server keeps the order and sends the items; the client only draws them
 * ({@link SkinContentsRenderer}). Feature doc: feature_writeup/backpack_skins.md.
 */
public final class SkinContents {

	/** Key in the block entity tag. */
	public static final String KEY = "CESkinContents";

	/** Items shown at most: a higher pile would stand out over the pot's rim. */
	public static final int MAX_LAYERS = 54;

	/** One shown item. {@code seed} fixes where in the pot it lies; {@code stack} is empty until the slot was read. */
	public record Layer(int slot, int seed, ItemStack stack) {}

	/** On the backpack block entity (mixin/BackpackSkinContentsMixin). */
	public interface Holder {
		SkinContents creativeequipment$skinContents();
	}

	private final List<Layer> layers = new ArrayList<>();
	private int nextSeed;

	public List<Layer> layers() {
		return layers;
	}

	/** Server: reads the slots. True when what the pot shows changed. */
	public boolean update(IItemHandler slots) {
		boolean changed = false;
		boolean[] shown = new boolean[slots.getSlots()];
		for (int i = layers.size() - 1; i >= 0; i--) {
			Layer layer = layers.get(i);
			ItemStack now = layer.slot() < shown.length ? slots.getStackInSlot(layer.slot()) : ItemStack.EMPTY;
			if (now.isEmpty()) {
				layers.remove(i);
				changed = true;
				continue;
			}
			shown[layer.slot()] = true;
			if (!looksSame(layer.stack(), now)) {
				layers.set(i, new Layer(layer.slot(), layer.seed(), look(now)));
				changed = true;
			}
		}
		for (int slot = 0; slot < shown.length && layers.size() < MAX_LAYERS; slot++) {
			if (shown[slot]) continue;
			ItemStack now = slots.getStackInSlot(slot);
			if (now.isEmpty()) continue;
			layers.add(new Layer(slot, nextSeed++, look(now)));
			changed = true;
		}
		return changed;
	}

	/** Wear does not change what is drawn; other data can (potion colors, banner patterns). */
	private static boolean looksSame(ItemStack shown, ItemStack now) {
		if (shown.getItem() != now.getItem()) return false;
		return now.isDamageableItem() || ItemStack.tagMatches(shown, look(now));
	}

	/** One item of the stack without the contents of a container, which would be sent again on every change. */
	private static ItemStack look(ItemStack stack) {
		ItemStack one = stack.copy();
		one.setCount(1);
		CompoundTag block = one.getTagElement("BlockEntityTag");
		if (block != null && block.contains("Items")) {
			block.remove("Items");
			if (block.isEmpty()) one.removeTagKey("BlockEntityTag");
		}
		return one;
	}

	/** @param items with the items (for the client), or only their order (for the world save) */
	public CompoundTag write(boolean items) {
		ListTag list = new ListTag();
		for (Layer layer : layers) {
			CompoundTag entry = new CompoundTag();
			entry.putInt("Slot", layer.slot());
			entry.putInt("Seed", layer.seed());
			if (items) entry.put("Item", layer.stack().save(new CompoundTag()));
			list.add(entry);
		}
		CompoundTag tag = new CompoundTag();
		tag.put("Layers", list);
		return tag;
	}

	public void read(CompoundTag tag) {
		layers.clear();
		nextSeed = 0;
		ListTag list = tag.getList("Layers", 10);
		for (int i = 0; i < list.size() && i < MAX_LAYERS; i++) {
			CompoundTag entry = list.getCompound(i);
			int seed = entry.getInt("Seed");
			layers.add(new Layer(entry.getInt("Slot"), seed, ItemStack.of(entry.getCompound("Item"))));
			nextSeed = Math.max(nextSeed, seed + 1);
		}
	}
}
