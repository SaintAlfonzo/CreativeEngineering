// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.fth;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Set;

/**
 * The Flesh That Hates entries the pack keeps (plan_flesh_that_hates.md 3.1, 3.3, A5; plan_creative_flesh.md D2). Keyed
 * by registry. Anything else Flesh That Hates registers is dropped before its supplier runs: all 39 blocks and their
 * items, the Bulwark ({@code scp_6104}) and its egg, the SCP-610 Spawner, Flesh Infection and Call of the Hive, the
 * Flesh Infection potion and the Flesh Detector. Sounds are kept whole. Registries with no row keep nothing.
 */
public final class FthAllowlist {

	public static final String MOD_ID = "flesh_that_hates";

	/** The 12 kept mobs (FTH plan 3.1). */
	public static final Set<String> ENTITIES = Set.of(
			"infected_pillager", "scp_6101", "scp_6102", "scp_6103", "scp_6105", "small_scp_6106", "big_scp_6106",
			"scp_6107", "scp_6108", "scp_6109", "scp_61010", "scp_61011");

	private static final Set<String> ITEMS = Set.of(
			"flesh", "cooked_flesh",
			"infected_pillager_spawn_egg", "scp_6101_spawn_egg", "scp_6102_spawn_egg", "scp_6103_spawn_egg",
			"scp_6105_spawn_egg", "small_scp_6106_spawn_egg", "big_scp_6106_spawn_egg", "scp_6107_spawn_egg",
			"scp_6108_spawn_egg", "scp_6109_spawn_egg", "scp_61010_spawn_egg", "scp_61011_spawn_egg");

	private static final Map<String, Set<String>> KEPT = Map.of(
			"minecraft:item", ITEMS,
			"minecraft:entity_type", ENTITIES,
			// Shake stays: no removed id names it; the conversions (plan section 4.3) reuse it.
			"minecraft:mob_effect", Set.of("shake"));

	/** Registries kept whole. */
	private static final Set<String> KEEP_ALL = Set.of("minecraft:sound_event");

	private FthAllowlist() {}

	public static boolean keep(ResourceLocation registry, String name) {
		String key = registry.toString();
		if (KEEP_ALL.contains(key)) return true;
		Set<String> names = KEPT.get(key);
		return names != null && names.contains(name);
	}

	/** Registry of a tag folder ({@code tags/<folder>/...}), or null when the folder is not one FTH ships. */
	public static ResourceLocation tagRegistry(String folder) {
		return switch (folder) {
			case "blocks" -> new ResourceLocation("minecraft", "block");
			case "items" -> new ResourceLocation("minecraft", "item");
			case "entity_types" -> new ResourceLocation("minecraft", "entity_type");
			default -> null;
		};
	}

	/** Whether a {@code flesh_that_hates:<name>} id in {@code registry} is left out. Ids of other mods never are. */
	public static boolean removed(ResourceLocation registry, ResourceLocation id) {
		return MOD_ID.equals(id.getNamespace()) && !keep(registry, id.getPath());
	}
}
