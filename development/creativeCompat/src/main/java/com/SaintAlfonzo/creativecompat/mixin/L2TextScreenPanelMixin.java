// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.WoodPanel;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The Attributes tab (L2 Library 1.9.7, nested in Fruits Delight) draws a plain gray panel texture; here the Engineer's
 * wood panel takes its place (creative-compat-publish #44). The text color is {@link L2AttributeScreenMixin}'s. SRG:
 * m_6305_ = render, m_93228_ = blit.
 */
@Pseudo
@Mixin(targets = "dev.xkmc.l2library.base.tabs.contents.BaseTextScreen", remap = false)
public abstract class L2TextScreenPanelMixin {

	@Redirect(method = "m_6305_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Ldev/xkmc/l2library/base/tabs/contents/BaseTextScreen;m_93228_(Lcom/mojang/blaze3d/vertex/PoseStack;IIIIII)V"))
	private void creativecompat$woodPanel(@org.spongepowered.asm.mixin.injection.Coerce Object screen, PoseStack pose, int x, int y,
			int u, int v, int w, int h) {
		WoodPanel.draw(pose, x, y, w, h);
	}
}
