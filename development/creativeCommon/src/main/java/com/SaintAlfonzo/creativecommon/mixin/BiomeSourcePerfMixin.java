// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 perf hook (perf.md 3.10): biome source lookups (getNoiseBiome(int, int, int, Climate.Sampler), m_203407_) of the
 * vanilla multi-noise and End sources. Blueprint's wrapping source has its own mixin; only the outermost call counts.
 */
@Mixin(value = {MultiNoiseBiomeSource.class, TheEndBiomeSource.class}, remap = false)
public abstract class BiomeSourcePerfMixin {
	@Inject(method = "m_203407_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfBiomeStart(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
		PerfGen.biomeStart(this);
	}

	@Inject(method = "m_203407_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfBiomeEnd(int x, int y, int z, Climate.Sampler sampler, CallbackInfoReturnable<Holder<Biome>> cir) {
		PerfGen.biomeEnd(this);
	}
}
