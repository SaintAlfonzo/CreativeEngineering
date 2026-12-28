// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativecompat.compat.ThickIcicleBase;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The thick icicle's attached base (CS-88, row {@code temperature #87}; {@link ThickIcicleBase}): PointedDripstoneBlock's
 * createBlockStateDefinition ({@code m_7926_}, TAIL) adds {@code attached} when the block being built is Immersive
 * Weathering's icicle (it inherits this method); pointed dripstone keeps its states. Runs while blocks register.
 */
@Mixin(value = PointedDripstoneBlock.class, remap = false)
public abstract class IwIcicleBaseStateMixin {

	@Inject(method = "m_7926_", at = @At("TAIL"), remap = false)
	private void creativecompat$attachedState(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
		if (ThickIcicleBase.isThick(this)) builder.add(BlockStateProperties.ATTACHED);
	}
}
