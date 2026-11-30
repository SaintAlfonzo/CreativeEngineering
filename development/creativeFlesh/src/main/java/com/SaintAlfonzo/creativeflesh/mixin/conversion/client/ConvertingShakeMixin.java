// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.conversion.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The standing-conversion shake (FTH plan 4.1): {@code LivingEntityRenderer.isShaking} ({@code m_5936_}, the check a
 * curing zombie villager and a freezing mob use) is true while the client flag {@code creativeflesh.converting} is set
 * ({@code conversion/client/ConversionClient}). The key is repeated here: no helper classes in the mixin package.
 */
@Mixin(value = LivingEntityRenderer.class, remap = false)
public abstract class ConvertingShakeMixin {

	@Inject(method = "m_5936_", at = @At("RETURN"), cancellable = true, require = 1)
	private void creativeflesh$converting(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && entity.getPersistentData().getBoolean("creativeflesh.converting")) {
			cir.setReturnValue(true);
		}
	}
}
