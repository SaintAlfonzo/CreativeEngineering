// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLight;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T3 perf hooks (perf.md 3.10): a server light engine's batches (ThreadedLevelLightEngine.runUpdate, m_9366_) and the
 * tasks it queues (the five-argument addTask, m_9317_, that every task goes through; no arguments taken, as its
 * TaskType is package-private).
 */
@Mixin(value = ThreadedLevelLightEngine.class, remap = false)
public abstract class LightEnginePerfMixin {
	@Inject(method = "m_9366_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfBatchStart(CallbackInfo ci) {
		PerfLight.batchStart(this);
	}

	@Inject(method = "m_9366_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfBatchEnd(CallbackInfo ci) {
		PerfLight.batchEnd(this);
	}

	@Inject(method = "m_9317_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfTask(CallbackInfo ci) {
		PerfLight.task(this);
	}
}
