// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowPileMotion;
import com.SaintAlfonzo.creativeatmosphere.surface.IceLandings;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Deep snow (plan_cold_sweat.md 6.2, ruling SN-H4; {@code blockrunner #26}): HEAD of
 * {@code LivingEntity#causeFallDamage} ({@code m_142535_}) shrinks the fall distance by the depth sunk under the pile's
 * top ({@code surface.SnowPileMotion#fallDistance}); none from 1 block. Players reach it through
 * {@code Player#causeFallDamage}'s super call. SRG name, {@code remap = false}.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class SnowFallDamageMixin {

	/** Landing in snow on a buried icicle or ice crystal (rows temperature #138, #139). */
	@Inject(method = "m_142535_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$buriedIce(float distance, float factor, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		try {
			if (IceLandings.inSnow((LivingEntity) (Object) this, distance, source)) cir.setReturnValue(true);
		} catch (Throwable t) {
			HookFaults.once("SnowFallDamageMixin#ice", t);
		}
	}

	@ModifyVariable(method = "m_142535_", at = @At("HEAD"), ordinal = 0, argsOnly = true, remap = false)
	private float creativeatmosphere$snowSink(float distance) {
		try {
			return SnowPileMotion.fallDistance((LivingEntity) (Object) this, distance);
		} catch (Throwable t) {
			HookFaults.once("SnowFallDamageMixin", t);
			return distance;
		}
	}
}
