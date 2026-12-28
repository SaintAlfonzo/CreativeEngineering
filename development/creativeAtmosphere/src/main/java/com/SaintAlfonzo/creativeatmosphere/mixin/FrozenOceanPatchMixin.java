// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativeatmosphere.temperature.Freezing;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

/**
 * Frozen ocean warm patches freeze slowly (plan_cold_sweat.md 2.12, row temperature #17; {@link Freezing#holdPatch}):
 * Biome.shouldFreeze(LevelReader, BlockPos, boolean) ({@code m_47480_}, which the two-argument form calls), RETURN: a
 * yes inside a frozen-modifier patch goes through only [temperature.freezing] oceanPatchChance of the time on the
 * server. World generation is untouched (icebergs and their open water generate as before).
 */
@Mixin(value = Biome.class, remap = false)
public abstract class FrozenOceanPatchMixin {

	@Inject(method = "m_47480_", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void creativeatmosphere$slowPatch(LevelReader level, BlockPos pos, boolean mustBeAtEdge,
			CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && Freezing.holdPatch((Biome) (Object) this, level, pos)) cir.setReturnValue(false);
	}
}
