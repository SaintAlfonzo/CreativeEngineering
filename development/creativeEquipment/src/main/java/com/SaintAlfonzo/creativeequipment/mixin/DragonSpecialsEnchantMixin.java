package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.gear.DragonSpecials;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Enchantability of the dragon bow, crossbow and trident: vanilla's classes return 1. The method is added to the three
 * classes, which do not override it ({@code Item#getEnchantmentValue}, {@code m_6473_}).
 */
@Pseudo
@Mixin(targets = {"net.dragonloot.item.DragonBowItem", "net.dragonloot.item.DragonCrossbowItem",
		"net.dragonloot.item.DragonTridentItem"}, remap = false)
public abstract class DragonSpecialsEnchantMixin {

	public int m_6473_() {
		return DragonSpecials.enchantability(1);
	}
}
