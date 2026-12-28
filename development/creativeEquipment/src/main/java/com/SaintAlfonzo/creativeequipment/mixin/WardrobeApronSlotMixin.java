// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.wardrobe.WardrobeWear;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Wardrobe's aprons and chiton go in the chest armor slot as well as the Curios body slot (temperature #101): the items
 * override Forge's IForgeItem#getEquipmentSlot, which Mob.getEquipmentSlotForItem reads, so the armor slot accepts
 * them, shift-click moves them there and mobs equip them as chest armor. They stay ICurioItems. The worn look is
 * wardrobe/client/WardrobeArmorLayer.
 */
@Mixin(targets = {
		"net.mcreator.warbrode.item.LeatherApronItem",
		"net.mcreator.warbrode.item.FishingApronItem",
		"net.mcreator.warbrode.item.BrewingApronItem",
		"net.mcreator.warbrode.item.ChitonItem"
}, remap = false)
public abstract class WardrobeApronSlotMixin extends Item {

	private WardrobeApronSlotMixin(Properties properties) {
		super(properties);
	}

	@Override
	public EquipmentSlot getEquipmentSlot(ItemStack stack) {
		return WardrobeWear.armorSlot(stack);
	}
}
