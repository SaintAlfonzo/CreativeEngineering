// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.pets.PetGuard;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A guarding pet stays at its post: geese and others that only sit or follow would walk and teleport to their owner. */
@Mixin(value = FollowOwnerGoal.class, remap = false)
public abstract class FollowOwnerGuardMixin {

	@Shadow(remap = false)
	@Final
	private TamableAnimal f_25283_; // tamable

	@Inject(method = {"m_8036_", "m_8045_"}, at = @At("HEAD"), cancellable = true, remap = false) // canUse, canContinueToUse
	private void creativecompat$guards(CallbackInfoReturnable<Boolean> cir) {
		if (PetGuard.guarding(f_25283_)) cir.setReturnValue(false);
	}
}
