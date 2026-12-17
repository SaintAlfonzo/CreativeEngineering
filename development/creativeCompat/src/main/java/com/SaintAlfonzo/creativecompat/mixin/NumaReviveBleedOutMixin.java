// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.revive.BleedOut;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A bleed-out keeps the attacker of the hit that downed the player ({@link BleedOut}). The targets are the mod's lambdas:
 * onPlayerDeath$16 stores the cause of a downing, onDeathTick$5 kills when the timer ends (its first kill() is the branch
 * for a death by an entity; its one hurt() is the branch without one). Applied only with NCS Revive (CompatMixinPlugin). SRG names, remap = false.
 */
@Pseudo
@Mixin(targets = "org.numayeah.numarevive.events.ModEvents", remap = false)
public abstract class NumaReviveBleedOutMixin {

	@Inject(method = "lambda$onPlayerDeath$16", at = @At("HEAD"), require = 1)
	private static void creativecompat$downed(LivingDeathEvent event, @Coerce Object cause, CallbackInfo ci) {
		if (event.getEntity() instanceof Player player) BleedOut.downed(player, event.getSource());
	}

	@Redirect(method = "lambda$onDeathTick$5", require = 1,
			at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/world/entity/player/Player;m_6074_()V"))
	private static void creativecompat$bleedOut(Player player) {
		BleedOut.finish(player);
	}

	/** The other branch: no attacker is known ({@link BleedOut#finishUnnamed}). */
	@Redirect(method = "lambda$onDeathTick$5", require = 1, at = @At(value = "INVOKE", ordinal = 0,
			target = "Lnet/minecraft/world/entity/player/Player;m_6469_(Lnet/minecraft/world/damagesource/DamageSource;F)Z"))
	private static boolean creativecompat$bleedOutUnnamed(Player player, DamageSource source, float amount) {
		return BleedOut.finishUnnamed(player, source, amount);
	}
}
