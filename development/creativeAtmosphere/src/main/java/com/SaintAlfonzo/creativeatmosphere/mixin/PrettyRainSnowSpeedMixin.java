// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.client.BlizzardSnow;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Faster snow in a blizzard (row temperature #153): RETURN of Pretty Rain's {@code SnowParticle} constructor multiplies
 * the fall and wind speed ({@link BlizzardSnow#speed}). Client only.
 */
@Pseudo
@Mixin(targets = "com.leclowndu93150.particlerain.particle.SnowParticle", remap = false)
public abstract class PrettyRainSnowSpeedMixin {

	@Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
	private void creativeatmosphere$blizzardSpeed(ClientLevel level, double x, double y, double z, CallbackInfo ci) {
		try {
			BlizzardSnow.speed(level, (Particle) (Object) this);
		} catch (Throwable t) {
			HookFaults.once("PrettyRainSnowSpeedMixin", t);
		}
	}
}
