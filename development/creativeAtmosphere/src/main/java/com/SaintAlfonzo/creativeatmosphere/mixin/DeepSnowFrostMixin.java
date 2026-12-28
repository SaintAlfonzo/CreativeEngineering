// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.surface.SnowFrost;

import net.minecraft.world.entity.LivingEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Deep snow frost (row blockrunner #29; plan_cold_sweat.md SN-7 to SN-9): HEAD of {@code LivingEntity#aiStep}
 * ({@code m_8107_}) marks an entity whose feet are under the top of an 8+ layer snow pile as in powder snow for this
 * tick (Entity#baseTick clears the flag each tick), so vanilla's freezing runs; HEAD of {@code LivingEntity#canFreeze}
 * ({@code m_142079_}) asks players for warm clothing by depth instead of vanilla's any one piece. Server side.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class DeepSnowFrostMixin {

	@Inject(method = "m_8107_", at = @At("HEAD"), remap = false)
	private void creativeatmosphere$deepSnowFrost(CallbackInfo ci) {
		try {
			LivingEntity self = (LivingEntity) (Object) this;
			if (SnowFrost.inDeepSnow(self)) self.isInPowderSnow = true;
		} catch (Throwable t) {
			HookFaults.once("DeepSnowFrostMixin", t);
		}
	}

	@Inject(method = "m_142079_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$canFreeze(CallbackInfoReturnable<Boolean> cir) {
		try {
			Boolean r = SnowFrost.canFreeze((LivingEntity) (Object) this);
			if (r != null) cir.setReturnValue(r);
		} catch (Throwable t) {
			HookFaults.once("DeepSnowFrostMixin", t);
		}
	}
}
