// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/**
 * Where a mob's clothes go (mob-and-block-tweaks #11): an MCA villager's own clothing slots when MCA and Creative Compat
 * are loaded, else the armor slots. Temperature comes from the clothing slots of such a villager; a worn armor piece
 * stands in for an empty clothing slot (R109, row mob-and-block-tweaks #20). Other clothing bonuses (powder snow walking in leather
 * boots, freeze immune wearables) count in both slots (surface.SnowLayers#warmFeet, surface.SnowFrost#canFreeze).
 */
public final class VillagerOutfit {

	private static Boolean on;

	private VillagerOutfit() {
	}

	/** MCA and Creative Compat are both loaded. */
	public static boolean on() {
		if (on == null) on = ModList.get().isLoaded("mca") && ModList.get().isLoaded("creativecompat");
		return on;
	}

	/** The entity has clothing slots of its own. */
	public static boolean slotted(LivingEntity entity) {
		return !(entity instanceof Player) && on() && CompatClothes.has(entity);
	}

	/** What the mob wears as clothing in that slot. */
	static ItemStack get(LivingEntity mob, EquipmentSlot slot) {
		return slotted(mob) ? CompatClothes.get(mob, slot) : mob.getItemBySlot(slot);
	}

	static void set(Mob mob, EquipmentSlot slot, ItemStack stack) {
		if (slotted(mob)) CompatClothes.set(mob, slot, stack);
		else mob.setItemSlot(slot, stack);
	}

	/** The clothing piece of that slot; empty without clothing slots. */
	public static ItemStack over(LivingEntity entity, EquipmentSlot slot) {
		return slotted(entity) ? CompatClothes.get(entity, slot) : ItemStack.EMPTY;
	}
}
