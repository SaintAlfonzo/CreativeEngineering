// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.IOWorker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * {@code IOWorker.loadAsync}'s task (lambda m_223494_): a chunk whose save is still queued is served from the queue.
 * Vanilla 1.19.2 hands out the queued tag itself; {@code ChunkMap.readChunk} then runs {@code upgradeChunkTag} on a
 * background worker, which puts and removes {@code __context} on that same root tag while the IO thread writes it:
 * ConcurrentModificationException in {@code CompoundTag.write}, a cut-off chunk in the region file, "Failed to read
 * chunk" on the next load (server-stability #3; every hit so far was during a Chunky pregen, which saves proto chunks
 * and reads them back for their neighbors). Served as a copy here, as later versions do
 * ({@code [chunk_save] copyPendingOnLoad}). Runs on the IO thread; with {@code copyOnSave} on, no other thread holds
 * the queued tag.
 */
@Mixin(value = IOWorker.class, remap = false)
public abstract class IOWorkerPendingCopyMixin {

	@ModifyArg(method = "m_223494_", remap = false, index = 0,
			at = @At(value = "INVOKE", target = "Ljava/util/Optional;ofNullable(Ljava/lang/Object;)Ljava/util/Optional;",
					ordinal = 0, remap = false))
	private Object creativecommon$copyPending(Object data) {
		if (data instanceof CompoundTag tag && CommonConfig.COMMON_SPEC.isLoaded()
				&& CommonConfig.CHUNK_SAVE.copyPendingOnLoad.get()) return tag.copy();
		return data;
	}
}
