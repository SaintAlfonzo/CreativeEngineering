// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.ClippedSampler;
import com.SaintAlfonzo.creativeworldgen.worldgen.DistantClip;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NoiseChunk#computePreliminarySurfaceLevel (m_198249_) of a sampler cut at the bottom for Distant Horizons: ground below
 * the cut is answered as the cut's height, not Integer.MAX_VALUE, or the aquifer leaves the sea out (locate #8,
 * worldgen/DistantClip).
 */
@Mixin(value = NoiseChunk.class, remap = false)
public class NoiseChunkDistantSurfaceMixin implements ClippedSampler {

	@Unique
	private int creativeworldgen$clip = Integer.MAX_VALUE;

	@Override
	public void creativeworldgen$clippedAt(int clip) {
		this.creativeworldgen$clip = clip;
	}

	@Inject(method = "m_224352_", at = @At("RETURN"), require = 1)
	private static void creativeworldgen$tellClip(ChunkAccess chunk, net.minecraft.world.level.levelgen.RandomState random,
			net.minecraft.world.level.levelgen.DensityFunctions.BeardifierOrMarker beardifier,
			net.minecraft.world.level.levelgen.NoiseGeneratorSettings settings,
			net.minecraft.world.level.levelgen.Aquifer.FluidPicker fluids,
			net.minecraft.world.level.levelgen.blending.Blender blender, CallbackInfoReturnable<NoiseChunk> cir) {
		DistantClip.tellSampler(cir.getReturnValue(), chunk);
	}

	@Inject(method = "m_198249_", at = @At("RETURN"), cancellable = true, require = 1)
	private void creativeworldgen$groundBelowClip(long column, CallbackInfoReturnable<Integer> cir) {
		if (cir.getReturnValueI() == Integer.MAX_VALUE) cir.setReturnValue(this.creativeworldgen$clip);
	}
}
