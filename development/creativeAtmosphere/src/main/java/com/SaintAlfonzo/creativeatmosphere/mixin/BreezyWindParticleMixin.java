// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import codyhuh.breezy.core.other.util.ClientLevelMixinUtil;
import com.SaintAlfonzo.creativeatmosphere.weather.BalloonWind;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Two and three times the wind particles in rain and thunder ({@link BalloonWind}): Breezy's own try runs again. */
@Mixin(value = ClientLevelMixinUtil.class, remap = false)
public abstract class BreezyWindParticleMixin {

	@Unique
	private static boolean creativeatmosphere$again;

	@Inject(method = "tryAddWindParticle", at = @At("RETURN"), remap = false)
	private static void creativeatmosphere$weather(ClientLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (creativeatmosphere$again) return;
		creativeatmosphere$again = true;
		try {
			for (int i = BalloonWind.factor(level); i > 1; i--) ClientLevelMixinUtil.tryAddWindParticle(level, pos, random);
		} catch (Throwable t) {
			HookFaults.once("BreezyWindParticleMixin", t);
		} finally {
			creativeatmosphere$again = false;
		}
	}
}
