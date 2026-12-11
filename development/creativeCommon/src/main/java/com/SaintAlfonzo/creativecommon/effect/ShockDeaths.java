// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.Map;
import java.util.WeakHashMap;

import com.SaintAlfonzo.creativecommon.damage.DamageTags;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.CombatEntry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/**
 * Death messages of shocks (plan_shocked_electrified.md R107, R119, TODO electrified-blocks #10, #11, #14).
 * <p>
 * A death from electricity (damage tag creativecommon:electric, lightning excepted: {@link ShockRules#pooled}) reads one
 * message picked at random from the electric pool ({@link ShockRules#ELECTRIC_DEATHS}, R119), whatever the source:
 * rows, pylons, Immersive Engineering, Create Crafts and Additions, Power Grid, SecurityCraft, lines.
 * <p>
 * A death the shock can be blamed on, as vanilla's "was doomed to fall by": a fall, the void, lava, fire, drowning and
 * the like while held by a live wire, up to 5 s after the last real shock, push, hold or throw, or while still Shocked
 * from that shock ({@link ShockRules#blamed}, {@link ShockRules#blameKey}), reads
 * {@code death.creativecommon.shocked.<cause>}. Shocked from a potion or command alone records no shock and never
 * counts (R121).
 * <p>
 * Hook for other causes (R108, deaths through a thrown or shot line): {@link #blame} sets the message a death within
 * the next ticks reads, whatever killed the entity; {@link ShockRules#POOL} and {@link ShockRules#POOL_FISHING} pick from
 * the pool. Read by {@code mixin/CombatTrackerShockMixin}. Server thread.
 */
public final class ShockDeaths {

	private static final ResourceLocation ELECTRIC = DamageTags.id("electric");

	/** Each entity's last real shock, push, hold or throw, and the game time the Shocked it gave lasts to. */
	private static final Map<LivingEntity, Mark> LAST = new WeakHashMap<>();
	/** A message set through {@link #blame}, with the game time it lapses. */
	private static final Map<LivingEntity, Blame> BLAMED = new WeakHashMap<>();

	private record Mark(long at, long shockUntil) {}

	private record Blame(String key, long until) {}

	private ShockDeaths() {}

	/** Records a real shock, push, hold or throw of {@code entity} now. */
	public static void mark(LivingEntity entity) {
		mark(entity, 0);
	}

	/** Records a real shock of {@code entity} now that gives Shocked for {@code ticks}. */
	public static void mark(LivingEntity entity, int ticks) {
		if (entity.level.isClientSide) return;
		long now = entity.level.getGameTime();
		Mark old = LAST.get(entity);
		long until = ticks > 0 ? now + ticks : ShockRules.NEVER;
		if (old != null && old.shockUntil() > until) until = old.shockUntil();
		LAST.put(entity, new Mark(now, until));
	}

	/**
	 * Makes a death of {@code entity} in the next {@code ticks} read the translation {@code key} (%1$s the entity, %2$s
	 * the killer when there is one), instead of the killing damage's own message; {@link ShockRules#POOL} or
	 * {@link ShockRules#POOL_FISHING} picks from the electric pool.
	 */
	public static void blame(LivingEntity entity, String key, int ticks) {
		if (!entity.level.isClientSide) BLAMED.put(entity, new Blame(key, entity.level.getGameTime() + ticks));
	}

	/** The death message of {@code entity} when a shock takes the blame, else null (vanilla's own message). */
	public static Component message(LivingEntity entity) {
		long now = entity.level.getGameTime();
		Blame forced = BLAMED.remove(entity);
		if (forced != null && now <= forced.until()) return withKiller(resolve(forced.key(), entity), entity);
		DamageSource source = killingSource(entity);
		if (source == null) return null;
		if (ShockRules.pooled(DamageTags.is(source, ELECTRIC), source.getMsgId())) {
			return withKiller(resolve(ShockRules.POOL, entity), entity);
		}
		String key = ShockRules.blameKey(source.getMsgId());
		if (key == null) return null;
		Mark mark = LAST.get(entity);
		boolean blamed = ShockRules.blamed(WireHold.held(entity), Shocked.level(entity) > 0, now,
				mark == null ? ShockRules.NEVER : mark.at(), mark == null ? ShockRules.NEVER : mark.shockUntil());
		return blamed ? withKiller(key, entity) : null;
	}

	/**
	 * The damage that killed {@code entity}: the combat tracker's last entry. Not {@code getLastDamageSource()}, which
	 * {@code LivingEntity.hurt} sets only after {@code die}, so on the killing blow it still holds the hit before
	 * (SQ-ELB-43: an Immersive Engineering wire kill read IE's own line, a pylon kill after a punch the default one).
	 */
	private static DamageSource killingSource(LivingEntity entity) {
		CombatEntry last = entity.getCombatTracker().getLastEntry();
		return last != null ? last.getSource() : entity.getLastDamageSource();
	}

	private static String resolve(String key, LivingEntity entity) {
		if (ShockRules.POOL.equals(key)) return ShockRules.electricKey(entity.getRandom().nextInt(), false);
		if (ShockRules.POOL_FISHING.equals(key)) return ShockRules.electricKey(entity.getRandom().nextInt(), true);
		return key;
	}

	private static Component withKiller(String key, LivingEntity entity) {
		LivingEntity killer = entity.getKillCredit();
		return killer != null && killer != entity
				? Component.translatable(key + ".player", entity.getDisplayName(), killer.getDisplayName())
				: Component.translatable(key, entity.getDisplayName());
	}
}
