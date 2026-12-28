// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature;

import net.minecraft.world.entity.monster.AbstractSkeleton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Cold skeletons aim worse (row temperature #21, plan_cold_sweat.md 2.8): the inaccuracy argument of the arrow's
 * {@code shoot} ({@code m_6686_}) in {@code AbstractSkeleton#performRangedAttack} ({@code m_6504_}) goes through
 * {@link MobTemperature#aim}. Server side.
 */
@Mixin(value = AbstractSkeleton.class, remap = false)
public abstract class SkeletonAimMixin {

	@ModifyArg(method = "m_6504_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;m_6686_(DDDFF)V"), index = 4, remap = false)
	private float creativeatmosphere$coldAim(float inaccuracy) {
		try {
			return MobTemperature.aim((AbstractSkeleton) (Object) this, inaccuracy);
		} catch (Throwable t) {
			HookFaults.once("SkeletonAimMixin", t);
			return inaccuracy;
		}
	}
}
