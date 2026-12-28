// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.corpse.BareStray;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.StrayClothingLayer;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A stray risen from a frozen corpse is drawn without its clothes ({@link BareStray}; corpse/FrozenCorpses). Client
 * only, applied only with the Corpse mod (CompatMixinPlugin). SRG names, remap = false.
 */
@Mixin(value = StrayClothingLayer.class, remap = false)
public abstract class StrayClothingBareMixin {

	@Inject(method = "m_6494_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/Mob;FFFFFF)V",
			at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$bare(PoseStack pose, MultiBufferSource buffers, int light, Mob mob, float limbSwing,
			float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		if (mob instanceof BareStray bare && bare.creativecompat$bare()) ci.cancel();
	}
}
