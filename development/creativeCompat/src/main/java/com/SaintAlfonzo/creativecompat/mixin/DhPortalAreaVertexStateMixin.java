package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.PortalVertexState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.render.ViewAreaRenderer;

/**
 * Looking at a see-through portal with Distant Horizons killed the client under {@code nglDrawElements}: the portal's
 * area was drawn with no index buffer bound. Same cause as DhBlitVertexStateMixin. feature_writeup/fixes_compat.md 2.35.
 */
@Mixin(value = ViewAreaRenderer.class, remap = false)
public class DhPortalAreaVertexStateMixin {

	@Inject(method = "buildPortalViewAreaTrianglesBuffer", at = @At("HEAD"), remap = false, require = 1)
	private static void creativecompat$bindOwnVertexState(CallbackInfo ci) {
		PortalVertexState.bindTriangles();
	}
}
