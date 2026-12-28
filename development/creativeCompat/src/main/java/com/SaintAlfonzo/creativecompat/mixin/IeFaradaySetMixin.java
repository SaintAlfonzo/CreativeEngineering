// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Map;

import com.SaintAlfonzo.creativecommon.effect.Shocked;

import blusunrize.immersiveengineering.api.tool.IElectricEquipment;
import blusunrize.immersiveengineering.common.items.FaradaySuitItem;
import blusunrize.immersiveengineering.common.util.IEDamageSources;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The full Faraday set blocks every electric source (plan_shocked_electrified.md R38). Immersive Engineering lets its
 * strong Tesla Coil through and burns the suit; a partial set keeps that.
 */
@Mixin(value = FaradaySuitItem.class, remap = false)
public abstract class IeFaradaySetMixin {

	@Inject(method = "onStrike", at = @At("HEAD"), cancellable = true)
	private void creativecompat$fullSet(ItemStack equipped, EquipmentSlot slot, LivingEntity owner, Map<String, Object> cache,
			DamageSource source, IElectricEquipment.ElectricSource electric, CallbackInfo ci) {
		if (!(source instanceof IEDamageSources.ElectricDamageSource damage) || !Shocked.fullFaraday(owner)) return;
		damage.dmg = 0;
		ci.cancel();
	}
}
