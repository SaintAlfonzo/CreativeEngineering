// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.effect;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * Freezing (row {@code temperature #29}): the holder freezes as if in powder snow and does not thaw while it lasts;
 * fully frozen, freeze damage is 1.5 instead of 1. The freezing itself runs in {@link FreezingEvents}; this class
 * only sheds the 26.4 snowflake particles (server side, so every player sees them).
 */
public class FreezingEffect extends MobEffect {

	public FreezingEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return duration % 5 == 0;
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		if (entity.level instanceof ServerLevel level && entity.getRandom().nextInt(2) == 0) {
			level.sendParticles(FBRegistry.FREEZING_PARTICLE.get(), entity.getX(), entity.getY(0.6), entity.getZ(), 1,
					entity.getBbWidth() * 0.3, entity.getBbHeight() * 0.25, entity.getBbWidth() * 0.3, 0.0);
		}
	}
}
