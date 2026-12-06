// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.entity;

import com.SaintAlfonzo.frostbittenbackport.FBRegistry;
import com.SaintAlfonzo.frostbittenbackport.FrostbittenRules;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The thrown ice ball (row {@code temperature #29}): like a snowball, but it hurts anything it hits for its speed x 1.3,
 * rounded up (2 from a player's throw, 3 from a Frostbitten's), and breaks with its own sound and ice bits.
 */
public class IceBall extends ThrowableItemProjectile {

	public IceBall(EntityType<? extends IceBall> type, Level level) {
		super(type, level);
	}

	public IceBall(Level level, LivingEntity owner) {
		super(FBRegistry.ICE_BALL_ENTITY.get(), owner, level);
	}

	public IceBall(Level level, double x, double y, double z) {
		super(FBRegistry.ICE_BALL_ENTITY.get(), x, y, z, level);
	}

	@Override
	protected Item getDefaultItem() {
		return FBRegistry.ICE_BALL.get();
	}

	private ParticleOptions particle() {
		return new ItemParticleOption(ParticleTypes.ITEM, getItem());
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 3) {
			ParticleOptions p = particle();
			for (int i = 0; i < 8; i++) level.addParticle(p, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult hit) {
		super.onHitEntity(hit);
		if (level.isClientSide) return;
		Vec3 v = getDeltaMovement();
		int damage = FrostbittenRules.iceBallDamage(v.length());
		hit.getEntity().hurt(DamageSource.thrown(this, getOwner()), damage);
	}

	@Override
	protected void onHit(HitResult hit) {
		super.onHit(hit);
		if (level.isClientSide) return;
		level.broadcastEntityEvent(this, (byte) 3);
		if (!isSilent()) {
			Vec3 at = hit.getLocation();
			level.playSound(null, at.x, at.y, at.z, FBRegistry.ICE_BALL_BREAK.get(), SoundSource.NEUTRAL, 0.5F,
					0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
		}
		discard();
	}
}
