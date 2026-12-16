// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.client.BlizzardSnow;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * More snow in a blizzard (row temperature #153): RETURN of Pretty Rain's {@code WeatherParticleSpawner.spawnParticle}
 * runs it again for the extra flakes ({@link BlizzardSnow#more}). Its own particle limit still holds. Client only.
 */
@Pseudo
@Mixin(targets = "com.leclowndu93150.particlerain.WeatherParticleSpawner", remap = false)
public abstract class PrettyRainBlizzardMixin {

	@Shadow(remap = false)
	private static void spawnParticle(ClientLevel level, Holder<Biome> biome, double x, double y, double z) {
		throw new AssertionError();
	}

	@Inject(method = "spawnParticle", at = @At("RETURN"), remap = false, require = 0)
	private static void creativeatmosphere$blizzard(ClientLevel level, Holder<Biome> biome, double x, double y, double z,
			CallbackInfo ci) {
		try {
			int more = BlizzardSnow.more(level);
			if (more <= 0) return;
			BlizzardSnow.adding(true);
			try {
				for (int i = 0; i < more; i++)
					spawnParticle(level, biome, x + level.random.nextDouble() - 0.5, y, z + level.random.nextDouble() - 0.5);
			} finally {
				BlizzardSnow.adding(false);
			}
		} catch (Throwable t) {
			HookFaults.once("PrettyRainBlizzardMixin", t);
		}
	}
}
