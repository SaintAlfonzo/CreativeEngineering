package com.SaintAlfonzo.creativeequipment.mixin;

import create_deep_dark.procedures.EchoSwordEffectProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Turns off Create: Deep Dark's own on-hit effects of the echo sword (Weakness II, Darkness II): the sword has the same
 * row as the four echo tools (kubejs_startup/creativeequipment/gear_effects.js). Its tooltip lines go in
 * {@link EchoSwordTooltipMixin}.
 */
@Mixin(value = EchoSwordEffectProcedure.class, remap = false)
public abstract class EchoSwordEffectProcedureMixin {

	@Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)V",
			at = @At("HEAD"), cancellable = true)
	private static void creativeequipment$off(Event event, Entity entity, Entity attacker, CallbackInfo ci) {
		ci.cancel();
	}
}
