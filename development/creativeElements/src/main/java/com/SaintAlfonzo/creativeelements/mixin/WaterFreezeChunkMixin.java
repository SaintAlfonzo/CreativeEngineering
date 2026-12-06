// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeelements.temperature.Freezing;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Water freezing (plan_cold_sweat.md 2.12, row temperature #17; {@link Freezing#chunkTick}): ServerLevel.tickChunk
 * ({@code m_8714_}, HEAD) looks at one column per chunk every [temperature.freezing] seedOneIn ticks for covered water
 * with no ice beside it. Independent of the snow and ice roll Snow! Real Magic replaces.
 */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class WaterFreezeChunkMixin {

	@Inject(method = "m_8714_", at = @At("HEAD"), remap = false, require = 1)
	private void creativeelements$freezeCovered(LevelChunk chunk, int randomTickSpeed, CallbackInfo ci) {
		try {
			Freezing.chunkTick((ServerLevel) (Object) this, chunk);
		} catch (Throwable t) {
			HookFaults.once("WaterFreezeChunkMixin#freezeCovered", t);
		}
	}
}
