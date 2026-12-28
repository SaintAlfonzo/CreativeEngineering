// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.dyeing.BlockSwap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * While {@link BlockSwap} changes a block's color, the block at that place neither runs its removal code (BlockStateBase
 * .onRemove, {@code m_60753_}) nor the new one its placing code (onPlace, {@code m_60696_}). The chunk then finds the
 * block entity still there and keeps it. Hooked at the block state, so it holds for every block class; any other block
 * change pays one static field read.
 */
@Mixin(value = BlockBehaviour.BlockStateBase.class, remap = false)
public abstract class BlockStateSwapMixin {

	@Inject(method = "m_60753_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$keepContents(Level level, BlockPos pos, BlockState now, boolean moving, CallbackInfo ci) {
		if (BlockSwap.skips(level, pos)) ci.cancel();
	}

	@Inject(method = "m_60696_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativecompat$notPlaced(Level level, BlockPos pos, BlockState old, boolean moving, CallbackInfo ci) {
		if (BlockSwap.skips(level, pos)) ci.cancel();
	}
}
