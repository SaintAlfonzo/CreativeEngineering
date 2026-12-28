// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.client.PlacementPreview;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xfacthd.framedblocks.client.render.GhostBlockRenderer;

/** FramedBlocks' preview shows the second piece in its place, and nothing while Create previews a row. */
@Mixin(value = GhostBlockRenderer.class, remap = false)
public abstract class PlacementPreviewMixin {

	@Shadow
	private static ModelData MODEL_DATA;

	@Shadow
	private static void doRenderGhostBlock(PoseStack pose, MultiBufferSource.BufferSource buffers, BlockPos pos, BlockState state, ModelData data) {
		throw new AssertionError();
	}

	@Inject(method = "tryDrawGhostBlock", at = @At("HEAD"), cancellable = true)
	private static void creativeframes$instead(PoseStack pose, CallbackInfo ci) {
		PlacementPreview.Instead instead = PlacementPreview.instead();
		if (instead == null) return;
		ci.cancel();
		if (instead.state() != null) doRenderGhostBlock(pose, Minecraft.getInstance().renderBuffers().bufferSource(), instead.pos(), instead.state(), MODEL_DATA);
	}
}
