// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.util;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

/**
 * What a piece of gear keeps when a recipe turns it into a better one ({@code gear/tuning #4}): enchantments, name, repair
 * cost, Unbreakable, attribute modifiers, armor trim (Armor Trims' lowercase {@code trim}), Quark's rune glint and a
 * shield's banner. Damage is left out: the new piece is whole (smithing copies the whole tag itself). Used by sequenced
 * assembly (Creative Engineering's {@code SequencedAssemblyRecipeMixin}), PneumaticCraft's armor recipes and
 * {@code NCH.shaped}'s {@code keepNbtFrom}.
 */
public final class GearNbt {

	private static final String BLOCK = "BlockEntityTag", DISPLAY = "display", COLOR = "color";

	private static final List<String> KEYS = List.of("Enchantments", "StoredEnchantments", DISPLAY, "RepairCost", "Unbreakable",
			"AttributeModifiers", "trim", "quark:RuneAttached", "quark:RuneColor", BLOCK);

	private GearNbt() {}

	/** The kept tags of {@code from} (copies), or null when it has none. A block's own contents are never taken. */
	@Nullable
	public static CompoundTag take(ItemStack from) {
		CompoundTag tag = from.getTag();
		if (tag == null) return null;
		boolean block = from.getItem() instanceof BlockItem;
		CompoundTag out = new CompoundTag();
		for (String key : KEYS) {
			if (tag.contains(key) && !(block && key.equals(BLOCK))) out.put(key, tag.get(key).copy());
		}
		return out.isEmpty() ? null : out;
	}

	/** Puts tags taken by {@link #take} on {@code to}. A leather color stays only on an item that can be dyed. */
	public static ItemStack put(@Nullable CompoundTag kept, ItemStack to) {
		if (kept == null || to.isEmpty()) return to;
		for (String key : kept.getAllKeys()) {
			Tag value = kept.get(key).copy();
			if (key.equals(DISPLAY) && value instanceof CompoundTag display && !(to.getItem() instanceof DyeableLeatherItem)) {
				display.remove(COLOR);
				if (display.isEmpty()) continue;
			}
			to.getOrCreateTag().put(key, value);
		}
		return to;
	}

	/** {@code to} with the kept tags of {@code from}. */
	public static ItemStack keep(ItemStack from, ItemStack to) {
		return put(take(from), to);
	}
}
