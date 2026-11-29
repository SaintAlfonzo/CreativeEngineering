// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T4 per-type block entity render time (perf.md 3.11): BlockEntityRenderDispatcher.render (m_112267_), reached from
 * vanilla's loop and from Rubidium's SodiumWorldRenderer.renderTileEntities alike. Counted when the call completes:
 * Entity Culling and Immersive Portals cancel at its HEAD (priority 1000, before this hook), so culled block entities
 * are not counted. Flywheel-instanced block entities (Create) never come here: their time is in Flywheel's listeners.
 */
@Mixin(value = BlockEntityRenderDispatcher.class, priority = 1500, remap = false)
public abstract class BlockEntityRenderFramePerfMixin {
	@Inject(method = "m_112267_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfRenderStart(BlockEntity be, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
			net.minecraft.client.renderer.MultiBufferSource buffers, CallbackInfo ci) {
		PerfFrames.rendererStart(PerfFrames.K_BLOCK_ENTITY, be);
	}

	@Inject(method = "m_112267_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfRenderEnd(BlockEntity be, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
			net.minecraft.client.renderer.MultiBufferSource buffers, CallbackInfo ci) {
		PerfFrames.rendererEnd(PerfFrames.K_BLOCK_ENTITY, be.getType(), be, this);
	}
}
