// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.SoulFire;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Soul fire burns backwards (plan_cold_sweat.md 3.9 CSD-2, row temperature #36): it never sets anything on fire and
 * cools players toward warm, never below (temperature/SoulFire). Cold Sweat's own Cold Soul Fire (freezing) is switched
 * off at runtime by the Cold Sweat bridge, so its HEAD injector into the same method does nothing.
 */
@Mixin(value = BaseFireBlock.class, remap = false)
public abstract class SoulFireColdMixin {

	@Inject(method = "m_7892_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$soulFire(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
		try {
			if (SoulFire.entityInside(state, level, pos, entity)) ci.cancel();
		} catch (Throwable t) {
			HookFaults.once("SoulFireColdMixin", t);
		}
	}
}
