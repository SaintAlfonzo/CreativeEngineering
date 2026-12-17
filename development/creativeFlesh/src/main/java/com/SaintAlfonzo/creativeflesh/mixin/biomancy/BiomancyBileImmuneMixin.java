// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.biomancy;

import com.SaintAlfonzo.creativeflesh.mob.FleshMobs;
import com.github.elenterius.biomancy.fluid.AcidFluid;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Mobs of {@code #creativeflesh:bile_immune} stand in Bile unharmed, without its smoke and hiss (D111): the flesh mobs
 * live beside the Heap's Bile lakes. The Corrosive effect from other sources still works on them.
 */
@Mixin(value = AcidFluid.class, remap = false)
public abstract class BiomancyBileImmuneMixin {

	@Inject(method = "onEntityInside", at = @At("HEAD"), cancellable = true)
	private static void creativeflesh$immune(LivingEntity entity, CallbackInfo ci) {
		if (entity.getType().is(FleshMobs.BILE_IMMUNE)) ci.cancel();
	}
}
