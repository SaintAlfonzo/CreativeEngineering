// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T4 per-type entity render time (perf.md 3.11): EntityRenderDispatcher.render (m_114384_), counted when the call
 * completes, timed at the stride (every call at the deep level). Priority 1500: Entity Culling cancels culled
 * entities earlier (in LevelRenderer.renderEntity) and Immersive Portals redirects that call, both before this one.
 */
@Mixin(value = EntityRenderDispatcher.class, priority = 1500, remap = false)
public abstract class EntityRenderFramePerfMixin {
	@Inject(method = "m_114384_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfRenderStart(Entity entity, double x, double y, double z, float yaw, float partial,
			com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, CallbackInfo ci) {
		PerfFrames.rendererStart(PerfFrames.K_ENTITY, entity);
	}

	@Inject(method = "m_114384_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfRenderEnd(Entity entity, double x, double y, double z, float yaw, float partial,
			com.mojang.blaze3d.vertex.PoseStack pose, net.minecraft.client.renderer.MultiBufferSource buffers, int light, CallbackInfo ci) {
		PerfFrames.rendererEnd(PerfFrames.K_ENTITY, entity.getType(), entity, this);
	}
}
