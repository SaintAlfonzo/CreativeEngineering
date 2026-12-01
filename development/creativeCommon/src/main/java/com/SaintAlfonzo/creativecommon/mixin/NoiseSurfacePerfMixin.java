// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** T3 perf hook (perf.md 3.10): surface building (NoiseBasedChunkGenerator.buildSurface, m_214194_), per noise settings. */
@Mixin(value = NoiseBasedChunkGenerator.class, remap = false)
public abstract class NoiseSurfacePerfMixin {
	private static final String BUILD_SURFACE = "m_214194_(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;"
			+ "Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V";

	@Inject(method = BUILD_SURFACE, remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfSurfaceStart(WorldGenRegion region, StructureManager manager, RandomState random, ChunkAccess chunk,
			CallbackInfo ci) {
		PerfGen.surfaceStart(this, chunk);
	}

	@Inject(method = BUILD_SURFACE, remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfSurfaceEnd(WorldGenRegion region, StructureManager manager, RandomState random, ChunkAccess chunk,
			CallbackInfo ci) {
		PerfGen.surfaceEnd(this, region, chunk);
	}
}
