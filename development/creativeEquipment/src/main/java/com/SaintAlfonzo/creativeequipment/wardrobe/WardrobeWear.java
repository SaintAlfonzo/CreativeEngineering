// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.wardrobe;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Wardrobe Curios items that are also worn in an armor slot (temperature #101), so villagers, which have no Curios
 * slots, can wear them: the three aprons and the chiton in the chest slot. The slot hook is
 * mixin/WardrobeApronSlotMixin, the worn look wardrobe/client/WardrobeArmorLayer (Wardrobe's own Curios renderer). The
 * items keep their Curios slots (Wardrobe's data/curios/tags/items/body.json).
 */
public final class WardrobeWear {

	private WardrobeWear() {}

	/** Item id -> armor slot. */
	public static final Map<ResourceLocation, EquipmentSlot> ARMOR_SLOTS = Map.of(
			new ResourceLocation("wardrobe", "leather_apron"), EquipmentSlot.CHEST,
			new ResourceLocation("wardrobe", "fishing_apron"), EquipmentSlot.CHEST,
			new ResourceLocation("wardrobe", "brewing_apron"), EquipmentSlot.CHEST,
			new ResourceLocation("wardrobe", "chiton"), EquipmentSlot.CHEST);

	/** Curios slot the worn renderer is told it is drawing in. */
	public static final String CURIOS_SLOT = "body";

	/** The armor slot of a Wardrobe item, or null (Forge then picks the slot as for any item). */
	@Nullable
	public static EquipmentSlot armorSlot(Item item) {
		ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
		return id == null ? null : ARMOR_SLOTS.get(id);
	}

	@Nullable
	public static EquipmentSlot armorSlot(ItemStack stack) {
		return armorSlot(stack.getItem());
	}
}
