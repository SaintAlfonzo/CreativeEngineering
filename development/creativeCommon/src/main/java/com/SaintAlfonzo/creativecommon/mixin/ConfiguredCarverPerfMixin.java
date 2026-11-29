// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

/** T3 perf hook (perf.md 3.10): configured carvers (ConfiguredWorldCarver.carve, m_224898_). */
@Mixin(value = ConfiguredWorldCarver.class, remap = false)
public abstract class ConfiguredCarverPerfMixin {
	@Inject(method = "m_224898_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfCarveStart(CarvingContext ctx, ChunkAccess chunk, Function<BlockPos, Holder<Biome>> biomes,
			RandomSource random, Aquifer aquifer, ChunkPos pos, CarvingMask mask, CallbackInfoReturnable<Boolean> cir) {
		PerfGen.carverStart((ConfiguredWorldCarver<?>) (Object) this, ctx);
	}

	@Inject(method = "m_224898_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfCarveEnd(CarvingContext ctx, ChunkAccess chunk, Function<BlockPos, Holder<Biome>> biomes,
			RandomSource random, Aquifer aquifer, ChunkPos pos, CarvingMask mask, CallbackInfoReturnable<Boolean> cir) {
		PerfGen.carverEnd((ConfiguredWorldCarver<?>) (Object) this, cir.getReturnValueZ());
	}
}
