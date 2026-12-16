// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/**
 * Acclimation (CS-59, built as the default; used by mobs in phase 6, EX-10): a per-entity shift of every level edge
 * toward where the entity lives. + means used to heat (the edges move up: warm comes later, cold sooner). It moves
 * toward a share of the distance between the surroundings and comfortable's middle, at most a cap, over a few in-game
 * days ({@code [temperature.acclimation]}). Levels read {@link #felt}: the value minus the shift.
 *
 * Kept in the entity's persistent data, so it works for any living entity: players (drifted once a second by
 * {@link BodyTemperature}), and mobs once phase 6 drives them. Players keep it through death and dimension changes.
 *
 * API for phase 6: {@link #get}, {@link #set}, {@link #setMax} (a per-entity cap, for example a villager's larger one),
 * {@link #acclimateTo} (spawn acclimation: set it at once to what the surroundings would give), {@link #tick}, {@link #felt},
 * {@link #level}.
 */
public final class Acclimation {

	private Acclimation() {}

	public static final String KEY = "creativeatmosphere:acclimation";
	public static final String MAX_KEY = "creativeatmosphere:acclimation_max";

	static TempParams params() {
		return AtmosphereConfig.TEMPERATURE.params();
	}

	/** The shift in points (0 when none). */
	public static double get(LivingEntity entity) {
		if (!params().acclimation) return 0;
		CompoundTag d = entity.getPersistentData();
		return d.contains(KEY) ? d.getDouble(KEY) : 0;
	}

	/** This entity's cap: its own when set, else the config's. */
	public static double max(LivingEntity entity) {
		CompoundTag d = entity.getPersistentData();
		return d.contains(MAX_KEY) ? d.getDouble(MAX_KEY) : params().acclimationMax;
	}

	/** Sets the shift, kept within the entity's cap. */
	public static void set(LivingEntity entity, double shift) {
		double m = max(entity);
		entity.getPersistentData().putDouble(KEY, Math.max(-m, Math.min(m, shift)));
	}

	/** A per-entity cap in points (phase 6: villagers and animals get enough to live in their biome). Negative clears it. */
	public static void setMax(LivingEntity entity, double max) {
		if (max < 0) entity.getPersistentData().remove(MAX_KEY);
		else entity.getPersistentData().putDouble(MAX_KEY, max);
	}

	/** Spawn acclimation: the shift the surroundings {@code world} lead to, set at once. */
	public static void acclimateTo(LivingEntity entity, double world) {
		set(entity, ClothingRules.acclimationTarget(world, max(entity), params()));
	}

	/** Moves the shift toward what {@code world} leads to, for {@code seconds} of exposure. */
	public static void tick(LivingEntity entity, double world, double seconds) {
		TempParams p = params();
		if (!p.acclimation) return;
		double m = max(entity);
		double now = get(entity);
		double next = ClothingRules.acclimationStep(now, ClothingRules.acclimationTarget(world, m, p), seconds, m, p);
		if (next != now) entity.getPersistentData().putDouble(KEY, next);
	}

	/** {@code t} as this entity feels it (levels are read from this). */
	public static double felt(LivingEntity entity, double t) {
		return ClothingRules.felt(t, get(entity));
	}

	public static TempScale.Level level(LivingEntity entity, double t) {
		return TempScale.levelOf(felt(entity, t), params());
	}

	/** Carries the shift (and a per-entity cap) to the new player after death or a dimension change. */
	static void copy(CompoundTag from, CompoundTag to) {
		if (from.contains(KEY)) to.putDouble(KEY, from.getDouble(KEY));
		if (from.contains(MAX_KEY)) to.putDouble(MAX_KEY, from.getDouble(MAX_KEY));
	}
}
