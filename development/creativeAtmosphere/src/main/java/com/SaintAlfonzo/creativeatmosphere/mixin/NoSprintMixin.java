// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempEffects;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * No sprinting at freezing and burning body temperature (plan_cold_sweat.md 2.6; row temperature #6): HEAD of
 * {@code LivingEntity#setSprinting(boolean)} ({@code m_6858_}) turns a start into a stop while the entity has the
 * freezing or burning level effect. Both sides: the client's sprint key and the server's sprint packet both go
 * through it.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class NoSprintMixin {

	@ModifyVariable(method = "m_6858_", at = @At("HEAD"), argsOnly = true, remap = false)
	private boolean creativeatmosphere$noSprint(boolean sprinting) {
		if (!sprinting) return false;
		try {
			return !TempEffects.noSprint((LivingEntity) (Object) this);
		} catch (Throwable t) {
			HookFaults.once("NoSprintMixin", t);
			return true;
		}
	}
}
