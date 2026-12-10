// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.effect.LineShocks;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A mob leashed to a player has its lead tracked as a line that live power can burn out or destroy (TODO
 * electrified-blocks #8, plan_shocked_electrified.md R100, R101, R105; {@link LineShocks}). {@code setLeashedTo} is
 * {@code m_21463_}.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class MobLeashLineMixin {

	@Inject(method = "m_21463_", at = @At("TAIL"))
	private void creativecommon$leashLine(Entity holder, boolean send, CallbackInfo ci) {
		Mob self = (Mob) (Object) this;
		if (!self.level.isClientSide) LineShocks.leashed(self, holder);
	}
}
