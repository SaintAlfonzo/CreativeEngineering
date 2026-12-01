// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.entity.SCP6107Entity;
import net.mcreator.fleshthathates.procedures.MobAttacksProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * No Flesh Infection on hits (FTH plan 3.3). The handler gave the left-out effect to whatever a flesh mob hit; the only
 * other thing it did, the Drifter's attack animation, is kept here.
 */
@Mixin(value = MobAttacksProcedure.class, remap = false)
public abstract class FthMobAttacksMixin {

	@Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
			at = @At("HEAD"), cancellable = true, require = 1)
	private static void creativeflesh$noInfection(Event event, Entity target, Entity source, CallbackInfo ci) {
		if (target != null && source instanceof SCP6107Entity drifter) drifter.setAnimation("attack");
		ci.cancel();
	}
}
