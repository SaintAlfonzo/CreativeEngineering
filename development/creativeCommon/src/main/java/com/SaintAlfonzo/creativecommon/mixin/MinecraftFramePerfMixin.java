// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T4 frame hooks (perf.md 3.11): one frame = Minecraft.runTick (m_91383_); its profiler sections, the buffer swap
 * (Window.updateDisplay m_85435_) and the frame limiter (RenderSystem.limitDisplayFPS m_69830_) as measured parts; the
 * client tick (Minecraft.tick m_91398_) as a context with its sections. Priority 1500: after Rubidium, Immersive Portals
 * and the other default-priority mixins on these methods. Every hook is require = 0; one that never ran shows in
 * ClientHooks and /cdevperf status.
 */
@Mixin(value = Minecraft.class, priority = 1500, remap = false)
public abstract class MinecraftFramePerfMixin {
	private static final String PUSH = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6180_(Ljava/lang/String;)V";
	private static final String POP_PUSH = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6182_(Ljava/lang/String;)V";
	private static final String POP = "Lnet/minecraft/util/profiling/ProfilerFiller;m_7238_()V";
	private static final String SWAP = "Lcom/mojang/blaze3d/platform/Window;m_85435_()V";
	private static final String LIMIT = "Lcom/mojang/blaze3d/systems/RenderSystem;m_69830_(I)V";

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfFrameStart(boolean tick, CallbackInfo ci) {
		PerfFrames.frameStart();
	}

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfFrameEnd(boolean tick, CallbackInfo ci) {
		PerfFrames.frameEnd();
	}

	@ModifyArg(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = PUSH, remap = false))
	private String creativecommon$perfFramePush(String name) {
		PerfFrames.push(name, PerfFrames.H_FRAME_SECTIONS);
		return name;
	}

	@ModifyArg(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP_PUSH, remap = false))
	private String creativecommon$perfFramePopPush(String name) {
		PerfFrames.popPush(name, PerfFrames.H_FRAME_SECTIONS);
		return name;
	}

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP, remap = false))
	private void creativecommon$perfFramePop(boolean tick, CallbackInfo ci) {
		PerfFrames.pop(PerfFrames.H_FRAME_SECTIONS);
	}

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = SWAP, remap = false))
	private void creativecommon$perfSwapStart(boolean tick, CallbackInfo ci) {
		PerfFrames.partStart(PerfFrames.SWAP, PerfFrames.H_SWAP);
	}

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = SWAP, shift = At.Shift.AFTER, remap = false))
	private void creativecommon$perfSwapEnd(boolean tick, CallbackInfo ci) {
		PerfFrames.partEnd(PerfFrames.SWAP);
	}

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = LIMIT, remap = false))
	private void creativecommon$perfLimitStart(boolean tick, CallbackInfo ci) {
		PerfFrames.partStart(PerfFrames.FPS_LIMIT, PerfFrames.H_FPS_LIMIT);
	}

	@Inject(method = "m_91383_", remap = false, require = 0, at = @At(value = "INVOKE", target = LIMIT, shift = At.Shift.AFTER, remap = false))
	private void creativecommon$perfLimitEnd(boolean tick, CallbackInfo ci) {
		PerfFrames.partEnd(PerfFrames.FPS_LIMIT);
	}

	@Inject(method = "m_91398_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfTickStart(CallbackInfo ci) {
		PerfFrames.contextStart(PerfFrames.C_TICK, PerfFrames.H_TICK);
	}

	@Inject(method = "m_91398_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfTickEnd(CallbackInfo ci) {
		PerfFrames.contextEnd(PerfFrames.C_TICK);
	}

	@ModifyArg(method = "m_91398_", remap = false, require = 0, at = @At(value = "INVOKE", target = PUSH, remap = false))
	private String creativecommon$perfTickPush(String name) {
		PerfFrames.push(name, PerfFrames.H_TICK_SECTIONS);
		return name;
	}

	@ModifyArg(method = "m_91398_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP_PUSH, remap = false))
	private String creativecommon$perfTickPopPush(String name) {
		PerfFrames.popPush(name, PerfFrames.H_TICK_SECTIONS);
		return name;
	}

	@Inject(method = "m_91398_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP, remap = false))
	private void creativecommon$perfTickPop(CallbackInfo ci) {
		PerfFrames.pop(PerfFrames.H_TICK_SECTIONS);
	}
}
