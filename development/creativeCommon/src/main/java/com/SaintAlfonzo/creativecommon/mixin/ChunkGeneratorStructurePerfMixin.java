// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * T3 perf hook (perf.md 3.10): structure start attempts (ChunkGenerator.tryGenerateStructure, m_223104_). Priority 900,
 * so our HEAD runs before Creative Worldgen's cancelable HEAD (ChunkGeneratorStructureFrequencyMixin, 1000): a canceled
 * attempt is counted (calls minus the ones that reached RETURN) and takes no time.
 */
@Mixin(value = ChunkGenerator.class, remap = false, priority = 900)
public abstract class ChunkGeneratorStructurePerfMixin {
	private static final String TRY_GENERATE = "m_223104_(Lnet/minecraft/world/level/levelgen/structure/StructureSet$StructureSelectionEntry;"
			+ "Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/level/levelgen/RandomState;"
			+ "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/chunk/ChunkAccess;"
			+ "Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/core/SectionPos;)Z";

	@Inject(method = TRY_GENERATE, remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfStartStart(StructureSet.StructureSelectionEntry entry, StructureManager manager, RegistryAccess access,
			RandomState random, StructureTemplateManager templates, long seed, ChunkAccess chunk, ChunkPos pos, SectionPos section,
			CallbackInfoReturnable<Boolean> cir) {
		PerfGen.startStart(entry.structure());
	}

	@Inject(method = TRY_GENERATE, remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfStartEnd(StructureSet.StructureSelectionEntry entry, StructureManager manager, RegistryAccess access,
			RandomState random, StructureTemplateManager templates, long seed, ChunkAccess chunk, ChunkPos pos, SectionPos section,
			CallbackInfoReturnable<Boolean> cir) {
		PerfGen.startEnd(entry.structure(), cir.getReturnValueZ());
	}
}
