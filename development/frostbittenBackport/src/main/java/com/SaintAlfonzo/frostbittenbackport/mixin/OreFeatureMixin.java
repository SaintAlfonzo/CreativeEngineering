// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.frostbittenbackport.mixin;

import com.SaintAlfonzo.frostbittenbackport.worldgen.rule.FBRuleTests;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Records the position an ore target is tested at, for the {@code height_match} rule test (row {@code creative-split #8}). */
@Mixin(OreFeature.class)
public abstract class OreFeatureMixin {
	@Inject(method = "canPlaceOre", at = @At("HEAD"))
	private static void frostbittenbackport$pos(BlockState state, Function<BlockPos, BlockState> getter, RandomSource random,
			OreConfiguration config, OreConfiguration.TargetBlockState target, BlockPos.MutableBlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		FBRuleTests.ORE_POS.set(pos);
	}

	@Inject(method = "canPlaceOre", at = @At("RETURN"))
	private static void frostbittenbackport$clear(BlockState state, Function<BlockPos, BlockState> getter, RandomSource random,
			OreConfiguration config, OreConfiguration.TargetBlockState target, BlockPos.MutableBlockPos pos, CallbackInfoReturnable<Boolean> cir) {
		FBRuleTests.ORE_POS.remove();
	}
}
