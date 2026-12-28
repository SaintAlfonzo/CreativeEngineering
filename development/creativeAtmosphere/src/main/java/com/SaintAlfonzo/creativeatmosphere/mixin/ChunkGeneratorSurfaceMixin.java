// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.SurfaceHeights;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saves the chunk's average surface height (temperature/SurfaceHeights, plan_cold_sweat.md 2.5) at the start of the
 * features step ({@code ChunkGenerator#applyBiomeDecoration}, m_213609_), before structures, trees and other features
 * are placed.
 */
@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class ChunkGeneratorSurfaceMixin {

	@Inject(method = "m_213609_", at = @At("HEAD"))
	private void creativeatmosphere$surface(WorldGenLevel level, ChunkAccess chunk, StructureManager structures,
										  CallbackInfo ci) {
		try {
			SurfaceHeights.beforeFeatures(chunk);
		} catch (Throwable t) {
			com.SaintAlfonzo.creativecompat.compat.HookFaults.once("ChunkGeneratorSurfaceMixin", t);
		}
	}
}
