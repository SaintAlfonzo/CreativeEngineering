// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The visible breath particle (row temperature #145); drawn by client/BreathPuff. */
public final class BreathType {

	private BreathType() {}

	public static final DeferredRegister<ParticleType<?>> PARTICLES =
			DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, CreativeAtmosphere.MOD_ID);
	public static final RegistryObject<SimpleParticleType> BREATH = PARTICLES.register("breath", () -> new SimpleParticleType(false));
}
