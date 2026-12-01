// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfDensity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.OreVeinifier;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 deep perf hook (perf.md 3.10): the ore vein filler, the lambda OreVeinifier.create returns (lambda$create$0,
 * SRG m_209660_), run once per block of the noise fill.
 */
@Mixin(value = OreVeinifier.class, remap = false)
public abstract class OreVeinPerfMixin {
	private static final String FILLER = "m_209660_(Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/block/state/BlockState;"
			+ "Lnet/minecraft/world/level/levelgen/PositionalRandomFactory;Lnet/minecraft/world/level/levelgen/DensityFunction;"
			+ "Lnet/minecraft/world/level/levelgen/DensityFunction;Lnet/minecraft/world/level/levelgen/DensityFunction$FunctionContext;)"
			+ "Lnet/minecraft/world/level/block/state/BlockState;";

	@Inject(method = FILLER, remap = false, require = 0, at = @At("HEAD"))
	private static void creativecommon$perfOreStart(DensityFunction toggle, BlockState empty, PositionalRandomFactory random, DensityFunction ridged,
			DensityFunction gap, DensityFunction.FunctionContext ctx, CallbackInfoReturnable<BlockState> cir) {
		PerfDensity.partStart(PerfDensity.PART_ORE);
	}

	@Inject(method = FILLER, remap = false, require = 0, at = @At("RETURN"))
	private static void creativecommon$perfOreEnd(DensityFunction toggle, BlockState empty, PositionalRandomFactory random, DensityFunction ridged,
			DensityFunction gap, DensityFunction.FunctionContext ctx, CallbackInfoReturnable<BlockState> cir) {
		PerfDensity.partEnd(PerfDensity.PART_ORE);
	}
}
