// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * T3 perf hook (perf.md 3.10): structure pieces placed in one chunk (StructureStart.placeInChunk, m_226850_). Creative
 * Worldgen's ground match hooks the same method (HEAD and RETURN, not cancelable); its time is inside ours.
 */
@Mixin(value = StructureStart.class, remap = false, priority = 900)
public abstract class StructureStartPerfMixin {
	@Inject(method = "m_226850_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfPlaceStart(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
			BoundingBox box, ChunkPos pos, CallbackInfo ci) {
		PerfGen.placeStart(((StructureStart) (Object) this).getStructure(), level);
	}

	@Inject(method = "m_226850_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfPlaceEnd(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random,
			BoundingBox box, ChunkPos pos, CallbackInfo ci) {
		PerfGen.placeEnd();
	}
}
