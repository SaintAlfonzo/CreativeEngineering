// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.worldgen;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.EntityType;

/**
 * MISC-category types a mob_spawns rule spawns in another category (lone villagers: owner ruling R1,
 * plan_scratch_fixes_r1126q.md B3). Vanilla's SpawnerData constructor swaps every MISC type for a pig;
 * mixin/SpawnerDataMiscMixin skips the swap for these. SpawnTuning fills it before it builds the entry. A class of its
 * own with no other fields, so the mixin (which runs from vanilla's early biome bootstrap) loads nothing else.
 */
public final class MiscSpawnTypes {

	private static final Set<EntityType<?>> KEPT = ConcurrentHashMap.newKeySet();

	private MiscSpawnTypes() {}

	public static void keep(EntityType<?> type) {
		KEPT.add(type);
	}

	public static boolean kept(EntityType<?> type) {
		return KEPT.contains(type);
	}
}
