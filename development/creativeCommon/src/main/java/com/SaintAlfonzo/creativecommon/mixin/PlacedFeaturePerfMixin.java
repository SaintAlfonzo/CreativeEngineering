// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 perf hook (perf.md 3.10): top-level placed features of the features status (PlacedFeature.placeWithBiomeCheck,
 * m_226377_, called only by ChunkGenerator.applyBiomeDecoration). Creative Worldgen's ConfiguredFeature hooks sit
 * inside it, so their cancels count as this feature's time.
 */
@Mixin(value = PlacedFeature.class, remap = false)
public abstract class PlacedFeaturePerfMixin {
	@Inject(method = "m_226377_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfFeatureStart(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos pos,
			CallbackInfoReturnable<Boolean> cir) {
		PerfGen.featureStart((PlacedFeature) (Object) this, level);
	}

	@Inject(method = "m_226377_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfFeatureEnd(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos pos,
			CallbackInfoReturnable<Boolean> cir) {
		PerfGen.featureEnd((PlacedFeature) (Object) this, cir.getReturnValueZ());
	}
}
