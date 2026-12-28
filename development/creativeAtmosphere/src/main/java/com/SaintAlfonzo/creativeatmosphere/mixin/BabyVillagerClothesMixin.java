// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Villager children wear their clothes but are not drawn with them until they are grown (CA-1, row temperature #119): on
 * the client {@code Mob#getItemBySlot} ({@code m_6844_}) answers empty for a child's armor slots, so no armor, hat or
 * Wardrobe layer draws them. The server keeps reading the real pieces. Client only.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class BabyVillagerClothesMixin {

	@Inject(method = "m_6844_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$childClothes(EquipmentSlot slot, CallbackInfoReturnable<ItemStack> cir) {
		if (slot.getType() != EquipmentSlot.Type.ARMOR) return;
		Mob self = (Mob) (Object) this;
		if (self instanceof AbstractVillager && self.level.isClientSide && self.isBaby()) cir.setReturnValue(ItemStack.EMPTY);
	}
}
