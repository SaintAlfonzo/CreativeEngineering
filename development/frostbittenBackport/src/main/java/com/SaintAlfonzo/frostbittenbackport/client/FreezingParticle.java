// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

/**
 * The Freezing effect's snowflake (26.4 textures freezing_0 to _5): drifts slowly, falls gently while spinning to a
 * stop, and lies for a second once it lands.
 */
public class FreezingParticle extends TextureSheetParticle {
	private final float spin;
	private boolean landed;

	FreezingParticle(ClientLevel level, double x, double y, double z) {
		super(level, x, y, z, 0.0, 0.0, 0.0);
		xd = (random.nextFloat() * 2.0F - 1.0F) * 0.01F;
		yd = (random.nextFloat() * 2.0F - 1.0F) * 0.0025F;
		zd = (random.nextFloat() * 2.0F - 1.0F) * 0.01F;
		gravity = 0.125F;
		friction = 1.0F;
		quadSize *= 0.81F;
		lifetime = (int) Math.max(32.0 / (random.nextFloat() * 0.8 + 0.2) * 0.9, 10.0);
		spin = (random.nextFloat() - 0.5F) * 0.1F;
		roll = spin * 5.0F;
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	@Override
	public void tick() {
		xo = x;
		yo = y;
		zo = z;
		if (age++ >= lifetime) {
			remove();
			return;
		}
		oRoll = roll;
		roll += (float) Math.PI * spin * 2.0F * (float) Math.exp(age / -8.0);
		if (onGround && !landed) {
			lifetime = age + 20;
			landed = true;
		}
		move(xd, yd, zd);
		yd = Math.max(yd - 0.003, -0.14);
	}

	public static final class Provider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Provider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
									   double dx, double dy, double dz) {
			FreezingParticle p = new FreezingParticle(level, x, y, z);
			p.pickSprite(sprites);
			return p;
		}
	}
}
