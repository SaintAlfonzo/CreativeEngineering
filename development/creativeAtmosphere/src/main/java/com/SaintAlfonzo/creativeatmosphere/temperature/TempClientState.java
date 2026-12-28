// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What the client knows about temperature (filled by {@link TempSync}): the local player's body and surroundings,
 * their levels as the server worked them out, the drift speed, the grace time left and whether a Thermometer is
 * carried; and the frost stage of each player entity in view. Plain fields, no client classes, so the common
 * Cold Sweat mixin can read it on either side.
 */
public final class TempClientState {

	private TempClientState() {}

	public static volatile boolean known;
	public static volatile double body = 50, world = 50, factor = 1;
	public static volatile int bodyLevel = TempScale.Level.COMFORTABLE.ordinal(), worldLevel = TempScale.Level.COMFORTABLE.ordinal();
	public static volatile int graceTicks;
	public static volatile boolean thermometer;
	/** Acclimation shift (CS-59) and the drift target after clothing and heat sources (row temperature #8). */
	public static volatile double shift, target = 50;

	/** What moves them now, by {@link Influences.Kind} (row temperature #135). */
	public static volatile float[] influences = new float[Influences.COUNT];

	/** The server's tooltip style (TempSync message 3, row temperature #57); null until a server sent it. */
	public static volatile TempTooltips.Style tooltipStyle;

	/** Player entity id -> frost overlay stage (1 feet, 2 hands, 3 shoulders; {@link PlayerFrost}). */
	public static final Map<Integer, Integer> FROST = new ConcurrentHashMap<>();

	/** Entity id -> visible body cue byte ({@link CueRules#pack}; row temperature #96), players and mobs in view. */
	public static final Map<Integer, Integer> CUES = new ConcurrentHashMap<>();

	/** Entity id -> the server's last answer about that mob, and which one was asked last and when (client/MobTempInfo). */
	public static final Map<Integer, TempSync.MobInfo> MOBS = new ConcurrentHashMap<>();
	public static int mobAsked = -1;
	public static long mobAskedAt;

	public static TempScale.Level bodyLevel() {
		return TempScale.Level.values()[bodyLevel];
	}

	public static TempScale.Level worldLevel() {
		return TempScale.Level.values()[worldLevel];
	}

	public static void clear() {
		known = false;
		body = world = 50;
		factor = 1;
		bodyLevel = worldLevel = TempScale.Level.COMFORTABLE.ordinal();
		graceTicks = 0;
		thermometer = false;
		shift = 0;
		target = 50;
		influences = new float[Influences.COUNT];
		tooltipStyle = null;
		FROST.clear();
		CUES.clear();
		MOBS.clear();
		mobAsked = -1;
	}
}
