// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.hostiledelight;

import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Collapsing takes no extra health (hostile_delight.md B4, decision D9; row hostile-delight #5, HTD-12). Hostile
 * Delight's global LivingHurtEvent handler sets health to health - 3 on every hit while Collapsing lasts, which skips
 * armor, absorption and the death path. D9 cancels that handler: Collapsing stays an effect with no source and no
 * action. Both public entry points (the event and {@code execute(Entity)}) go through this private overload.
 */
@Pseudo
@Mixin(targets = "net.mcreator.hostiledelight.procedures.CollapseProcedure", remap = false)
public abstract class CollapsingHurtMixin {

	@Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;)V",
			at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativedelight$noExtraDamage(Event event, Entity entity, CallbackInfo ci) {
		ci.cancel();
	}
}
