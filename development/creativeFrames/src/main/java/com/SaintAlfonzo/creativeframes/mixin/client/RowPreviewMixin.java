// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin.client;

import com.SaintAlfonzo.creativeframes.client.PlacementPreview;
import com.simibubi.create.foundation.placement.PlacementHelpers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create previews no row where the click makes a double block, and FramedBlocks learns when a row is previewed. */
@Mixin(value = PlacementHelpers.class, remap = false)
public abstract class RowPreviewMixin {

	@Shadow
	private static BlockPos target;

	@Inject(method = "checkHelpers", at = @At("HEAD"), cancellable = true)
	private static void creativeframes$stackingFirst(CallbackInfo ci) {
		for (InteractionHand hand : InteractionHand.values()) if (PlacementPreview.stacking(hand) != null) ci.cancel();
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private static void creativeframes$tell(CallbackInfo ci) {
		PlacementPreview.row = target != null;
	}
}
