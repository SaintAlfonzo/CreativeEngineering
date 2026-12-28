// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mobs;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Smaller squid and glow squid ([mobs] squidScale): the hitbox and the eyes here, on both sides, the model in
 * {@code mixin.SquidRendererMixin}.
 */
@Mod.EventBusSubscriber(modid = CreativeCompat.MOD_ID)
public final class SquidSize {

	private SquidSize() {}

	/** The scale of an entity; 1 for everything but the two squids. */
	public static float scale(Entity entity) {
		EntityType<?> type = entity.getType();
		if (type != EntityType.SQUID && type != EntityType.GLOW_SQUID || !CompatConfig.SPEC.isLoaded()) return 1.0F;
		return CompatConfig.MOBS.squidScale.get().floatValue();
	}

	@SubscribeEvent
	public static void onSize(EntityEvent.Size event) {
		float scale = scale(event.getEntity());
		if (scale == 1.0F) return;
		event.setNewSize(event.getNewSize().scale(scale));
		event.setNewEyeHeight(event.getNewEyeHeight() * scale);
	}
}
