// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.create;

import com.SaintAlfonzo.creativedelight.crops.WeedHarvest;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Create's harvester and weeds ({@link WeedHarvest}, crops #61): it harvests a weed at any age and leaves air, never a
 * replanted weed.
 */
@Mixin(value = HarvesterMovementBehaviour.class, remap = false)
public abstract class HarvesterWeedsMixin {

	@Inject(method = "isValidCrop", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativedelight$weedsAnyAge(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (WeedHarvest.isWeeds(state)) cir.setReturnValue(true);
	}

	@Inject(method = "cutCrop", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativedelight$weedsGone(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<BlockState> cir) {
		if (WeedHarvest.isWeeds(state)) cir.setReturnValue(Blocks.AIR.defaultBlockState());
	}
}
