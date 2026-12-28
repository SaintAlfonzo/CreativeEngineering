package com.SaintAlfonzo.creativecompat.mixin;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Distant Horizons (3.0.2 and 3.4.1) binds its own vertex arrays and buffers with plain GL calls. Minecraft remembers which vertex
 * array and index buffer it bound last and skips binding them again, so after a change of dimension the blit of the
 * entity outline target could draw its quad with no index buffer: the driver read the indices from address 0 and the
 * client died (SIGSEGV under {@code nglDrawElements}). Before each blit the quad's own vertex array is bound with the
 * shared quad index buffer, and the remembered vertex array is dropped. feature_writeup/fixes_compat.md 2.35.
 */
@Mixin(RenderTarget.class)
public class DhBlitVertexStateMixin {

	/** The six indices of the one quad a blit draws. */
	private static final int QUAD_INDICES = 6;

	/** {@code _blitToScreen}. */
	@Inject(method = "m_83971_", at = @At("HEAD"), remap = false)
	private void creativecompat$bindOwnVertexState(int width, int height, boolean noBlend, CallbackInfo ci) {
		BufferUploader.reset();
		DefaultVertexFormat.POSITION_TEX_COLOR.getImmediateDrawVertexBuffer().bind();
		RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS).bind(QUAD_INDICES);
	}
}
