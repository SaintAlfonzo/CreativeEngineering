// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.SaintAlfonzo.creativecommon.effect.PhantomFear;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.Phantom;

/**
 * Phantoms attack only players who have not slept for long enough ([phantoms] onlySleepless, TODO mob-and-block-tweaks
 * #14): the check of the phantom's target goal before it takes a player and while it keeps one
 * ({@code LivingEntity.canAttack}, {@code m_21040_}, one call in each method).
 */
@Mixin(targets = "net.minecraft.world.entity.monster.Phantom$PhantomAttackPlayerTargetGoal")
public abstract class PhantomTargetSleeplessMixin {

	@Redirect(method = {"m_8036_", "m_8045_"}, remap = false,
			at = @At(value = "INVOKE", remap = false,
					target = "Lnet/minecraft/world/entity/monster/Phantom;m_21040_(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/ai/targeting/TargetingConditions;)Z"))
	private boolean creativecommon$onlySleepless(Phantom phantom, LivingEntity target, TargetingConditions conditions) {
		return phantom.canAttack(target, conditions) && PhantomFear.mayAttack(target);
	}
}
