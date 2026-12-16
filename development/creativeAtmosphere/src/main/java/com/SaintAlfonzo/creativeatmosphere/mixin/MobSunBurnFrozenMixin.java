// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature;

import net.minecraft.world.entity.Mob;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Frozen mobs do not burn in daylight in winter, while it snows and in biomes cold all year (row temperature #151):
 * RETURN of {@code Mob#isSunBurnTick} ({@code m_21527_}), looked at only when the answer is yes.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class MobSunBurnFrozenMixin {

	@Inject(method = "m_21527_", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativeatmosphere$coldSun(CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ()) return;
		try {
			if (MobTemperature.noSunburn((Mob) (Object) this)) cir.setReturnValue(false);
		} catch (Throwable t) {
			HookFaults.once("MobSunBurnFrozenMixin", t);
		}
	}
}
