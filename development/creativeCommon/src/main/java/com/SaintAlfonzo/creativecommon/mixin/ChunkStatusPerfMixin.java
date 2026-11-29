// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfGen;
import com.mojang.datafixers.util.Either;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ThreadedLevelLightEngine;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;

/** T3 perf hook (perf.md 3.10): each chunk status run (ChunkStatus.generate, m_223279_), its thread and wall time. */
@Mixin(value = ChunkStatus.class, remap = false)
public abstract class ChunkStatusPerfMixin {
	@Inject(method = "m_223279_", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfStatusStart(Executor executor, ServerLevel level, ChunkGenerator generator,
			StructureTemplateManager templates, ThreadedLevelLightEngine light,
			Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> next, List<ChunkAccess> chunks,
			boolean upgrade, CallbackInfoReturnable<CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> cir) {
		PerfGen.statusStart(level, (ChunkStatus) (Object) this, chunks);
	}

	@Inject(method = "m_223279_", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfStatusEnd(Executor executor, ServerLevel level, ChunkGenerator generator,
			StructureTemplateManager templates, ThreadedLevelLightEngine light,
			Function<ChunkAccess, CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> next, List<ChunkAccess> chunks,
			boolean upgrade, CallbackInfoReturnable<CompletableFuture<Either<ChunkAccess, ChunkHolder.ChunkLoadingFailure>>> cir) {
		PerfGen.statusEnd(level, (ChunkStatus) (Object) this, chunks, cir.getReturnValue());
	}
}
