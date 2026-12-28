package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.PortalVertexState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.render.MyRenderHelper;

/** The screen-filling triangle of a portal, drawn with the same vertex state as its area (DhPortalAreaVertexStateMixin). */
@Mixin(value = MyRenderHelper.class, remap = false)
public class DhPortalScreenVertexStateMixin {

	@Inject(method = "renderScreenTriangle(IIII)V", at = @At("HEAD"), remap = false, require = 1)
	private static void creativecompat$bindOwnVertexState(CallbackInfo ci) {
		PortalVertexState.bindTriangles();
	}
}
