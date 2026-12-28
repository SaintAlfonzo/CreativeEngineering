// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * {@code creativecommon:toxin}: Wither's damage (1 every {@code 40 >> amplifier} ticks, through armor, can kill) as the
 * {@link Toxin#DAMAGE} source, so deaths get their own message. Slowness II, Weakness II and Nausea are held parts
 * ({@link HeldEffectParts}); the poison-green hearts are {@code mixin/ToxinHeartsMixin}. No curative items, so milk
 * leaves it (and its parts) on; the Antidote ({@link AntidoteEffect}) removes it. Magic Resistance stops its ticks as it
 * does Poison's ({@link MagicResistanceEffect}). The rules are {@link Toxin}'s.
 */
public final class ToxinEffect extends MobEffect {

	ToxinEffect() {
		super(MobEffectCategory.HARMFUL, 0x141414); // black: Toxin potion liquid and particles (ruling DF30, plan_dated_fixes.md)
	}

	@Override
	public List<ItemStack> getCurativeItems() {
		return new ArrayList<>();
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
