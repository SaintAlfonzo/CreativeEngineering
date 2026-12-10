// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import javax.annotation.Nullable;

import net.minecraft.world.effect.InstantenousMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * {@code creativecommon:antidote} (ruling DF23, {@code ocean-foods #2}): an instant effect that removes Toxin (with
 * the parts it holds, {@link HeldEffectParts}) and Poison. Its potions are {@link CommonPotions}'; drunk, splashed,
 * lingering or on an arrow, it cures the same way.
 */
public final class AntidoteEffect extends InstantenousMobEffect {

	AntidoteEffect() {
		super(MobEffectCategory.BENEFICIAL, 0x246D31); // dark green (palette G): Antidote potion liquid (ruling DF30, plan_dated_fixes.md)
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		cure(entity);
	}

	@Override
	public void applyInstantenousEffect(@Nullable Entity source, @Nullable Entity indirect, LivingEntity entity,
			int amplifier, double proximity) {
		cure(entity);
	}

	private static void cure(LivingEntity entity) {
		if (entity.level.isClientSide) return;
		entity.removeEffect(Toxin.EFFECT.get());
		entity.removeEffect(MobEffects.POISON);
	}
}
