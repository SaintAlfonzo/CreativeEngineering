// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecommon.effect.SteadyMath;
import com.SaintAlfonzo.creativecommon.effect.SteadyRules;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/**
 * Steady ({@code food-tuning #68}, {@link SteadyRules}): a block's speed factor ({@code getBlockSpeedFactor},
 * {@code m_6041_}: soul sand, honey) counts as at least 1; players reach this through {@code super}. The run speed
 * ({@code getAttributeValue}, {@code m_21133_}, which players, mob AI, the field of view and {@code /attribute} read)
 * leaves out every slowdown but the Slowness effect ({@link SteadyRules#runSpeed}). A jump the jump event weakens
 * ({@code jumpFromGround}, {@code m_6135_}: Sticky, cold) keeps its strength.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class SteadyBlockSpeedMixin {

	@Inject(method = "m_6041_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecommon$steadySpeed(CallbackInfoReturnable<Float> cir) {
		if (cir.getReturnValueF() < 1.0F && SteadyRules.isSteady((LivingEntity) (Object) this)) {
			cir.setReturnValue(SteadyMath.factor(cir.getReturnValueF()));
		}
	}

	/** Upward speed before the jump event while a steady entity jumps, else NaN. */
	@Unique
	private double creativecommon$jump = Double.NaN;

	@Inject(method = "m_6135_", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraftforge/common/ForgeHooks;onLivingJump(Lnet/minecraft/world/entity/LivingEntity;)V"))
	private void creativecommon$beforeJumpEvent(CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		creativecommon$jump = SteadyRules.isSteady(self) ? self.getDeltaMovement().y : Double.NaN;
	}

	@Inject(method = "m_6135_", remap = false, at = @At(value = "INVOKE", remap = false, shift = At.Shift.AFTER,
			target = "Lnet/minecraftforge/common/ForgeHooks;onLivingJump(Lnet/minecraft/world/entity/LivingEntity;)V"))
	private void creativecommon$afterJumpEvent(CallbackInfo ci) {
		double before = creativecommon$jump;
		if (Double.isNaN(before)) return;
		LivingEntity self = (LivingEntity) (Object) this;
		Vec3 v = self.getDeltaMovement();
		double y = SteadyMath.jump(before, v.y);
		if (y != v.y) self.setDeltaMovement(v.x, y, v.z);
	}

	@Inject(method = "m_21133_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecommon$steadyRunSpeed(Attribute attribute, CallbackInfoReturnable<Double> cir) {
		if (attribute != Attributes.MOVEMENT_SPEED) return;
		double value = cir.getReturnValueD();
		double steady = SteadyRules.runSpeed((LivingEntity) (Object) this, value);
		if (steady != value) cir.setReturnValue(steady);
	}
}
