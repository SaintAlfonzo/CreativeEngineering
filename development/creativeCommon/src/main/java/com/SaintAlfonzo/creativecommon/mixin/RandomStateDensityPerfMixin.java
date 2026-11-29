// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfDensity;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * T3 deep perf hook, launch switch (perf.md 3.10): RandomState wires the noise router once per level at level load
 * (NoiseRouter.mapAll, m_224412_, in its constructor). With -Dcreativecommon.perf.densityFunctions=true its visitor is
 * marked, so {@link HolderHolderPerfMixin} wraps each named density function while the names still exist.
 */
@Mixin(value = RandomState.class, remap = false)
public abstract class RandomStateDensityPerfMixin {
	@ModifyArg(method = "<init>", remap = false, require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/levelgen/NoiseRouter;m_224412_(Lnet/minecraft/world/level/levelgen/DensityFunction$Visitor;)"
					+ "Lnet/minecraft/world/level/levelgen/NoiseRouter;"))
	private DensityFunction.Visitor creativecommon$perfDensityVisitor(DensityFunction.Visitor visitor) {
		return PerfDensity.visitor(visitor);
	}
}
