// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.surface;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Spawning on deep snow (plan_cold_sweat.md 6.2, ruling SN-H12; {@code blockrunner #26}): on a pile of more than
 * 8 layers only cold-adapted mobs ({@code #minecraft:freeze_immune_entity_types}) spawn, and on its surface; nothing
 * spawns inside a pile. Up to 8 layers the older rule stands (R14: mobs spawn on snow up to 8 layers). Natural and
 * chunk-generation spawns only; spawners, eggs and commands are left alone.
 */
@Mod.EventBusSubscriber(modid = CreativeAtmosphere.MOD_ID)
public final class SnowPileSpawns {

	private SnowPileSpawns() {}

	/** Piles over this many layers are deep (8 = one block; R14 stands up to it). */
	static final int DEEP = SnowPileMath.LAYERS_PER_BLOCK;

	@SubscribeEvent
	public static void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		MobSpawnType why = event.getSpawnReason();
		if (why != MobSpawnType.NATURAL && why != MobSpawnType.CHUNK_GENERATION) return;
		BlockPos feet = new BlockPos(event.getX(), event.getY(), event.getZ());
		SnowPiles.Pile p = SnowPiles.at(event.getLevel(), feet);
		if (p == null) p = SnowPiles.at(event.getLevel(), feet.below());
		if (p == null || p.layers() <= DEEP) return;
		Mob mob = event.getEntity();
		if (!mob.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) {
			event.setResult(Event.Result.DENY);
			return;
		}
		if (event.getY() < p.top()) mob.setPos(event.getX(), p.top(), event.getZ());
	}
}
