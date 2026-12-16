// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.SaintAlfonzo.creativeatmosphere.temperature.Freezing;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Water freezing (plan_cold_sweat.md 2.12 and 11.5, rows temperature #17, #84; {@link Freezing#onRandomTick}): an ice
 * block's random tick (BlockStateBase.randomTick, {@code m_222972_}) thaws ice touching water above its place's edge;
 * skips the ice's own tick when it thawed. Freezing itself runs on water's random tick (WaterRandomTickMixin). Runs
 * after {@code MeltingBlockStateMixin} (which cancels first when the ice melted). Other blocks pay one identity compare.
 */
@Mixin(value = BlockBehaviour.BlockStateBase.class, remap = false, priority = 1100)
public abstract class WaterFreezeBlockStateMixin {

	@Inject(method = "m_222972_", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private void creativeatmosphere$freezeRandomTick(ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
		if (Freezing.onRandomTick((BlockState) (Object) this, level, pos, random)) ci.cancel();
	}
}
