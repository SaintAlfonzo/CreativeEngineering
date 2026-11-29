// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.SpawnAttempt;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.SpawnStats;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.MobSpawnSettings;

import java.util.List;

/**
 * Natural spawning per mob category and custom spawners per class (T2, perf.md 3.8). Normal: per dimension and
 * category the chunks tried (NaturalSpawner.spawnCategoryForChunk), attempts (a position with a player in range,
 * isRightDistanceToPlayerAndSpawnPoint), spawns and time. Deep: per entity type the result of each attempt. Server
 * thread only; NaturalSpawner runs there.
 */
public final class PerfSpawns {
	private PerfSpawns() {}

	/** scope = dimension key, key = MobCategory or a CustomSpawner. calls = chunks (or ticks), x1 = attempts, x2 = spawns. */
	static final PerfStat.Table CATEGORY = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			String cat = key instanceof MobCategory m ? m.getName() : "custom: " + key.getClass().getSimpleName();
			return new PerfStat(PerfTicks.dim(scope), cat, null, 0);
		}
	};
	/**
	 * Deep, per dimension and entity type (key = EntityType): calls = passed placement and spawn rules, self = failed
	 * them, x1 = failed the mob's own position check, x2 = spawned. Per category (key = MobCategory): x1 = position too
	 * close to a player or the spawn point (or not loaded), x2 = no spawn entry for the biome or structure there.
	 */
	static final PerfStat.Table ATTEMPT = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			if (key instanceof EntityType<?> t) {
				ResourceLocation rl = Registry.ENTITY_TYPE.getKey(t);
				return new PerfStat(PerfTicks.dim(scope), t.getCategory().getName(), rl == null ? "?" : rl.toString(), 0);
			}
			return new PerfStat(PerfTicks.dim(scope), key instanceof MobCategory m ? m.getName() : "?", "-", 0);
		}
	};

	private static PerfStat current;
	private static MobCategory currentCategory;
	private static ServerLevel currentLevel;
	private static int customIndex;

	private static boolean server() {
		return Thread.currentThread() == PerfEvents.serverThread();
	}

	// ── natural spawning ──

	public static void categoryStart(MobCategory category, ServerLevel level, Object chunk) {
		PerfT2.seen(PerfT2.HOOK_SPAWN);
		if (!PerfT2.spawning || !server()) return;
		current = CATEGORY.get(level.dimension(), category);
		currentCategory = category;
		currentLevel = level;
		if (PerfT2.timeThis(PerfT2.K_SPAWN, false)) PerfTimer.push(chunk);
	}

	public static void categoryEnd(Object chunk) {
		PerfStat s = current;
		if (s == null) return;
		current = null;
		currentCategory = null;
		currentLevel = null;
		long dt = PerfTimer.pop(chunk);
		if (dt >= 0) s.add(CATEGORY, dt, PerfTimer.lastSelf);
		else s.count(CATEGORY);
	}

	/** isRightDistanceToPlayerAndSpawnPoint returned: one attempt. */
	public static void distanceChecked(boolean ok) {
		PerfStat s = current;
		if (s == null) return;
		s.x1++;
		if (!ok && PerfT2.deepSpawning) deep(currentCategory).x1++;
	}

	/** getRandomSpawnMobAt returned nothing. */
	public static void noSpawnEntry() {
		if (current != null && PerfT2.deepSpawning) deep(currentCategory).x2++;
	}

	public static void placementChecked(MobSpawnSettings.SpawnerData data, boolean ok) {
		if (current == null || !PerfT2.deepSpawning || data == null) return;
		PerfStat s = deep(data.type);
		if (ok) s.calls++;
		else s.self++;
	}

	public static void mobChecked(Entity mob, boolean ok) {
		if (current == null || !PerfT2.deepSpawning || ok || mob == null) return;
		deep(mob.getType()).x1++;
	}

	public static void spawned(Entity mob) {
		PerfStat s = current;
		if (s == null) return;
		s.x2++;
		if (PerfT2.deepSpawning && mob != null) deep(mob.getType()).x2++;
	}

	private static PerfStat deep(Object key) {
		PerfStat s = ATTEMPT.get(currentLevel.dimension(), key);
		s.touch(ATTEMPT);
		return s;
	}

	// ── custom spawners (ServerLevel.tickCustomSpawners) ──

	public static void customStart() {
		PerfT2.seen(PerfT2.HOOK_CUSTOM_SPAWN);
		customIndex = 0;
	}

	public static void customBefore(List<?> spawners) {
		if (!PerfT2.spawning || !server()) return;
		int i = customIndex;
		if (spawners != null && i < spawners.size()) PerfTimer.push(spawners.get(i));
	}

	public static void customAfter(ServerLevel level, List<?> spawners) {
		int i = customIndex++;
		if (!PerfT2.spawning || !server() || spawners == null || i >= spawners.size()) return;
		Object sp = spawners.get(i);
		long dt = PerfTimer.pop(sp);
		if (dt >= 0) CATEGORY.get(level.dimension(), sp).add(CATEGORY, dt, PerfTimer.lastSelf);
	}

	// ── per second ──

	static void flush() {
		CATEGORY.flush(s -> {
			SpawnStats e = new SpawnStats();
			e.dimension = s.a;
			e.category = s.b;
			e.chunks = s.b.startsWith("custom: ") ? 0 : s.calls;
			e.attempts = s.x1;
			e.spawns = s.x2;
			e.timed = s.timed;
			e.time = s.scaled(s.nanos);
			e.longest = s.longest;
			e.commit();
		});
		ATTEMPT.flush(s -> {
			if (s.c.equals("-")) {
				attempt(s, "too close to a player or spawn point, or not loaded", s.x1);
				attempt(s, "no spawn entry for the biome or structure", s.x2);
			} else {
				attempt(s, "failed placement or spawn rules", s.self);
				attempt(s, "failed the mob's position check", s.x1);
				attempt(s, "spawned", s.x2);
				attempt(s, "passed the rules, then capped, too dense or denied by Forge", s.calls - s.x1 - s.x2);
			}
		});
	}

	private static void attempt(PerfStat s, String result, long count) {
		if (count <= 0) return;
		SpawnAttempt e = new SpawnAttempt();
		e.dimension = s.a;
		e.category = s.b;
		e.entityType = s.c;
		e.result = result;
		e.count = count;
		e.commit();
	}

	static void clear() {
		CATEGORY.clear();
		ATTEMPT.clear();
		current = null;
	}
}
