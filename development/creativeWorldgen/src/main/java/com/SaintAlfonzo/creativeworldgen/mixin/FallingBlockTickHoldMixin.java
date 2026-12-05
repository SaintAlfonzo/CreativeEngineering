// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.GeneratedFallingBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * {@code FallingBlock.tick} (m_213897_), the scheduled tick that spawns the falling entity. Skipped where the
 * position does not tick entities ({@link GeneratedFallingBlocks#holdTick}): the block stays put, and the next
 * neighbor update in an entity-ticking chunk schedules the fall again (pack/server #25).
 */
@Mixin(value = FallingBlock.class, remap = false)
public abstract class FallingBlockTickHoldMixin {

	@Inject(method = "m_213897_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeengineering$holdOutsideEntityTicking(BlockState state, ServerLevel level, BlockPos pos,
															  RandomSource random, CallbackInfo ci) {
		if (GeneratedFallingBlocks.holdTick(level, pos)) ci.cancel();
	}
}
