// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.CosmeticFit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A cosmetic Curios item used on an armor stand goes to the armor place it is shown in (gameplay/misc #14,
 * compat/CosmeticFit); vanilla takes it for a hand item. Taking it off is vanilla's. Applied only with Curios
 * (CompatMixinPlugin). SRG: m_7111_ = interactAt; its first EquipmentSlot is getEquipmentSlotForItem(held).
 */
@Mixin(value = ArmorStand.class, remap = false)
public abstract class ArmorStandCosmeticMixin {

	@ModifyVariable(method = "m_7111_", at = @At(value = "STORE", ordinal = 0), ordinal = 0, remap = false, require = 1)
	private EquipmentSlot creativecompat$cosmeticPlace(EquipmentSlot slot, Player player, Vec3 at, InteractionHand hand) {
		EquipmentSlot place = CosmeticFit.standSlot((LivingEntity) (Object) this, player.getItemInHand(hand));
		return place == null ? slot : place;
	}
}
