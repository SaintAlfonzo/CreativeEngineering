// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeframes.mixin;

import com.SaintAlfonzo.creativeframes.FrameExtras;
import com.SaintAlfonzo.creativeframes.convert.FrameConverter;
import com.SaintAlfonzo.creativeframes.tools.FrameTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A copycat fence, wall, pane or stairs locked with the Framed Key keeps its shape when a neighbor changes (plan CF48). m_60728_ = updateShape. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class CopycatLockMixin {

	@Inject(method = "m_60728_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeframes$locked(Direction side, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos,
			CallbackInfoReturnable<BlockState> cir) {
		BlockState state = (BlockState) (Object) this;
		if (!FrameTools.lockable(state.getBlock()) || !FrameExtras.get(level.getBlockEntity(pos), FrameConverter.LOCKED)) return;
		if (state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED))
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		cir.setReturnValue(state);
	}
}
