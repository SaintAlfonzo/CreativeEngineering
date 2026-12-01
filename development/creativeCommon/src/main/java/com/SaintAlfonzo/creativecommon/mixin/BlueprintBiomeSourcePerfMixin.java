// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 perf hook (perf.md 3.10): Blueprint's ModdedBiomeSource.getNoiseBiome (m_203407_), which wraps the vanilla source
 * (its slice lookup plus the original call). Gated on Blueprint in CommonMixinPlugin.
 */
@Mixin(targets = "com.teamabnormals.blueprint.common.world.modification.ModdedBiomeSource", remap = false)
public abstract class BlueprintBiomeSourcePerfMixin {
	@Inject(method = "m_203407_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfBiomeStart(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
		PerfGen.biomeStart(this);
	}

	@Inject(method = "m_203407_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfBiomeEnd(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
		PerfGen.biomeEnd(this);
	}
}
