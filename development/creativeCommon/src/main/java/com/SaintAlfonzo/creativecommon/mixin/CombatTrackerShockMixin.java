// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.ShockDeaths;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.CombatTracker;
import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Deaths a shock is blamed on read so in chat (plan_shocked_electrified.md R107, R108 hook): {@link ShockDeaths}.
 * {@code getDeathMessage} is {@code m_19293_}; server side only, where the shock records live.
 */
@Mixin(value = CombatTracker.class, remap = false)
public abstract class CombatTrackerShockMixin {

	@Inject(method = "m_19293_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockDeath(CallbackInfoReturnable<Component> cir) {
		LivingEntity mob = ((CombatTracker) (Object) this).getMob();
		if (mob == null || mob.level.isClientSide) return;
		Component message = ShockDeaths.message(mob);
		if (message != null) cir.setReturnValue(message);
	}
}
