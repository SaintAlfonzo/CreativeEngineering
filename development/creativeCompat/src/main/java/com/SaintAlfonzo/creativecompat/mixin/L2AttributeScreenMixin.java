// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.WoodPanel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The Attributes tab's lines (L2 Library's AttributeScreen) in a color that reads on the wood panel; the mod draws them
 * black (creative-compat-publish #44). SRG: m_6305_ = render, m_92889_ = Font.draw(PoseStack, Component, float, float, int).
 */
@Pseudo
@Mixin(targets = "dev.xkmc.l2library.base.tabs.contents.AttributeScreen", remap = false)
public abstract class L2AttributeScreenMixin {

	@ModifyArg(method = "m_6305_", index = 4, remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/client/gui/Font;m_92889_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/network/chat/Component;FFI)I"))
	private int creativecompat$lineColor(int black) {
		return WoodPanel.TEXT_COLOR;
	}
}
