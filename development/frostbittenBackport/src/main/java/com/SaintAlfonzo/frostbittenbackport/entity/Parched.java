// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.entity;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import com.SaintAlfonzo.frostbittenbackport.mixin.AbstractSkeletonAccessor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Parched (Minecraft 26.4's desert skeleton, row {@code creative-split #7}, CS-120): a skeleton with 16 health
 * that shoots slower and whose arrows give Weakness for 30 s. It does not convert in powder snow. Creative Elements
 * turns hot skeletons into it ({@code [temperature.mobs] parchedId}).
 */
public class Parched extends AbstractSkeleton {
	public Parched(EntityType<? extends AbstractSkeleton> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return AbstractSkeleton.createAttributes().add(Attributes.MAX_HEALTH, FrostbittenRules.PARCHED_MAX_HEALTH);
	}

	/** Skeletons set their bow interval here; the Parched then slows it. */
	@Override
	public void reassessWeaponGoal() {
		super.reassessWeaponGoal();
		if (level != null && !level.isClientSide) {
			((AbstractSkeletonAccessor) this).frostbittenbackport$bowGoal()
					.setMinAttackInterval(FrostbittenRules.parchedAttackInterval(level.getDifficulty() == Difficulty.HARD));
		}
	}

	@Override
	protected AbstractArrow getArrow(ItemStack arrow, float velocity) {
		AbstractArrow a = super.getArrow(arrow, velocity);
		if (a instanceof Arrow plain) {
			plain.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, FrostbittenRules.PARCHED_WEAKNESS_TICKS));
		}
		return a;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return FBRegistry.PARCHED_AMBIENT.get();
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FBRegistry.PARCHED_HURT.get();
	}

	@Override
	protected SoundEvent getDeathSound() {
		return FBRegistry.PARCHED_DEATH.get();
	}

	@Override
	protected SoundEvent getStepSound() {
		return FBRegistry.PARCHED_STEP.get();
	}
}
