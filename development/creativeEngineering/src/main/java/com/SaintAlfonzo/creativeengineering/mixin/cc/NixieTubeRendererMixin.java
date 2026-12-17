// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeengineering.create6.cc.NixieSignalRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlockEntity;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeRenderer;

import net.minecraft.client.renderer.MultiBufferSource;

/** A program's lamps in place of the train signal's (#225, setSignal). */
@Mixin(value = NixieTubeRenderer.class, remap = false)
public abstract class NixieTubeRendererMixin {
	@Inject(method = "renderAsSignal", at = @At("HEAD"), cancellable = true)
	private void creativeengineering$lamps(NixieTubeBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay,
			CallbackInfo ci) {
		if (NixieSignalRenderer.render(be, partialTicks, ms, buffer, light)) ci.cancel();
	}
}
