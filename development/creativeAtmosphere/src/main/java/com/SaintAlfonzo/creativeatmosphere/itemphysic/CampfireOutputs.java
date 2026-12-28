// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Food a lit campfire cooks pops onto that campfire, and lit campfires burn dropped items
 * ({@code CampfireItemBurnMixin}, item-physics #10), so every campfire recipe's output burned before anyone could take
 * it (rice-egg-and-sushi #2, cooking-recipes #1, SQ-FO-20, SQ-FF-33). {@code CampfireCookTickMixin} sets
 * {@link #cooking} around {@code CampfireBlockEntity.cookTick} (server thread); an item entity that joins the level
 * meanwhile is the campfire's output and gets {@link #TAG}. The burn mixin skips tagged items; a player dropping the
 * same food on a campfire still burns it.
 */
public final class CampfireOutputs {

	public static final String TAG = "creativeatmosphere:campfire_output";
	public static boolean cooking;

	private CampfireOutputs() {}

	@SubscribeEvent
	public static void onJoin(EntityJoinLevelEvent event) {
		if (cooking && !event.getLevel().isClientSide && event.getEntity() instanceof ItemEntity item)
			item.getPersistentData().putBoolean(TAG, true);
	}

	public static boolean isOutput(Entity entity) {
		return entity.getPersistentData().getBoolean(TAG);
	}
}
