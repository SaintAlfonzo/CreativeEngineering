// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.effect;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * The Freezing effect's work (row {@code temperature #29}):
 * <ul>
 *   <li>Each tick the holder (if it can freeze) gains 1 frozen tick up to fully frozen and does not thaw: added at
 *       the start of the tick so that 1.19.2's own update in aiStep (+1 in powder snow, else -2) leaves a net +1
 *       ({@link FrostbittenRules#freezingHold}).</li>
 *   <li>Freeze damage taken while it lasts is 1.5x.</li>
 *   <li>Getting it plays the 26.4 "starting to freeze" sound.</li>
 * </ul>
 */
public final class FreezingEvents {
	private FreezingEvents() {}

	@SubscribeEvent
	public static void tick(LivingEvent.LivingTickEvent e) {
		LivingEntity entity = e.getEntity();
		if (entity.level.isClientSide || !entity.hasEffect(FBRegistry.FREEZING.get()) || !entity.canFreeze()) return;
		entity.setTicksFrozen(FrostbittenRules.freezingHold(entity.getTicksFrozen(), entity.getTicksRequiredToFreeze(),
				entity.isInPowderSnow));
	}

	@SubscribeEvent
	public static void hurt(LivingHurtEvent e) {
		if (e.getSource() == DamageSource.FREEZE && e.getEntity().hasEffect(FBRegistry.FREEZING.get())) {
			e.setAmount(e.getAmount() * FrostbittenRules.FREEZING_DAMAGE_FACTOR);
		}
	}

	@SubscribeEvent
	public static void added(MobEffectEvent.Added e) {
		if (e.getOldEffectInstance() != null || e.getEffectInstance().getEffect() != FBRegistry.FREEZING.get()) return;
		LivingEntity entity = e.getEntity();
		if (entity.level.isClientSide || entity.isSilent()) return;
		entity.level.playSound(null, entity.getX(), entity.getY(), entity.getZ(), FBRegistry.FREEZING_APPLIED.get(),
				entity.getSoundSource(), 1.0F, 1.0F);
	}
}
