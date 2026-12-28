// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.mixin;

import com.SaintAlfonzo.creativeengineering.electrified.Rows;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Electrified rows (TODO electrified-blocks #1, plan_shocked_electrified.md R97): a right-click on a block touches a live
 * row or pylon only when it reaches the block, a use the block or the item on it took, or a placement against it.
 * Brackets {@code ServerPlayerGameMode.useItemOn} ({@code m_7179_}) so {@link Rows} knows the clicked block and face and
 * the result.
 */
@Mixin(value = ServerPlayerGameMode.class, remap = false)
public abstract class ServerPlayerGameModeRowUseMixin {

	@Inject(method = "m_7179_", at = @At("HEAD"))
	private void creativeengineering$useStart(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		Rows.useStart(player, hit);
	}

	@Inject(method = "m_7179_", at = @At("RETURN"))
	private void creativeengineering$useEnd(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		Rows.useEnd(player, cir.getReturnValue());
	}
}
