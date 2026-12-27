// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CalendarConfig;
import java.util.function.Predicate;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Less work per tick for items lying on the ground (feature_writeup/item_physics.md 11, plan_item_piles.md): three
 * switches in {@code [perf.loot_piles]}, read here as plain fields.
 * <ul>
 * <li>{@code collidableOnly}: items look for entities they collide with in {@link CollidableIndex}, not in every entity
 * around them (mixin {@code ServerLevelItemCollisionMixin});</li>
 * <li>{@code restingChecks}: the stuck check of an item that has not moved waits up to {@code checkTicks} ticks (mixin
 * {@code ItemEntityRestMixin});</li>
 * <li>{@code cachedRules}: the burn, float and sink rules of the stack are worked out every {@code checkTicks} ticks.</li>
 * </ul>
 */
public final class LootPiles {

	public static final int BURN_FIRE = 1, BURN_LAVA = 2, SWIMS = 4, SINKS = 8, SKIMS = 16, LAVA_SKIMS = 32, LAVA_RISES = 64,
			FLOATS = 128;

	private static volatile boolean collidableOnly, restingChecks, cachedRules;
	private static volatile int wait = 1;

	private LootPiles() {}

	/** The toml was loaded or saved. */
	public static void refresh() {
		if (!AtmosphereConfig.SPEC.isLoaded()) return;
		CalendarConfig.Perf cfg = CalendarConfig.PERF;
		collidableOnly = cfg.collidableOnly.get();
		restingChecks = cfg.restingChecks.get();
		cachedRules = cfg.cachedRules.get();
		wait = cfg.checkTicks.get();
	}

	public static boolean collidableOnly() {
		return collidableOnly;
	}

	public static boolean cachedRules() {
		return cachedRules;
	}

	private static ItemRest rest(ItemEntity item) {
		return item instanceof ItemRest.Holder h ? h.creativeatmosphere$rest() : null;   // null: its mixin is switched off
	}

	/** {@code ItemEntity.tick}'s {@code noCollision}: true when the item is not stuck in a block or an entity. */
	public static boolean noCollision(Level level, Entity entity, AABB box) {
		if (!restingChecks || !(entity instanceof ItemEntity item)) return level.noCollision(entity, box);
		ItemRest r = rest(item);
		if (r == null) return level.noCollision(entity, box);
		if (RestRule.stillFree(r.free, r.stuck.moved(item), r.stuck.at, item.tickCount, item.getId(), wait)) return true;
		r.free = level.noCollision(entity, box);
		r.stuck.set(item);
		return r.free;
	}

	/** A rule of the item's stack ({@code bit}), from memory while it is fresh. */
	public static boolean rule(ItemEntity item, ItemStack stack, int bit, Predicate<ItemStack> rule) {
		ItemRest r = cachedRules ? rest(item) : null;
		if (r == null) return rule.test(stack);
		r.rules(item, stack, wait);
		return r.knows(bit) ? r.answer(bit) : r.learn(bit, rule.test(stack));
	}

	/**
	 * {@link ItemPhysicSplit#touchingLava}, with the block lookups at and under a resting item only every few ticks. Lava
	 * that has reached the item (its fluid height) counts at once.
	 */
	public static boolean touchingLava(ItemEntity item) {
		ItemRest r = cachedRules ? rest(item) : null;
		if (r == null) return ItemPhysicSplit.touchingLava(item);
		if (item.getFluidHeight(FluidTags.LAVA) > 0.0D) return true;
		if (!r.noLava.moved(item) && (r.noLava.at == item.tickCount || RestRule.fresh(r.noLava.at, item.tickCount, item.getId(), wait))) return false;
		boolean lava = ItemPhysicSplit.touchingLava(item);
		if (lava) r.noLava.clear();
		else r.noLava.set(item);
		return lava;
	}
}
