// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.content.copycat.slope.CopycatSlopeBlock;
import com.simibubi.create.foundation.placement.PlacementOffset;
import com.simibubi.create.foundation.placement.PoleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Copycats+ goes on with a row of upside-down slopes by an upright one; the next slope takes the half of the clicked one. */
@Mixin(value = PoleHelper.class, remap = false)
public abstract class SlopeRowMixin {

	@Inject(method = "getOffset", at = @At("RETURN"))
	private void creativeframes$half(Player player, Level level, BlockState state, BlockPos pos, BlockHitResult hit, CallbackInfoReturnable<PlacementOffset> cir) {
		PlacementOffset offset = cir.getReturnValue();
		if (!offset.isSuccessful() || !CCBlocks.COPYCAT_SLOPE.has(state)) return;
		offset.withTransform(offset.getTransform().andThen(next -> CCBlocks.COPYCAT_SLOPE.has(next) ? next.setValue(CopycatSlopeBlock.HALF, state.getValue(CopycatSlopeBlock.HALF)) : next));
	}
}
