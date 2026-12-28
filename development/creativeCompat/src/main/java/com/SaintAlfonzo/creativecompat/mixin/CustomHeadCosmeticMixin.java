// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.client.CosmeticFitLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla's head layer draws any item in the head slot as an item on the head; a cosmetic Curios item with its own
 * renderer is drawn by client/CosmeticFitLayer instead (creative-compat-publish #55). Applied only with Curios
 * (CompatMixinPlugin). SRG: m_6494_ = render.
 */
@Mixin(value = CustomHeadLayer.class, remap = false)
public abstract class CustomHeadCosmeticMixin {

	@Inject(method = "m_6494_(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$ownRenderer(PoseStack pose, MultiBufferSource buffers, int light, LivingEntity entity,
			float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch,
			CallbackInfo ci) {
		if (CosmeticFitLayer.drawsHead(entity, entity.getItemBySlot(EquipmentSlot.HEAD))) ci.cancel();
	}
}
