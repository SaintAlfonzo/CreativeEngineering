// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.MobTemperature;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.entity.monster.Slime;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Slime and magma cube jumps by temperature (row temperature #24, plan_cold_sweat.md 2.8): RETURN of their own
 * {@code jumpFromGround} ({@code m_6135_}; both override it without calling the other) scales the up speed by
 * {@link MobTemperature#jump}. Server side.
 */
@Mixin(value = {Slime.class, MagmaCube.class}, remap = false)
public abstract class MobJumpMixin {

	@Inject(method = "m_6135_", at = @At("RETURN"), remap = false)
	private void creativeatmosphere$tempJump(CallbackInfo ci) {
		try {
			MobTemperature.jump((Mob) (Object) this);
		} catch (Throwable t) {
			HookFaults.once("MobJumpMixin", t);
		}
	}
}
