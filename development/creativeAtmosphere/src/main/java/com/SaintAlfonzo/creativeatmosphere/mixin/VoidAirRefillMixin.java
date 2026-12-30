// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.voidair.VoidAir;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Air does not refill where there is none ({@link VoidAir#holds}): {@code increaseAirSupply} ({@code m_7305_}), vanilla's 4
 * a tick out of water, returns the value it got. Server and client, so the bar does not flicker. SRG name,
 * {@code remap = false}.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class VoidAirRefillMixin {

	@Inject(method = "m_7305_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$noAirHere(int air, CallbackInfoReturnable<Integer> cir) {
		if (VoidAir.holds((LivingEntity) (Object) this)) cir.setReturnValue(air);
	}
}
