// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.client.PerfFramesClient;
import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T4 level render hooks (perf.md 3.11): LevelRenderer.renderLevel (m_109599_) as a context; its profiler sections
 * (light updates, culling, sky, terrain setup, compile chunks, terrain, entities, block entities, particles, clouds,
 * weather, ...) are the render stages; each renderChunkLayer (m_172993_) call is a measured part named after its layer.
 * The layer is timed around the call in renderLevel, not inside renderChunkLayer: Rubidium overwrites that method and
 * Distant Horizons can cancel it at HEAD, while the call itself stays. What other mods run inside renderChunkLayer
 * (Distant Horizons' LOD pass at its HEAD, Flywheel's RenderLayerEvent at its TAIL) is inside the layer's time.
 */
@Mixin(value = LevelRenderer.class, priority = 1500, remap = false)
public abstract class LevelRendererFramePerfMixin {
	private static final String PUSH = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6180_(Ljava/lang/String;)V";
	private static final String POP_PUSH = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6182_(Ljava/lang/String;)V";
	private static final String POP = "Lnet/minecraft/util/profiling/ProfilerFiller;m_7238_()V";
	private static final String LAYER = "Lnet/minecraft/client/renderer/LevelRenderer;m_172993_(Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/PoseStack;DDDLcom/mojang/math/Matrix4f;)V";

	@Inject(method = "m_109599_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfLevelStart(CallbackInfo ci) {
		PerfFrames.contextStart(PerfFrames.C_LEVEL, PerfFrames.H_LEVEL);
	}

	@Inject(method = "m_109599_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfLevelEnd(CallbackInfo ci) {
		PerfFrames.contextEnd(PerfFrames.C_LEVEL);
	}

	@ModifyArg(method = "m_109599_", remap = false, require = 0, at = @At(value = "INVOKE", target = PUSH, remap = false))
	private String creativecommon$perfLevelPush(String name) {
		PerfFrames.push(name, PerfFrames.H_LEVEL_SECTIONS);
		return name;
	}

	@ModifyArg(method = "m_109599_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP_PUSH, remap = false))
	private String creativecommon$perfLevelPopPush(String name) {
		PerfFrames.popPush(name, PerfFrames.H_LEVEL_SECTIONS);
		return name;
	}

	@Inject(method = "m_109599_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP, remap = false))
	private void creativecommon$perfLevelPop(CallbackInfo ci) {
		PerfFrames.pop(PerfFrames.H_LEVEL_SECTIONS);
	}

	@ModifyArg(method = "m_109599_", remap = false, require = 0, index = 0, at = @At(value = "INVOKE", target = LAYER, remap = false))
	private RenderType creativecommon$perfLayerStart(RenderType type) {
		PerfFrames.partStart(PerfFramesClient.layerName(type), PerfFrames.H_LAYERS);
		return type;
	}

	@Inject(method = "m_109599_", remap = false, require = 0, at = @At(value = "INVOKE", target = LAYER, shift = At.Shift.AFTER, remap = false))
	private void creativecommon$perfLayerEnd(CallbackInfo ci) {
		PerfFrames.layerEnd();
	}
}
