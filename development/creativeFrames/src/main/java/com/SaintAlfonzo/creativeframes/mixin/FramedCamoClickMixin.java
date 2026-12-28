// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xfacthd.framedblocks.api.block.FramedBlockEntity;

/** An empty framed block takes the click of any block it cannot hold; a copycat shape is placed next to it, as a framed one is. */
@Mixin(value = FramedBlockEntity.class, remap = false)
public abstract class FramedCamoClickMixin {

	@Inject(method = "setBlockCamo", at = @At("HEAD"), cancellable = true)
	private void creativeframes$placeCopycat(Player player, ItemStack stack, boolean secondary, CallbackInfoReturnable<InteractionResult> cir) {
		if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ICopycatBlock) cir.setReturnValue(InteractionResult.FAIL);
	}
}
