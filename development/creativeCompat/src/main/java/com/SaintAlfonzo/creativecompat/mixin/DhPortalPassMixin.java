package com.SaintAlfonzo.creativecompat.mixin;

import com.seibel.distanthorizons.core.api.internal.ClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.render.context_management.PortalRendering;

/**
 * Immersive Portals draws the far side of a portal through a stencil mask. Distant Horizons draws its terrain into its
 * own frame buffer and puts it on the screen without that mask, so the far side's distant terrain covered the view
 * around the frame. Its four draw calls are skipped while a portal's far side is drawn; its render state is set again
 * on every chunk layer, so the player's own view is not touched. feature_writeup/fixes_compat.md 2.35.
 * Pseudo: client-only mod, may be removed.
 */
@Pseudo
@Mixin(value = ClientApi.class, remap = false)
public abstract class DhPortalPassMixin {

	@Inject(method = {"renderLods", "renderDeferredLodsForShaders", "renderFadeOpaque", "renderFadeTransparent"},
			at = @At("HEAD"), cancellable = true, remap = false, require = 4)
	private void creativecompat$notThroughPortals(CallbackInfo ci) {
		if (PortalRendering.isRendering()) ci.cancel();
	}
}
