// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mob;

import net.mcreator.fleshthathates.entity.InfectedPillagerEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.EntityDamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Cutting melee (plan_creative_flesh.md R30): the Flesh Pillager's hits use msgId {@value #MSG_ID}, a member of the pack's
 * {@code #creativecommon:cutting} damage tag (listed in Creative Common's
 * {@code data/creativecommon/damage_tags/cutting.json}; an id nothing uses is harmless without Creative Flesh).
 * An {@link EntityDamageSource} like {@code mobAttack}: same damage, difficulty scaling and melee flag. The death message
 * stays "torn apart" ({@code FthDeathMessageMixin}).
 */
public final class FleshSlash {

	public static final String MSG_ID = "creativeflesh.slash";

	private FleshSlash() {}

	public static boolean slashes(LivingEntity attacker) {
		return attacker instanceof InfectedPillagerEntity;
	}

	public static DamageSource source(LivingEntity attacker) {
		return new EntityDamageSource(MSG_ID, attacker);
	}
}
