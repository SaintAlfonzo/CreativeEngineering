// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLight;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** T3 deep perf hook (perf.md 3.10): the block a Level.setBlock (m_6933_) placed when it queues a light check (m_7174_). */
@Mixin(value = Level.class, remap = false)
public abstract class LevelLightCausePerfMixin {
	@Inject(method = "m_6933_", remap = false, require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/lighting/LevelLightEngine;m_7174_(Lnet/minecraft/core/BlockPos;)V"))
	private void creativecommon$perfLightCause(BlockPos pos, BlockState state, int flags, int recursion, CallbackInfoReturnable<Boolean> cir) {
		PerfLight.cause((Level) (Object) this, state);
	}
}
