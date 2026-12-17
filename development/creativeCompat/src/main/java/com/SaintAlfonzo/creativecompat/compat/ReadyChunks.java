// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.fml.ModList;
import qouteall.imm_ptl.core.ducks.IEEntity;

/**
 * Chunks the server may read without waiting (performance-and-server #40, owner ruling R13: chunks that are not loaded
 * are skipped). {@code getChunk(.., FULL, false)} and {@code hasChunk} do not help: both accept a chunk that has a ticket
 * but is not generated yet, and the server thread then waits for its generation.
 */
public final class ReadyChunks {

	private static final boolean IMM_PTL = ModList.get().isLoaded("imm_ptl_core");

	private ReadyChunks() {}

	/** The finished chunk, or null while it is absent or still generating. */
	public static LevelChunk at(ServerLevel level, int chunkX, int chunkZ) {
		return level.getChunkSource().getChunkNow(chunkX, chunkZ);
	}

	/** Every chunk within {@code margin} blocks of the column is finished. */
	public static boolean around(ServerLevel level, int x, int z, int margin) {
		for (int cx = x - margin >> 4; cx <= x + margin >> 4; cx++) {
			for (int cz = z - margin >> 4; cz <= z + margin >> 4; cz++) {
				if (at(level, cx, cz) == null) return false;
			}
		}
		return true;
	}

	/**
	 * Whether collisions of this entity skip unfinished chunks: players only. Their client stops at such a chunk by itself
	 * and the server's own result is replaced by the client's position, while a mob, boat or minecart moved by the server
	 * could sink into land that is not there yet. A player at a portal waits as before, so that the far side of an
	 * Immersive Portals portal holds them.
	 */
	public static boolean skipsCollisions(Entity entity) {
		return entity instanceof ServerPlayer && !(IMM_PTL && Portals.touching(entity));
	}

	/** A player whose body touches land that is still generating; at a portal they tick, as with the collisions. */
	public static boolean pausesTick(ServerPlayer player) {
		return !around(player.getLevel(), player.getBlockX(), player.getBlockZ(), 1) && skipsCollisions(player);
	}

	/** Loaded only with Immersive Portals. */
	private static final class Portals {
		static boolean touching(Entity entity) {
			return ((IEEntity) entity).isRecentlyCollidingWithPortal();
		}
	}
}
