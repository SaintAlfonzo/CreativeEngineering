// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mob;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.fth.FthAllowlist;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;

import javax.annotation.Nullable;

/**
 * The flesh mob type (plan_flesh_that_hates.md 3.2, plan_creative_flesh.md D5). One {@link MobType} instance; the 12 kept
 * Flesh That Hates mobs return it from {@code getMobType()} ({@code mixin/fth/FthMobTypeMixin}). It is not
 * {@code UNDEAD}, so Harming hurts, Healing and Regeneration heal and Poison and Wither damage as on a player.
 *
 * <p>For other code: {@link #FLESH}, {@link #isFlesh(Entity)} and the entity tag {@code #creativeflesh:flesh_mobs}
 * (data/creativeflesh/tags/entity_types/flesh_mobs.json, the same 12 ids). What the type changes: Smite
 * ({@code mixin/flesh/SmiteFleshMixin}), fire damage x {@code fireMultiplier} and the hazard AI ({@link FleshMobEvents}).
 */
public final class FleshMobs {

	public static final MobType FLESH = new MobType();

	public static final TagKey<EntityType<?>> TAG =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(CreativeFlesh.MOD_ID, "flesh_mobs"));

	/** Unharmed by Bile, Biomancy's acid ({@code mixin/biomancy/BiomancyBileImmuneMixin}): the flesh mobs and Biomancy's blobs. */
	public static final TagKey<EntityType<?>> BILE_IMMUNE =
			TagKey.create(Registry.ENTITY_TYPE_REGISTRY, new ResourceLocation(CreativeFlesh.MOD_ID, "bile_immune"));

	private FleshMobs() {}

	/** Whether an entity has the flesh mob type. */
	public static boolean isFlesh(@Nullable Entity entity) {
		return entity instanceof LivingEntity living && living.getMobType() == FLESH;
	}

	/** Whether an entity type is one of the kept Flesh That Hates mobs (no tag lookup; safe before tags load). */
	public static boolean isFleshType(EntityType<?> type) {
		ResourceLocation id = EntityType.getKey(type);
		return FthAllowlist.MOD_ID.equals(id.getNamespace()) && FthAllowlist.ENTITIES.contains(id.getPath());
	}
}
