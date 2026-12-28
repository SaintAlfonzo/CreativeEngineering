// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * The rules of the visible body cues other players see (row temperature #96, CS-182): water drops while wet, white
 * sweat droplets sliding down at warm and hotter, breath puffs from the mouth at chilly and colder. The cue a server
 * sends per entity is one byte ({@link #pack}); the rest is how often and how strongly each cue shows. Pure Java, no
 * Minecraft classes; tested by tools/test_temperature.sh (CueRulesTest).
 */
public final class CueRules {

	private CueRules() {}

	/** Wetness 0 to 1 -> drop bucket 0 (dry) to 3 (soaked). */
	public static int wetBucket(double wet) {
		if (!(wet >= 0.05)) return 0;
		if (wet < 0.35) return 1;
		if (wet < 0.7) return 2;
		return 3;
	}

	/**
	 * One cue byte: bits 0 to 2 the shown level (0 comfortable, else ordinal + 1), bits 3 and 4 the wet bucket, bits 5
	 * and 6 the breath (0 none, 1 chilly, 2 cold, 3 freezing). 0 means nothing to show, so a mob that never shows a cue is
	 * never sent.
	 */
	public static int pack(Level level, int wetBucket, int breath) {
		int l = level == Level.COMFORTABLE ? 0 : level.ordinal() + 1;
		return (l & 7) | ((Math.max(0, Math.min(3, wetBucket)) & 3) << 3) | ((Math.max(0, Math.min(3, breath)) & 3) << 5);
	}

	/** With the breath of the level itself (mobs). */
	public static int pack(Level level, int wetBucket) {
		return pack(level, wetBucket, -level.steps());
	}

	/** The breath as the cold level it belongs to; players breathe out what their surroundings make of it (temperature #145). */
	public static Level breath(int cue) {
		return switch ((cue >> 5) & 3) {
			case 1 -> Level.CHILLY;
			case 2 -> Level.COLD;
			case 3 -> Level.FREEZING;
			default -> Level.COMFORTABLE;
		};
	}

	/** A player's breath: one every 5 s at any cold level (row temperature #145). */
	public static final int PLAYER_BREATH = 100;

	public static Level level(int cue) {
		int l = cue & 7;
		Level[] all = Level.values();
		return l == 0 || l > all.length ? Level.COMFORTABLE : all[l - 1];
	}

	public static int wet(int cue) {
		return (cue >> 3) & 3;
	}

	/**
	 * The level an entity shows: cold levels only when it breathes, hot levels only when it sweats (and spicy food has
	 * not canceled sweating, players), else comfortable.
	 */
	public static Level shown(Level level, boolean breathes, boolean sweats) {
		int s = level.steps();
		if (s < 0 && !breathes || s > 0 && !sweats) return Level.COMFORTABLE;
		return level;
	}

	/** Mob kinds with visible breath: warm-blooded living mobs (not undead, slimes, fire, frozen, bugs or water mobs). */
	public static boolean breathes(Kind kind) {
		return switch (kind) {
			case ANIMAL, VILLAGER, GENERIC, HEAT -> true;
			default -> false;
		};
	}

	/** Mob kinds that sweat: the same warm-blooded kinds. */
	public static boolean sweats(Kind kind) {
		return breathes(kind);
	}

	// ── rates: ticks between two cues (0 = none) and strength ──

	/** Breath: a puff every 80 ticks at chilly, 50 at cold, 30 at freezing. */
	public static int breathEvery(Level level) {
		return switch (level) {
			case CHILLY -> 80;
			case COLD -> 50;
			case FREEZING -> 30;
			default -> 0;
		};
	}

	/** Breath particles per puff: 2, 5, 9 (row temperature #145). */
	public static int breathPuffs(Level level) {
		return switch (level) {
			case CHILLY -> 2;
			case COLD -> 5;
			case FREEZING -> 9;
			default -> 0;
		};
	}

	/** Breath opacity: 0.25, 0.4, 0.7 (a translucent particle). */
	public static float breathAlpha(Level level) {
		return switch (level) {
			case CHILLY -> 0.25f;
			case COLD -> 0.4f;
			case FREEZING -> 0.7f;
			default -> 0f;
		};
	}

	/** Sweat: a droplet every 30 ticks at warm, 12 at hot, 6 at burning. */
	public static int sweatEvery(Level level) {
		return switch (level) {
			case WARM -> 30;
			case HOT -> 12;
			case BURNING -> 6;
			default -> 0;
		};
	}

	/**
	 * Sweat droplet size, 0.5, 0.7, 0.9 of a water drip. Drip particles draw opaque in 1.19.2, so their strength is
	 * their size, not their opacity.
	 */
	public static float sweatScale(Level level) {
		return switch (level) {
			case WARM -> 0.5f;
			case HOT -> 0.7f;
			case BURNING -> 0.9f;
			default -> 0f;
		};
	}

	/** Water drops: one every 24 ticks a little wet, 10 wet, 4 soaked. */
	public static int dripEvery(int bucket) {
		return switch (bucket) {
			case 1 -> 24;
			case 2 -> 10;
			case 3 -> 4;
			default -> 0;
		};
	}

	/** Water drop size: 0.6, 0.8, 1.0 of a water drip. */
	public static float dripScale(int bucket) {
		return switch (bucket) {
			case 1 -> 0.6f;
			case 2 -> 0.8f;
			case 3 -> 1.0f;
			default -> 0f;
		};
	}

	/**
	 * The video setting: particles all (0) as is, decreased (1) half as often, minimal (2) none. Returns the new
	 * interval, 0 for none.
	 */
	public static int withSetting(int every, int particles) {
		if (every <= 0 || particles >= 2) return 0;
		return particles == 1 ? every * 2 : every;
	}

	/** This tick shows the cue: every {@code every} ticks, staggered by entity id. */
	public static boolean due(int tick, int entityId, int every) {
		return every > 0 && Math.floorMod(tick + entityId * 7, every) == 0;
	}

	/** Held items shake: 0 to chilly, a little at cold, 3 times that at freezing (row temperature #144), in blocks. */
	public static double handShake(Level level) {
		return switch (level) {
			case COLD -> 0.004;
			case FREEZING -> 0.012;
			default -> 0;
		};
	}

	// ── mob wetness, worked out on each client (mobs have no wetness of their own) ──

	/** Ticks of dripping after leaving water. */
	public static final int MOB_WET_TICKS = 300;
	/** Rain keeps a mob at least this wet. */
	public static final int MOB_RAIN_TICKS = 90;

	/** A mob's drip timer after one tick: water fills it, rain keeps it up, else it runs down. */
	public static int mobWetTimer(int timer, boolean inWater, boolean inRain) {
		if (inWater) return MOB_WET_TICKS;
		int t = Math.max(0, timer - 1);
		return inRain ? Math.max(t, MOB_RAIN_TICKS) : t;
	}

	/** Drip timer -> bucket: over 200 soaked, over 100 wet, over 0 a little wet. */
	public static int mobWetBucket(int timer) {
		if (timer > 200) return 3;
		if (timer > 100) return 2;
		return timer > 0 ? 1 : 0;
	}
}
