// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T4 game render hooks (perf.md 3.11): GameRenderer.render (m_109093_) as a context with its profiler sections, the
 * screen (ForgeHooksClient.drawScreen) and the loading overlay (Overlay.render m_6305_) as measured parts;
 * GameRenderer.renderLevel (m_109089_) as the world render context. Immersive Portals redirects render's call to
 * renderLevel and calls it itself (once per portal view), so the context comes from renderLevel's HEAD and RETURN.
 */
@Mixin(value = GameRenderer.class, priority = 1500, remap = false)
public abstract class GameRendererFramePerfMixin {
	private static final String PUSH = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6180_(Ljava/lang/String;)V";
	private static final String POP_PUSH = "Lnet/minecraft/util/profiling/ProfilerFiller;m_6182_(Ljava/lang/String;)V";
	private static final String POP = "Lnet/minecraft/util/profiling/ProfilerFiller;m_7238_()V";
	private static final String SCREEN = "Lnet/minecraftforge/client/ForgeHooksClient;drawScreen(Lnet/minecraft/client/gui/screens/Screen;Lcom/mojang/blaze3d/vertex/PoseStack;IIF)V";
	private static final String OVERLAY = "Lnet/minecraft/client/gui/screens/Overlay;m_6305_(Lcom/mojang/blaze3d/vertex/PoseStack;IIF)V";

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfGameStart(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.contextStart(PerfFrames.C_GAME, PerfFrames.H_GAME);
	}

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfGameEnd(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.contextEnd(PerfFrames.C_GAME);
	}

	@ModifyArg(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = PUSH, remap = false))
	private String creativecommon$perfGamePush(String name) {
		PerfFrames.push(name, PerfFrames.H_GAME_SECTIONS);
		return name;
	}

	@ModifyArg(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP_PUSH, remap = false))
	private String creativecommon$perfGamePopPush(String name) {
		PerfFrames.popPush(name, PerfFrames.H_GAME_SECTIONS);
		return name;
	}

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP, remap = false))
	private void creativecommon$perfGamePop(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.pop(PerfFrames.H_GAME_SECTIONS);
	}

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = SCREEN, remap = false))
	private void creativecommon$perfScreenStart(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.partStart(PerfFrames.SCREEN, PerfFrames.H_SCREEN);
	}

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = SCREEN, shift = At.Shift.AFTER, remap = false))
	private void creativecommon$perfScreenEnd(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.partEnd(PerfFrames.SCREEN);
	}

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = OVERLAY, remap = false))
	private void creativecommon$perfOverlayStart(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.partStart(PerfFrames.OVERLAY, PerfFrames.H_OVERLAY);
	}

	@Inject(method = "m_109093_", remap = false, require = 0, at = @At(value = "INVOKE", target = OVERLAY, shift = At.Shift.AFTER, remap = false))
	private void creativecommon$perfOverlayEnd(float partial, long nanos, boolean level, CallbackInfo ci) {
		PerfFrames.partEnd(PerfFrames.OVERLAY);
	}

	@Inject(method = "m_109089_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfWorldStart(float partial, long nanos, PoseStack pose, CallbackInfo ci) {
		PerfFrames.contextStart(PerfFrames.C_WORLD, PerfFrames.H_WORLD);
	}

	@Inject(method = "m_109089_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfWorldEnd(float partial, long nanos, PoseStack pose, CallbackInfo ci) {
		PerfFrames.contextEnd(PerfFrames.C_WORLD);
	}

	@ModifyArg(method = "m_109089_", remap = false, require = 0, at = @At(value = "INVOKE", target = PUSH, remap = false))
	private String creativecommon$perfWorldPush(String name) {
		PerfFrames.push(name, PerfFrames.H_WORLD_SECTIONS);
		return name;
	}

	@ModifyArg(method = "m_109089_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP_PUSH, remap = false))
	private String creativecommon$perfWorldPopPush(String name) {
		PerfFrames.popPush(name, PerfFrames.H_WORLD_SECTIONS);
		return name;
	}

	@Inject(method = "m_109089_", remap = false, require = 0, at = @At(value = "INVOKE", target = POP, remap = false))
	private void creativecommon$perfWorldPop(float partial, long nanos, PoseStack pose, CallbackInfo ci) {
		PerfFrames.pop(PerfFrames.H_WORLD_SECTIONS);
	}
}
