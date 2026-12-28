// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.robes.RobeNumbers;
import immersive_armors.item.ExtendedArmorMaterial;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Defense, toughness, knockback resistance, durability and enchantability of the Immersive Armors robe and Divine
 * materials (temperature #92; numbers in {@link RobeNumbers.Set}). Durability is read once, when the armor items are
 * built (ArmorItem passes it to its item properties), so it is changed at the material's getter, not after
 * registration. The getters implement ArmorMaterial, so they carry SRG names in the reobfuscated Immersive Armors jar
 * (m_7366_ getDurabilityForSlot, m_6646_ getEnchantmentValue, m_7365_ getDefenseForSlot, m_6651_ getToughness, m_6649_
 * getKnockbackResistance); robes take leather's numbers and Divine iron's (both have no toughness or knockback
 * resistance). This project ships no refmap, hence remap = false.
 */
@Mixin(value = ExtendedArmorMaterial.class, remap = false)
public abstract class ImmersiveArmorMaterialMixin {

	/** Vanilla's per-slot base durability (feet, legs, chest, head), as Immersive Armors' BASE_DURABILITY. */
	private static final int[] creativeequipment$BASE = {13, 15, 16, 11};

	/** Through the vanilla interface, so the build reobfuscates the call (the jar's method is m_6082_). */
	private String creativeequipment$name() {
		return ((ArmorMaterial) (Object) this).getName();
	}

	@Inject(method = "m_7366_", at = @At("HEAD"), cancellable = true)
	private void creativeequipment$durability(EquipmentSlot slot, CallbackInfoReturnable<Integer> cir) {
		RobeNumbers.Set set = RobeNumbers.Set.of(creativeequipment$name());
		if (set != null) cir.setReturnValue(creativeequipment$BASE[slot.getIndex()] * set.durabilityMultiplier);
	}

	@Inject(method = "m_6646_", at = @At("HEAD"), cancellable = true)
	private void creativeequipment$enchantability(CallbackInfoReturnable<Integer> cir) {
		RobeNumbers.Set set = RobeNumbers.Set.of(creativeequipment$name());
		if (set != null) cir.setReturnValue(set.enchantability);
	}

	@Inject(method = "m_7365_", at = @At("HEAD"), cancellable = true)
	private void creativeequipment$defense(EquipmentSlot slot, CallbackInfoReturnable<Integer> cir) {
		RobeNumbers.Set set = RobeNumbers.Set.of(creativeequipment$name());
		if (set != null) cir.setReturnValue(set.defense[slot.getIndex()]);
	}

	@Inject(method = "m_6651_", at = @At("HEAD"), cancellable = true)
	private void creativeequipment$toughness(CallbackInfoReturnable<Float> cir) {
		if (RobeNumbers.Set.of(creativeequipment$name()) != null) cir.setReturnValue(0F);
	}

	@Inject(method = "m_6649_", at = @At("HEAD"), cancellable = true)
	private void creativeequipment$knockback(CallbackInfoReturnable<Float> cir) {
		if (RobeNumbers.Set.of(creativeequipment$name()) != null) cir.setReturnValue(0F);
	}
}
