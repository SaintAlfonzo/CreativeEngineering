// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.ReadyChunks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Forge loads the chunk of every new entity position ("ensure target chunk is loaded" in {@code setPosRaw}); vanilla does
 * not. For a player that steps or teleports onto land that is still generating, the server would wait for it; they are
 * placed without it, and their tick pauses until the land is there ({@link ReadyChunkPlayerTickMixin}).
 */
@Mixin(value = Entity.class, remap = false)
public abstract class ReadyChunkPositionMixin {

	@Redirect(method = "m_20343_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/Level;m_6325_(II)Lnet/minecraft/world/level/chunk/LevelChunk;"))
	private LevelChunk creativecompat$placeWithoutWaiting(Level level, int chunkX, int chunkZ) {
		Entity self = (Entity) (Object) this;
		if (self instanceof ServerPlayer && level instanceof ServerLevel server && server.getServer().isSameThread()
				&& ReadyChunks.skipsCollisions(self)) {
			return ReadyChunks.at(server, chunkX, chunkZ);
		}
		return level.getChunk(chunkX, chunkZ);
	}
}
