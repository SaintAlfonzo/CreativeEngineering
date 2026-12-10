// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Death messages of shocks (plan_shocked_electrified.md R107, TODO electrified-blocks #10). A death from electricity
 * keeps its source's own message (Immersive Engineering, Create Crafts and Additions, Power Grid, SecurityCraft, vanilla
 * lightning all name electricity). A death the shock can be blamed on, as vanilla's "was doomed to fall by": a fall,
 * the void, lava, fire, drowning and the like while Shocked or held by a live wire, or up to 5 s after the last shock,
 * push, hold or throw ({@link ShockRules#blamed}, {@link ShockRules#blameKey}), reads
 * {@code death.creativecommon.shocked.<cause>}.
 * <p>
 * Hook for other causes (R108, deaths through a thrown or shot line): {@link #blame} sets the message a death within
 * the next ticks reads, whatever killed the entity. Read by {@code mixin/CombatTrackerShockMixin}. Server thread.
 */
public final class ShockDeaths {

	/** Game time of each entity's last shock, push, hold or throw. */
	private static final Map<LivingEntity, Long> LAST = new WeakHashMap<>();
	/** A message set through {@link #blame}, with the game time it lapses. */
	private static final Map<LivingEntity, Blame> BLAMED = new WeakHashMap<>();

	private record Blame(String key, long until) {}

	private ShockDeaths() {}

	/** Records a shock, push, hold or throw of {@code entity} now. */
	public static void mark(LivingEntity entity) {
		if (!entity.level.isClientSide) LAST.put(entity, entity.level.getGameTime());
	}

	/**
	 * Makes a death of {@code entity} in the next {@code ticks} read the translation {@code key} (%1$s the entity, %2$s
	 * the killer when there is one), instead of the killing damage's own message.
	 */
	public static void blame(LivingEntity entity, String key, int ticks) {
		if (!entity.level.isClientSide) BLAMED.put(entity, new Blame(key, entity.level.getGameTime() + ticks));
	}

	/** The death message of {@code entity} when a shock takes the blame, else null (vanilla's own message). */
	public static Component message(LivingEntity entity) {
		long now = entity.level.getGameTime();
		Blame forced = BLAMED.remove(entity);
		if (forced != null && now <= forced.until()) return withKiller(forced.key(), entity);
		DamageSource source = entity.getLastDamageSource();
		if (source == null) return null;
		String key = ShockRules.blameKey(source.getMsgId());
		if (key == null) return null;
		long since = now - LAST.getOrDefault(entity, Long.MIN_VALUE / 2);
		return ShockRules.blamed(Shocked.level(entity) > 0 || WireHold.held(entity), since) ? withKiller(key, entity) : null;
	}

	private static Component withKiller(String key, LivingEntity entity) {
		LivingEntity killer = entity.getKillCredit();
		return killer != null && killer != entity
				? Component.translatable(key + ".player", entity.getDisplayName(), killer.getDisplayName())
				: Component.translatable(key, entity.getDisplayName());
	}
}
