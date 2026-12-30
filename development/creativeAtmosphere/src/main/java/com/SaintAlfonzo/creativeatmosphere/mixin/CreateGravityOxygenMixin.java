// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.voidair.VoidAir;
import de.cadentem.create_gravity.config.ServerConfig;
import de.cadentem.create_gravity.events.ForgeEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create: Gravity's oxygen rule (the End by default) is off in dimensions with a {@code [void_air]} rule: two rules would
 * both take air, tank air and health. Its refill block goes with it; {@link VoidAirRefillMixin} is ours.
 */
@Mixin(value = ForgeEvents.class, remap = false)
public abstract class CreateGravityOxygenMixin {

	@Inject(method = "handleOxygen", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$voidAirInstead(Player player, ServerConfig.BiomeConfig config, CallbackInfo ci) {
		if (VoidAir.ruled(player.level)) ci.cancel();
	}

	@Inject(method = "isInLowOxygenBiome(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativeatmosphere$noRefillBlock(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
		if (VoidAir.ruled(entity.level)) cir.setReturnValue(false);
	}
}
