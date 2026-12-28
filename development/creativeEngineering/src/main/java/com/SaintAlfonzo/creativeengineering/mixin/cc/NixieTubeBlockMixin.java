// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativeengineering.create6.cc.NixieTubePeripheral;
import com.simibubi.create.content.redstone.nixieTube.NixieTubeBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Players do not write on or clear a row of tubes a computer writes on (#225). */
@Mixin(value = NixieTubeBlock.class, remap = false)
public abstract class NixieTubeBlockMixin {
	@Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true) // use
	private void creativeengineering$computer(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult ray,
			CallbackInfoReturnable<InteractionResult> cir) {
		if (NixieTubePeripheral.rowAttached(level, pos)) cir.setReturnValue(InteractionResult.PASS);
	}
}
