// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.client.TallDoorPreview;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xfacthd.framedblocks.api.ghost.GhostRenderBehaviour;
import xfacthd.framedblocks.client.render.GhostBlockRenderer;

/** FramedBlocks draws a preview in at most two parts; a tall door gets its third one (plan CF38). */
@Mixin(value = GhostBlockRenderer.class, remap = false)
public abstract class TallDoorPreviewMixin {

	@Shadow
	private static void drawGhostBlock(PoseStack pose, GhostRenderBehaviour behaviour, ItemStack stack, ItemStack proxied, BlockHitResult hit,
			BlockPlaceContext context, BlockState hitState, boolean secondPass) {
		throw new AssertionError();
	}

	@Inject(method = "drawGhostBlock", at = @At("TAIL"))
	private static void creativeframes$third(PoseStack pose, GhostRenderBehaviour behaviour, ItemStack stack, ItemStack proxied, BlockHitResult hit,
			BlockPlaceContext context, BlockState hitState, boolean secondPass, CallbackInfo ci) {
		if (!secondPass || !(behaviour instanceof TallDoorPreview tall) || tall.top) return;
		tall.top = true;
		try {
			drawGhostBlock(pose, behaviour, stack, proxied, hit, context, hitState, true);
		} finally {
			tall.top = false;
		}
	}
}
