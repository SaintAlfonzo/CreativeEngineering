// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * {@code creativecommon:shocked}. Registered in Java, not KubeJS, so its per-tick work runs only on shocked entities.
 * The rules are {@link Shocked}'s.
 */
public final class ShockedEffect extends MobEffect {

	ShockedEffect() {
		super(MobEffectCategory.HARMFUL, 0xEBCC34); // Create Crafts & Additions' Shocked yellow
	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		if (!entity.level.isClientSide) Shocked.tick(entity, amplifier + 1);
	}
}
