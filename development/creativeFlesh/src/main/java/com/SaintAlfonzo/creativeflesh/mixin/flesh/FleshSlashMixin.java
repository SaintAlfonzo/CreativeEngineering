// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.flesh;

import com.SaintAlfonzo.creativeflesh.mob.FleshSlash;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Flesh Pillager's melee hits are cutting damage (plan_creative_flesh.md R30): in {@code Mob.doHurtTarget}
 * ({@code m_7327_}) its {@code DamageSource.mobAttack} ({@code m_19370_}) becomes {@link FleshSlash#source}. Same damage,
 * knockback and enchantment handling; every other mob keeps {@code mobAttack}.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class FleshSlashMixin {

	@Redirect(method = "m_7327_", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/damagesource/DamageSource;m_19370_(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/damagesource/DamageSource;"))
	private DamageSource creativeflesh$slash(LivingEntity attacker) {
		return FleshSlash.slashes(attacker) ? FleshSlash.source(attacker) : DamageSource.mobAttack(attacker);
	}
}
