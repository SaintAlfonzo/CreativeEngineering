// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecommon.effect.SteadyMath;
import com.SaintAlfonzo.creativecommon.effect.SteadyRules;

import net.minecraft.world.entity.LivingEntity;

/**
 * Steady ({@code food-tuning #68}, {@link SteadyRules}): a block's speed factor ({@code getBlockSpeedFactor},
 * {@code m_6041_}: soul sand, honey) counts as at least 1. Players reach this through {@code super}.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class SteadyBlockSpeedMixin {

	@Inject(method = "m_6041_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecommon$steadySpeed(CallbackInfoReturnable<Float> cir) {
		if (cir.getReturnValueF() < 1.0F && SteadyRules.isSteady((LivingEntity) (Object) this)) {
			cir.setReturnValue(SteadyMath.factor(cir.getReturnValueF()));
		}
	}
}
