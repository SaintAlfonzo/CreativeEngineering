// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepreview.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL43;
import org.lwjgl.opengl.GLCapabilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The same as Creative Common's mixin of this name: without it the game process never ends on NVIDIA drivers after quitting. */
@Mixin(value = RenderSystem.class, remap = false)
public class SyncGlDebugOutputMixin {
	@Inject(method = "m_69580_", at = @At("TAIL"))
	private static void creativepreview$syncGlDebugOutput(int debugVerbosity, boolean synchronous, CallbackInfo ci) {
		GLCapabilities caps = GL.getCapabilities();
		if (caps.OpenGL43 || caps.GL_KHR_debug) GL11.glEnable(GL43.GL_DEBUG_OUTPUT_SYNCHRONOUS);
	}
}
