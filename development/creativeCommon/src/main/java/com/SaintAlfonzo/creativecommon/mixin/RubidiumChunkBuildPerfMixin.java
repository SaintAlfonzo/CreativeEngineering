// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T4 chunk mesh builds on Rubidium's builder threads (perf.md 3.11): ChunkRenderRebuildTask.performBuild, one call per
 * chunk section rebuilt. Gated on Rubidium [0.6.2c,0.7) in CommonMixinPlugin; without Rubidium the vanilla builder is
 * not hooked (its rebuilds are in the CPU samples of the "Worker" threads and the level render's compilechunks stage).
 */
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.tasks.ChunkRenderRebuildTask", priority = 1500, remap = false)
public abstract class RubidiumChunkBuildPerfMixin {
	@Inject(method = "performBuild", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfBuildStart(CallbackInfoReturnable<?> cir) {
		PerfFrames.buildStart();
	}

	@Inject(method = "performBuild", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfBuildEnd(CallbackInfoReturnable<?> cir) {
		PerfFrames.buildEnd();
	}
}
