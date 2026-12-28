// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.gravity;

import net.minecraft.world.entity.Entity;

/**
 * The gravity of entities that are not living things, on both sides (creative_engineering.md 7.4): in the End
 * {@link EndGravity}'s share, vanilla everywhere else. Create: Gravity's biome gravity no longer counts anywhere (ruling
 * CA-35, row misc-gameplay #18; mixin {@code CreateGravityFallMixin} turns it off for living things).
 *
 * Items, falling blocks, TNT, XP orbs, arrows, thrown projectiles, boats and minecarts each add a fixed pull per tick;
 * the LowGravity* mixins scale that pull by {@link #pullScale}. They run on the server AND the client: the client
 * predicts these entities' motion itself (and moves a boat its player steers), so when both sides use the same scale no
 * extra motion packets are needed.
 */
public final class LowGravity {

	private LowGravity() {}

	/** Multiplier for the entity's fixed vanilla pull at its position: 1 = vanilla, 0.5 = half (the End). */
	public static double pullScale(Entity entity) {
		return EndGravity.inEnd(entity.getLevel()) ? EndGravity.share() : 1.0;
	}
}
