// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeoxidation.mixin;

import com.SaintAlfonzo.creativeoxidation.ConversionStage;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Create's pipe swaps (wrench, encase) keep the stage and wax ({@link ConversionStage}). */
@Mixin(value = FluidTransportBehaviour.class, remap = false)
public abstract class FluidTransportBehaviourMixin {
	@Inject(method = "cacheFlows", at = @At("HEAD"), remap = false)
	private static void creativeoxidation$remember(LevelAccessor world, BlockPos pos, CallbackInfo ci) {
		if (world instanceof Level level) ConversionStage.remember(level, pos);
	}

	@Inject(method = "loadFlows", at = @At("TAIL"), remap = false)
	private static void creativeoxidation$restore(LevelAccessor world, BlockPos pos, CallbackInfo ci) {
		if (world instanceof Level level) ConversionStage.restore(level, pos);
	}
}
