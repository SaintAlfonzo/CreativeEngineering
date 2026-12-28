// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin.cc;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativeengineering.create6.cc.ComputerParts;
import com.simibubi.create.content.trains.signal.SignalBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A train signal with a computer takes neither redstone nor a wrench's mode change (#225). */
@Mixin(value = SignalBlock.class, remap = false)
public abstract class SignalBlockMixin {
	@Inject(method = "m_6861_", at = @At("HEAD"), cancellable = true) // neighborChanged
	private void creativeengineering$redstone(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving, CallbackInfo ci) {
		if (!level.isClientSide && ComputerParts.attached(level.getBlockEntity(pos))) ci.cancel();
	}

	@Inject(method = "m_213897_", at = @At("HEAD"), cancellable = true) // tick
	private void creativeengineering$tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (ComputerParts.attached(level.getBlockEntity(pos))) ci.cancel();
	}

	@Inject(method = "onWrenched", at = @At("HEAD"), cancellable = true)
	private void creativeengineering$wrench(BlockState state, UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
		Level level = context.getLevel();
		if (level.isClientSide || !ComputerParts.attached(level.getBlockEntity(context.getClickedPos()))) return;
		if (context.getPlayer() != null) context.getPlayer().displayClientMessage(Component.translatable("creativeengineering.computer.signal_mode"), true);
		cir.setReturnValue(InteractionResult.SUCCESS);
	}
}
