// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.mixin;

import com.SaintAlfonzo.creativeelements.temperature.SurfaceHeights;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Carries the surface height (temperature/SurfaceHeights) from the ProtoChunk that generated it to the LevelChunk made
 * from it at the full status.
 */
@Mixin(value = LevelChunk.class, remap = false)
public abstract class LevelChunkSurfaceMixin {

	@Inject(method = "<init>(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/level/chunk/ProtoChunk;Lnet/minecraft/world/level/chunk/LevelChunk$PostLoadProcessor;)V",
			at = @At("RETURN"))
	private void creativeelements$copySurface(ServerLevel level, ProtoChunk proto, LevelChunk.PostLoadProcessor post,
											  CallbackInfo ci) {
		int y = ((SurfaceHeights.Holder) proto).creativeelements$surfaceY();
		if (y != SurfaceHeights.UNKNOWN) ((SurfaceHeights.Holder) this).creativeelements$setSurfaceY(y);
	}
}
