// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import com.SaintAlfonzo.creativeatmosphere.temperature.BreathType;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.registries.RegistryObject;

/**
 * One puff of visible breath (row temperature #145): pushed forward, slowing down, rising only in its second half and
 * fading out there. Vanilla's smoke sprites; vanilla's own cloud particle is not used since it is pulled down to the
 * nearest player's feet.
 */
public final class BreathPuff extends TextureSheetParticle {

	static final RegistryObject<SimpleParticleType> TYPE = BreathType.BREATH;

	private final SpriteSet sprites;
	private float strength = 0.4f;

	private BreathPuff(ClientLevel level, double x, double y, double z, double vx, double vy, double vz, SpriteSet sprites) {
		super(level, x, y, z);
		this.sprites = sprites;
		xd = vx;
		yd = vy;
		zd = vz;
		friction = 0.91f;
		gravity = 0;
		lifetime = 40 + random.nextInt(16);
		quadSize = 0.05f + random.nextFloat() * 0.03f;
		hasPhysics = true;
		setSpriteFromAge(sprites);
		alpha = strength;
	}

	void strength(float alpha, float size) {
		strength = alpha;
		this.alpha = alpha;
		quadSize *= size;
	}

	@Override
	public void tick() {
		super.tick();
		if (removed) return;
		setSpriteFromAge(sprites);
		quadSize *= 1.015f;
		int half = lifetime / 2;
		if (age > half) {
			yd += 0.0012;
			alpha = strength * (1 - (age - half) / (float) (lifetime - half));
		}
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	static void onProviders(RegisterParticleProvidersEvent event) {
		event.register(TYPE.get(), sprites -> (type, level, x, y, z, vx, vy, vz) -> new BreathPuff(level, x, y, z, vx, vy, vz, sprites));
	}
}
