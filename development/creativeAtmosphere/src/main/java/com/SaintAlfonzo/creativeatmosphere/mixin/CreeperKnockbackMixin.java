// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import java.util.Map;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Creeper knockback by temperature (row temperature #25, plan_cold_sweat.md 2.8: 0.25x freezing to 3x burning, damage
 * unchanged). In {@code Explosion#explode} ({@code m_46061_}): HEAD reads the multiplier of the mob that caused it
 * ({@link MobTemperature#knockback}, 1 for anything but a mob with a reading), the knockback added by
 * {@code setDeltaMovement} ({@code m_20256_}) is scaled, and TAIL scales the players' knockback sent to their clients
 * ({@code getHitPlayers}, {@code m_46078_}). Server side.
 */
@Mixin(value = Explosion.class, remap = false)
public abstract class CreeperKnockbackMixin {

	@Unique
	private double creativeatmosphere$knockback = 1;

	@Inject(method = "m_46061_", at = @At("HEAD"), remap = false)
	private void creativeatmosphere$readKnockback(CallbackInfo ci) {
		try {
			LivingEntity source = ((Explosion) (Object) this).getSourceMob();
			creativeatmosphere$knockback = MobTemperature.knockback(source);
		} catch (Throwable t) {
			creativeatmosphere$knockback = 1;
			HookFaults.once("CreeperKnockbackMixin", t);
		}
	}

	@Redirect(method = "m_46061_", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;m_20256_(Lnet/minecraft/world/phys/Vec3;)V"), remap = false)
	private void creativeatmosphere$scaleKnockback(Entity entity, Vec3 next) {
		double m = creativeatmosphere$knockback;
		if (m != 1) {
			Vec3 old = entity.getDeltaMovement();
			next = old.add(next.subtract(old).scale(m));
		}
		entity.setDeltaMovement(next);
	}

	@Inject(method = "m_46061_", at = @At("TAIL"), remap = false)
	private void creativeatmosphere$scalePlayers(CallbackInfo ci) {
		double m = creativeatmosphere$knockback;
		if (m == 1) return;
		try {
			Map<Player, Vec3> hit = ((Explosion) (Object) this).getHitPlayers();
			hit.replaceAll((p, v) -> v.scale(m));
		} catch (Throwable t) {
			HookFaults.once("CreeperKnockbackMixin", t);
		}
	}
}
