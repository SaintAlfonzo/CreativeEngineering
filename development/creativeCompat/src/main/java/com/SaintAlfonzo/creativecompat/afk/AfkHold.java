// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.afk;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * The ticket that keeps the chunks around a player in the AFK test loaded ({@link AfkTests}, misc-gameplay #11): radius 1
 * gives the player's chunk ticking level 32 and the eight around it level 33 (loaded, not ticking), as the Immersive
 * Portals loader of radius 1 would.
 */
record AfkHold(ServerLevel level, ChunkPos pos) {

	static final int RADIUS = 1;

	/** Whether the hold still sits under a player in {@code at}, chunk {@code chunk}. */
	boolean at(Level at, ChunkPos chunk) {
		return level.dimension().equals(at.dimension()) && pos.equals(chunk);
	}
}
