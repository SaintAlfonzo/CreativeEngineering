// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.coldsweat;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Cold Sweat's chameleon is removed from the game (plan_cold_sweat.md section 9, CS-116; row temperature #62): no
 * chameleon joins a server level, so natural spawns, spawn eggs, commands and chameleons saved in old worlds are all
 * dropped as they load. The molt stays as an orphan item (Thermoweave Fiber, row temperature #61); its spawn egg is in
 * the pack's removed items (kubejs startup_scripts/removed/removed_items.js).
 */
public final class NoChameleon {

	private NoChameleon() {}

	private static final ResourceLocation CHAMELEON = new ResourceLocation("cold_sweat", "chameleon");

	public static void onJoin(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide()) return;
		if (CHAMELEON.equals(ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType()))) event.setCanceled(true);
	}
}
