// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.mixin;

import com.SaintAlfonzo.creativeequipment.backpackskin.BackpackSkins;
import com.SaintAlfonzo.creativeequipment.backpackskin.SkinContents;
import com.SaintAlfonzo.creativeequipment.backpackskin.SkinContentsRenderer;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.Block;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlockEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackBlockEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Placed skinned backpack: no tank fluid, battery charge or display item (their places belong to the backpack's own model);
 * the storage pot skin draws the contents instead.
 */
@Mixin(value = BackpackBlockEntityRenderer.class, remap = false)
public abstract class BackpackSkinRendererMixin {

	@Inject(method = "render(Lnet/p3pp3rf1y/sophisticatedbackpacks/backpack/BackpackBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V",
			at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeequipment$skin(BackpackBlockEntity backpack, float partialTick, PoseStack ps, MultiBufferSource buffer,
			int light, int overlay, CallbackInfo ci) {
		Block skin = BackpackSkins.getSkin(backpack.getBackpackWrapper().getBackpack());
		if (skin == null) return;
		if (BackpackSkins.showsContents(skin)) {
			SkinContentsRenderer.draw(((SkinContents.Holder) backpack).creativeequipment$skinContents(), backpack.getBlockPos(), ps, buffer,
					light, overlay);
		}
		ci.cancel();
	}
}
