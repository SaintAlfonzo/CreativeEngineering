// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.client.ShockedClient;
import com.SaintAlfonzo.creativecommon.effect.ShockRules;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shocked II and up: the local player does not look around. {@code Entity#turn} is {@code m_19884_}. */
@Mixin(value = Entity.class, remap = false)
public abstract class EntityTurnShockedMixin {

	@Inject(method = "m_19884_", at = @At("HEAD"), cancellable = true)
	private void creativecommon$shockedTurn(double yaw, double pitch, CallbackInfo ci) {
		if ((Object) this instanceof LocalPlayer && ShockedClient.blocks(ShockRules.LOOK)) ci.cancel();
	}
}
