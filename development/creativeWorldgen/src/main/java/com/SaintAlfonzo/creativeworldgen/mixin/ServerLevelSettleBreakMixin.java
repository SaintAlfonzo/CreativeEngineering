// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mixin;

import com.SaintAlfonzo.creativeworldgen.worldgen.FirstTickWater;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

/**
 * A block tick that settling water scheduled drops no items ({@link FirstTickWater#beginBlockTick}): HEAD and RETURN of
 * {@code ServerLevel.tickBlock} ({@code m_184112_}). Vanilla-class target, {@code remap = false}.
 */
@Mixin(value = ServerLevel.class, remap = false)
public abstract class ServerLevelSettleBreakMixin {

	@Inject(method = "m_184112_", at = @At("HEAD"), remap = false)
	private void creativeworldgen$beginSettleBreak(BlockPos pos, Block block, CallbackInfo ci) {
		FirstTickWater.beginBlockTick((ServerLevel) (Object) this, pos);
	}

	@Inject(method = "m_184112_", at = @At("RETURN"), remap = false)
	private void creativeworldgen$endSettleBreak(BlockPos pos, Block block, CallbackInfo ci) {
		FirstTickWater.endBlockTick();
	}
}
