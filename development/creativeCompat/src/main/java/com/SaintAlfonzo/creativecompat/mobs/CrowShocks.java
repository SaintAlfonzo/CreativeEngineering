// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mobs;

import com.SaintAlfonzo.creativecompat.CompatConfig;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.registries.ForgeRegistries;

/** Immersive Engineering's wires leave crows alone ({@link CrowWires}); no Alex's Mobs class here. */
public final class CrowShocks {

	private static final ResourceLocation CROW = new ResourceLocation("alexsmobs", "crow");

	private CrowShocks() {}

	public static boolean spared(Entity entity) {
		return CROW.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType())) && CompatConfig.CROWS.wires.get();
	}
}
