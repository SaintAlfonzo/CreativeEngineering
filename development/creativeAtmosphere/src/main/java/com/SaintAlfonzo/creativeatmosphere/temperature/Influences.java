// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

/**
 * How much each thing moves a player's surroundings and body now, for the hover text (row temperature #135): worked out
 * on the server with the values themselves once a second and sent with the HUD state ({@link TempSync.State}).
 */
public final class Influences {

	private Influences() {}

	/** The first is a value on the scale, the rest are steps; those before armor move the surroundings, the others the body. */
	public enum Kind {
		CLIMATE, UNDERGROUND, HEIGHT, WEATHER, TIME, ROOF, ROOM, FLUID, WET, SOURCES, WATERSKIN,
		ARMOR, INSULATION, HEARTH, STICKY, FOOD, ACCLIMATION;

		public boolean world() {
			return ordinal() < ARMOR.ordinal();
		}

		/** The value the surroundings start from, not a step. */
		public boolean base() {
			return this == CLIMATE || this == UNDERGROUND;
		}

		public String key() {
			return "creativeatmosphere.temperature.influence." + name().toLowerCase(java.util.Locale.ROOT);
		}
	}

	public static final int COUNT = Kind.values().length;
	private static final Map<UUID, float[]> NOW = new ConcurrentHashMap<>();

	/** Starts a player's second: the world reading's own parts. */
	static void begin(Player player, WorldTemperature.Reading r) {
		float[] v = new float[COUNT];
		TempCurves.Breakdown b = r.breakdown;
		v[(b.underground ? Kind.UNDERGROUND : Kind.CLIMATE).ordinal()] = (float) (b.total - b.height - b.weather - b.time - b.roof - b.heat);
		v[Kind.HEIGHT.ordinal()] = (float) b.height;
		v[Kind.WEATHER.ordinal()] = (float) b.weather;
		v[Kind.TIME.ordinal()] = (float) b.time;
		v[(r.room != null ? Kind.ROOM : Kind.ROOF).ordinal()] = (float) b.roof;
		v[Kind.SOURCES.ordinal()] = (float) b.heat;
		NOW.put(player.getUUID(), v);
	}

	static void set(Player player, Kind kind, double step) {
		float[] v = NOW.get(player.getUUID());
		if (v != null) v[kind.ordinal()] = Double.isNaN(step) ? 0 : (float) step;
	}

	static float[] get(Player player) {
		float[] v = NOW.get(player.getUUID());
		return v == null ? new float[COUNT] : v.clone();
	}

	static void forget(Player player) {
		NOW.remove(player.getUUID());
	}

	/** Counts in the hover text. */
	public static boolean shown(float[] v, Kind kind) {
		return kind.base() ? v[kind.ordinal()] != 0 : Math.abs(v[kind.ordinal()]) >= 0.5f;
	}

	static void encode(float[] v, FriendlyByteBuf buf) {
		int mask = 0;
		for (int i = 0; i < COUNT; i++) if (v[i] != 0) mask |= 1 << i;
		buf.writeVarInt(mask);
		for (int i = 0; i < COUNT; i++) if (v[i] != 0) buf.writeFloat(v[i]);
	}

	static float[] decode(FriendlyByteBuf buf) {
		float[] v = new float[COUNT];
		int mask = buf.readVarInt();
		for (int i = 0; i < COUNT; i++) if ((mask & 1 << i) != 0) v[i] = buf.readFloat();
		return v;
	}

	static boolean differ(float[] a, float[] b) {
		for (int i = 0; i < COUNT; i++) if (Math.abs(a[i] - b[i]) >= 0.5f) return true;
		return false;
	}
}
