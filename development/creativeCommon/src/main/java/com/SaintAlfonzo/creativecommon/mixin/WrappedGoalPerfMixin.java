// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfAi;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** T2 deep perf hooks (perf.md 3.8): AI goal checks and ticks per goal class (WrappedGoal.canUse m_8036_, tick m_8037_). */
@Mixin(value = WrappedGoal.class, remap = false)
public abstract class WrappedGoalPerfMixin {
	@Shadow(remap = false) @Final private Goal f_25994_;

	@Inject(method = "m_8036_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfCanUseStart(CallbackInfoReturnable<Boolean> cir) {
		PerfAi.goalStart(this);
	}

	@Inject(method = "m_8036_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfCanUseEnd(CallbackInfoReturnable<Boolean> cir) {
		PerfAi.goalEnd(this, f_25994_, false);
	}

	@Inject(method = "m_8037_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfGoalTickStart(CallbackInfo ci) {
		PerfAi.goalStart(this);
	}

	@Inject(method = "m_8037_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfGoalTickEnd(CallbackInfo ci) {
		PerfAi.goalEnd(this, f_25994_, true);
	}
}
