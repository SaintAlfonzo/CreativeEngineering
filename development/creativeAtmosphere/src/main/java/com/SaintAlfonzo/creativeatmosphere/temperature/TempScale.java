// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Locale;

/**
 * The pack's temperature scale (plan_cold_sweat.md 2.1, row temperature #1): one 0 to 100 scale that all behavior
 * follows, seven levels on it, and the display units (which only change how a value is shown).
 *
 * Pure Java (no Minecraft classes) so the headless harness and the height graph (tools/temperature_test) use the same
 * code. The level edges and the unit anchors come from {@link TempParams} ([temperature.scale] in
 * creativeatmosphere-common.toml).
 */
public final class TempScale {

	private TempScale() {}

	/** The seven levels, coldest first. "1 level" is {@link TempParams#levelPoints} points (15). */
	public enum Level {
		FREEZING, COLD, CHILLY, COMFORTABLE, WARM, HOT, BURNING;

		public String id() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** Steps from comfortable: -3 (freezing) to +3 (burning). */
		public int steps() {
			return ordinal() - COMFORTABLE.ordinal();
		}
	}

	/**
	 * Display units (EX-12). PLUS_MINUS is the default: the scale shifted so comfortable's middle is 0, so -50 to +50.
	 * RAW is the 0 to 100 value itself.
	 */
	public enum Unit {
		PLUS_MINUS("", ""), CELSIUS("°C", "C"), FAHRENHEIT("°F", "F"), KELVIN(" K", "K"), RAW("", "raw");

		public final String suffix;
		public final String shortName;

		Unit(String suffix, String shortName) {
			this.suffix = suffix;
			this.shortName = shortName;
		}
	}

	/** The level a value is in. Edges belong to the warmer level (10.0 is cold, 9.99 freezing). */
	public static Level levelOf(double t, TempParams p) {
		Level[] levels = Level.values();
		for (int i = 0; i < p.edges.length; i++) {
			if (t < p.edges[i]) return levels[i];
		}
		return Level.BURNING;
	}

	/** Lower edge of a level (0 for freezing). */
	public static double lowEdge(Level level, TempParams p) {
		return level.ordinal() == 0 ? TempParams.MIN : p.edges[level.ordinal() - 1];
	}

	/** Upper edge of a level (100 for burning). */
	public static double highEdge(Level level, TempParams p) {
		return level.ordinal() == p.edges.length ? TempParams.MAX : p.edges[level.ordinal()];
	}

	/** Middle of a level: what "the biome is warm" means as a number. */
	public static double center(Level level, TempParams p) {
		return (lowEdge(level, p) + highEdge(level, p)) / 2;
	}

	/** Middle of comfortable: 0 on the plus/minus display. */
	public static double comfortableCenter(TempParams p) {
		return center(Level.COMFORTABLE, p);
	}

	public static double clamp(double t) {
		return Math.max(TempParams.MIN, Math.min(TempParams.MAX, t));
	}

	/** Degrees Celsius for a scale value: linear through the two anchors ([temperature.scale] celsiusAt0/At100). */
	public static double celsius(double t, TempParams p) {
		return p.celsiusAt0 + (p.celsiusAt100 - p.celsiusAt0) * t / 100.0;
	}

	public static double fromCelsius(double c, TempParams p) {
		return (c - p.celsiusAt0) * 100.0 / (p.celsiusAt100 - p.celsiusAt0);
	}

	/** The value in a display unit. */
	public static double display(double t, Unit unit, TempParams p) {
		return switch (unit) {
			case PLUS_MINUS -> t - comfortableCenter(p);
			case CELSIUS -> celsius(t, p);
			case FAHRENHEIT -> celsius(t, p) * 1.8 + 32.0;
			case KELVIN -> celsius(t, p) + 273.15;
			case RAW -> t;
		};
	}

	/**
	 * The Thermometer gauge's whole number (plan_cold_sweat.md 11.1, row temperature #69): the value in the unit, or with
	 * distance its signed distance from the middle of comfortable in that unit.
	 */
	public static int gaugeNumber(double t, Unit unit, boolean distance, TempParams p) {
		double v = display(t, unit, p);
		if (distance) v -= display(comfortableCenter(p), unit, p);
		return (int) Math.round(v);
	}

	/**
	 * The frame of Cold Sweat's world_temp_gauge.png (9 frames of 25x16, large flames at 0 to large icicles at 8) for a
	 * level: 3 borders per side (11.1), so cold skips the medium icicles (7) and hot the small flames (2).
	 */
	public static int gaugeFrame(Level level) {
		return switch (level) {
			case BURNING -> 0;
			case HOT -> 1;
			case WARM -> 3;
			case COMFORTABLE -> 4;
			case CHILLY -> 5;
			case COLD -> 6;
			case FREEZING -> 8;
		};
	}

	/** A value as shown to a player: "+12", "-30", "21.6°C", "70.9°F", "294.8 K", "62". */
	public static String format(double t, Unit unit, TempParams p) {
		double v = display(t, unit, p);
		return switch (unit) {
			case PLUS_MINUS -> (v > 0.05 ? "+" : "") + trim(v);
			case RAW -> trim(v);
			default -> trim(v) + unit.suffix;
		};
	}

	/**
	 * A difference of {@code d} points as shown to a player, always signed: "+6", "-4.5", "+3.6°C" (Fahrenheit 1.8 times
	 * the Celsius step; plus/minus and raw are points). Used for acclimation and clothing on the Thermometer.
	 */
	public static String formatDelta(double d, Unit unit, TempParams p) {
		double c = d * (p.celsiusAt100 - p.celsiusAt0) / 100.0;
		double v = switch (unit) {
			case PLUS_MINUS, RAW -> d;
			case CELSIUS, KELVIN -> c;
			case FAHRENHEIT -> c * 1.8;
		};
		String t = trim(v);
		String sign = v > 0.05 ? "+" : "";
		return switch (unit) {
			case PLUS_MINUS, RAW -> sign + t;
			default -> sign + t + unit.suffix;
		};
	}

	/** One decimal, without a trailing ".0". */
	static String trim(double v) {
		double r = Math.round(v * 10.0) / 10.0;
		if (r == 0) r = 0; // no "-0"
		return r == Math.rint(r) ? String.valueOf((long) r) : String.format(Locale.ROOT, "%.1f", r);
	}

	/**
	 * Cold Sweat's world temperature unit ("MC", 1 MC = 25 degrees Celsius in its Temperature.convert) for a scale value,
	 * through the same Celsius anchors, so Cold Sweat's own readouts agree with the pack's.
	 */
	public static double toColdSweat(double t, TempParams p) {
		return celsius(t, p) / 25.0;
	}

	public static double fromColdSweat(double mc, TempParams p) {
		return fromCelsius(mc * 25.0, p);
	}
}
