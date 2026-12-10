// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * {@code creativecommon:toxin}: Wither's damage (1 every {@code 40 >> amplifier} ticks, through armor, can kill) as the
 * {@link Toxin#DAMAGE} source, so deaths get their own message. Slowness IV and Nausea are held parts
 * ({@link HeldEffectParts}); the poison-green hearts are {@code mixin/ToxinHeartsMixin}. The rules are {@link Toxin}'s.
 */
public final class ToxinEffect extends MobEffect {

	ToxinEffect() {
		super(MobEffectCategory.HARMFUL, 0x4E9331); // vanilla Poison's green
	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		int every = 40 >> amplifier;
		return every <= 0 || duration % every == 0;
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		if (!entity.level.isClientSide) entity.hurt(Toxin.DAMAGE, 1.0F);
	}
}
