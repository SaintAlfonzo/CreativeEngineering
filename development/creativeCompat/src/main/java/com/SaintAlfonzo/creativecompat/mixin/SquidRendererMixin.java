// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.mobs.SquidSize;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.entity.SquidRenderer;
import net.minecraft.world.entity.animal.Squid;

/** Smaller squid and glow squid models ({@link SquidSize}): scaled from the feet, before setupRotations (m_7523_) moves them. */
@Mixin(value = SquidRenderer.class, remap = false)
public abstract class SquidRendererMixin {

	@Inject(method = "m_7523_(Lnet/minecraft/world/entity/animal/Squid;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V", at = @At("HEAD"),
			require = 1, remap = false)
	private void creativeengineering$smaller(Squid squid, PoseStack pose, float age, float yaw, float partialTick, CallbackInfo ci) {
		float scale = SquidSize.scale(squid);
		if (scale != 1.0F) pose.scale(scale, scale, scale);
	}
}
