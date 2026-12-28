// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.death.EndDeath;
import com.SaintAlfonzo.creativecompat.death.KeepScope;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The first half of {@link EndDeath}: a player's drops, {@code dropAllDeathLoot} (m_6668_). It runs after
 * {@code LivingDeathEvent}, so a death that a totem or a revival stops never comes here. Applied late, so that a mixin
 * that cancels the method does it before the scope opens. Required: with only one half in place items would be lost.
 */
@Mixin(value = LivingEntity.class, priority = 2000, remap = false)
public abstract class LivingEntityEndDeathMixin {

	@Inject(method = "m_6668_", at = @At("HEAD"), require = 1, remap = false)
	private void creativecompat$beforeDrops(DamageSource source, CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayer player) EndDeath.beforeDrops(player);
	}

	@Inject(method = "m_6668_", at = @At("RETURN"), require = 1, remap = false)
	private void creativecompat$afterDrops(DamageSource source, CallbackInfo ci) {
		if ((Object) this instanceof ServerPlayer) KeepScope.pop();
	}
}
