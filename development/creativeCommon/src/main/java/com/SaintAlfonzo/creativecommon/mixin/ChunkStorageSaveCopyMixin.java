// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * {@code ChunkStorage.write} (m_63502_), called by {@code ChunkMap.save} after {@code ChunkDataEvent.Save}: the save
 * thread gets a copy of the chunk tag, so a late change to the caller's tag cannot break the write
 * ({@code [chunk_save] copyOnSave}, server-stability #3). Copied before {@code IOWorker.store}, so mods that add keys
 * there (Steam 'n' Rails' data versions, at its HEAD) still write into the saved copy.
 */
@Mixin(value = ChunkStorage.class, remap = false)
public abstract class ChunkStorageSaveCopyMixin {

	@ModifyVariable(method = "m_63502_", at = @At("HEAD"), argsOnly = true, remap = false)
	private CompoundTag creativecommon$copyForSave(CompoundTag tag) {
		if (tag == null || !CommonConfig.COMMON_SPEC.isLoaded() || !CommonConfig.CHUNK_SAVE.copyOnSave.get()) return tag;
		return tag.copy();
	}
}
