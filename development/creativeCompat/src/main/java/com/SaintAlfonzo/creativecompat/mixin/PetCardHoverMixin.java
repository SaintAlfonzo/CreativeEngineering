// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.PetCardView;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A hovered pet name shows the pet's card ({@code m_96570_} is renderComponentHoverEffect). */
@Mixin(value = Screen.class, remap = false)
public abstract class PetCardHoverMixin {

	@Inject(method = "m_96570_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$petCard(PoseStack pose, Style style, int x, int y, CallbackInfo ci) {
		if (PetCardView.hover((Screen) (Object) this, pose, style, x, y)) ci.cancel();
	}
}
