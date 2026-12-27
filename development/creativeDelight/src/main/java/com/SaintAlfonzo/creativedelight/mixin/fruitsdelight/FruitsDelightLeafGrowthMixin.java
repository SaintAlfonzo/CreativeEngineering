// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.fruitsdelight;

import com.SaintAlfonzo.creativedelight.trees.FruitTreeGrowth;
import com.SaintAlfonzo.creativedelight.trees.FruitTrees;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fruit trees keep growing ({@link FruitTreeGrowth}, alcohol/vineryport #28): Fruits Delight 0.5.11's three leaf classes (the peach overrides both methods without calling its parent's)
 * hand their random tick ({@code m_213898_}) to the growth check first, and natural leaves of a switched-on tree always
 * take random ticks ({@code isRandomlyTicking}, {@code m_6724_}).
 */
@Pseudo
@Mixin(targets = {"dev.xkmc.fruitsdelight.content.block.PassableLeavesBlock",
		"dev.xkmc.fruitsdelight.content.block.PeachLeavesBlock", "dev.xkmc.fruitsdelight.content.block.DurianLeavesBlock"}, remap = false)
public abstract class FruitsDelightLeafGrowthMixin {

	@Inject(method = "m_213898_", at = @At("HEAD"), remap = false, require = 1)
	private void creativedelight$growTree(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		FruitTreeGrowth.onLeafTick(state, level, pos, random);
	}

	@Inject(method = "m_6724_", at = @At("RETURN"), cancellable = true, remap = false, require = 1)
	private void creativedelight$leavesTick(BlockState state, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ() && FruitTrees.ticks(state)) cir.setReturnValue(true);
	}
}
