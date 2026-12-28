// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecompat.mobs.FeederFood;
import com.github.alexthe666.alexsmobs.block.BlockHummingbirdFeeder;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The hummingbird feeder takes every sweetener ({@link FeederFood}), where Alex's Mobs asks for sugar only, and gives the
 * bottle of honey and of water back ({@code useItem} kept the water's).
 */
@Mixin(value = BlockHummingbirdFeeder.class, remap = false)
public abstract class AmHummingbirdFeederMixin {

	@Shadow(remap = false) @Final
	public static IntegerProperty CONTENTS;

	@Inject(method = "m_6227_", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$sweeteners(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
			BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack stack = player.getItemInHand(hand);
		int contents = FeederFood.fill(state.getValue(CONTENTS), stack);
		if (contents < 0) return;
		FeederFood.take(player, stack);
		level.setBlockAndUpdate(pos, state.setValue(CONTENTS, contents));
		cir.setReturnValue(InteractionResult.SUCCESS);
	}

	@Inject(method = "useItem", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$bottleBack(Player player, ItemStack stack, CallbackInfo ci) {
		FeederFood.take(player, stack);
		ci.cancel();
	}
}
