// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeworldgen.mobs;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.PatrollingMonster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Spawn placements for Takes a Pillage's archer, skirmisher and legioner (pillagers #11): the spawn box pools hold them
 * (kubejs/generation_scripts/worldgen/spawn_boxes.json) and the mod registers none, so a natural spawn had no ground,
 * height or light rule and could start in mid-air. They get the vanilla pillager's: on solid ground, block light 8 or
 * less. Unlike the pillager they keep Monster's own light check, so they do not spawn in open daylight. Registered
 * (mod bus) only when the mod is loaded.
 */
public final class TakesAPillagePlacements {

	public static final String MOD = "takesapillage";
	private static final String[] TYPES = {"archer", "skirmisher", "legioner"};

	private TakesAPillagePlacements() {}

	public static void onRegister(SpawnPlacementRegisterEvent event) {
		for (String name : TYPES) {
			ResourceLocation id = new ResourceLocation(MOD, name);
			// the registry answers an unknown id with the pig
			if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) register(event, ForgeRegistries.ENTITY_TYPES.getValue(id));
		}
	}

	/** All three extend AbstractIllager, so PatrollingMonster. */
	@SuppressWarnings("unchecked")
	private static void register(SpawnPlacementRegisterEvent event, EntityType<?> type) {
		event.register((EntityType<PatrollingMonster>) type, SpawnPlacements.Type.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PatrollingMonster::checkPatrollingMonsterSpawnRules,
				SpawnPlacementRegisterEvent.Operation.REPLACE);
	}
}
