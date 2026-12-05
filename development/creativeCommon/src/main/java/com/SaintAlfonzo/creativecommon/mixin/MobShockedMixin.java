// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.ShockRules;
import com.SaintAlfonzo.creativecommon.effect.Shocked;

import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shocked mobs: I does not walk, II does not turn its head either, III does nothing at all. Wraps
 * {@code Mob#serverAiStep} ({@code m_6140_}), where goals, brains and the move and look controls all run.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class MobShockedMixin {

	@Unique
	private int creativecommon$acting;
	@Unique
	private float creativecommon$yaw, creativecommon$head, creativecommon$pitch;

	@Inject(method = "m_6140_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedBefore(CallbackInfo ci) {
		Mob self = (Mob) (Object) this;
		creativecommon$acting = Shocked.acting(self);
		if (creativecommon$acting == 0) return;
		if (creativecommon$acting >= ShockRules.USE) {
			creativecommon$stand(self);
			self.setJumping(false);
			ci.cancel();
			return;
		}
		creativecommon$yaw = self.getYRot();
		creativecommon$head = self.getYHeadRot();
		creativecommon$pitch = self.getXRot();
	}

	@Inject(method = "m_6140_", at = @At("RETURN"))
	private void creativecommon$shockedAfter(CallbackInfo ci) {
		if (creativecommon$acting == 0) return;
		Mob self = (Mob) (Object) this;
		creativecommon$stand(self);
		if (creativecommon$acting >= ShockRules.LOOK) {
			self.setYRot(creativecommon$yaw);
			self.setYHeadRot(creativecommon$head);
			self.setXRot(creativecommon$pitch);
		}
	}

	@Unique
	private static void creativecommon$stand(Mob mob) {
		mob.setSpeed(0);
		mob.setZza(0);
		mob.setXxa(0);
	}
}
