// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecommon.effect.SteadyMath;
import com.SaintAlfonzo.creativecommon.effect.SteadyRules;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Steady ({@code food-tuning #68}, {@link SteadyRules}): no block slows its holder. <ul>
 *   <li>The block's jump factor ({@code getBlockJumpFactor}, {@code m_20098_}: honey) counts as at least 1; the speed
 *       factor is in {@code SteadyBlockSpeedMixin}.</li>
 *   <li>Horizontal motion a block's {@code stepOn} ({@code m_141947_}, one call in {@code Entity.move}, {@code m_6478_})
 *       takes away is put back: slime, flesh, soap, entrails.</li>
 *   <li>{@code makeStuckInBlock} ({@code m_7601_}: cobwebs, bushes, powder snow) still ends the fall damage count but sets
 *       no speed ({@code stuckSpeedMultiplier}, {@code f_19865_}; zero is vanilla's "not stuck").</li>
 * </ul>
 */
@Mixin(value = Entity.class, remap = false)
public abstract class SteadyMoveMixin {

	@Shadow(remap = false)
	protected Vec3 f_19865_;

	/** Motion before {@code stepOn} while a steady entity moves, else null. */
	@Unique
	private Vec3 creativecommon$beforeStep;

	@Inject(method = "m_20098_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecommon$steadyJump(CallbackInfoReturnable<Float> cir) {
		if (cir.getReturnValueF() < 1.0F && SteadyRules.isSteady((Entity) (Object) this)) {
			cir.setReturnValue(SteadyMath.factor(cir.getReturnValueF()));
		}
	}

	@Inject(method = "m_6478_", remap = false, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/block/Block;m_141947_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V"))
	private void creativecommon$beforeStepOn(MoverType type, Vec3 movement, CallbackInfo ci) {
		Entity self = (Entity) (Object) this;
		creativecommon$beforeStep = SteadyRules.isSteady(self) ? self.getDeltaMovement() : null;
	}

	@Inject(method = "m_6478_", remap = false, at = @At(value = "INVOKE", remap = false, shift = At.Shift.AFTER,
			target = "Lnet/minecraft/world/level/block/Block;m_141947_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/Entity;)V"))
	private void creativecommon$afterStepOn(MoverType type, Vec3 movement, CallbackInfo ci) {
		Vec3 before = creativecommon$beforeStep;
		if (before == null) return;
		creativecommon$beforeStep = null;
		Entity self = (Entity) (Object) this;
		Vec3 after = self.getDeltaMovement();
		if (SteadyMath.slowed(before.x, before.z, after.x, after.z)) self.setDeltaMovement(before.x, after.y, before.z);
	}

	@Inject(method = "m_7601_", at = @At("TAIL"), remap = false)
	private void creativecommon$steadyNotStuck(BlockState state, Vec3 multiplier, CallbackInfo ci) {
		if (SteadyRules.isSteady((Entity) (Object) this)) f_19865_ = Vec3.ZERO;
	}
}
