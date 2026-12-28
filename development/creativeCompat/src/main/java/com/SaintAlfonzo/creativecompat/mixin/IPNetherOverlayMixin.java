// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.portals.NetherPortalView;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import qouteall.imm_ptl.core.portal.PortalLike;
import qouteall.imm_ptl.core.render.OverlayRendering;

/**
 * Closed Nether portals draw the starry layer before the purple sheet (portals/NetherPortalView, tnt-and-portal #42). At the
 * head of {@code onRenderPortalEntity}, so it is drawn also with shader packs, where IP 2.3.7 returns before the sheet.
 */
@Mixin(value = OverlayRendering.class, remap = false)
public abstract class IPNetherOverlayMixin {

	@Inject(method = "onRenderPortalEntity", at = @At("HEAD"), remap = false, require = 1)
	private static void creativecompat$stars(PortalLike portal, PoseStack pose, MultiBufferSource buffers, CallbackInfo ci) {
		if (NetherPortalView.closed(portal)) NetherPortalView.drawStars(portal, pose, buffers);
	}
}
