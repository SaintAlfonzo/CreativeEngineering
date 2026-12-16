// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;

/**
 * Rain or snow per climate and sub-season (CS-197, CS-210, row temperature #117) for tools/gen_weather_table.py: runs
 * Creative Atmosphere's own TempCurves.precipSnows, the rule Precipitation.snows calls in game, over whole years from a new
 * world, so feature_writeup/weather_by_biome.md shows what the game computes. Pure Java, no Minecraft classes.
 *
 * Usage: PrecipTable <overrides file> <sub-season days> <day ticks> <years> <step ticks>
 * The overrides file holds "field=value" lines for TempParams fields (numbers, true/false, comma lists for arrays),
 * written by the generator from creativeatmosphere-common.toml; a missing field keeps the TempParams default.
 *
 * In game Precipitation.snows fills Inputs from the level: climate, y, the sub-season and tropical season ordinals,
 * sky = true, dayTime, and WorldTemperature.seasonPosition (subPos = season cycle ticks / sub-season ticks, subDays =
 * sub-season ticks / day ticks). Here the season clock and the day clock run together from tick 0 (a new world).
 *
 * Output CSV: climate,sub,samples,snow (samples where it snows at precipDecisionY, the ground below the height
 * snowline), then one line per climate "line,<climate>,<height snowline y>".
 */
public final class PrecipTable {

	static final Climate[] CLIMATES = {Climate.TEMPERATE, Climate.COLD, Climate.TROPICAL, Climate.DRY, Climate.ARID,
			Climate.FROZEN, Climate.EXTREME_COLD, Climate.PERMANENT_SPRING, Climate.PERMANENT_SUMMER,
			Climate.PERMANENT_AUTUMN, Climate.PERMANENT_WINTER};

	public static void main(String[] args) throws Exception {
		TempParams p = new TempParams();
		apply(p, Path.of(args[0]));
		int subDaysN = Integer.parseInt(args[1]);
		long dayTicks = Long.parseLong(args[2]);
		int years = Integer.parseInt(args[3]);
		long step = Long.parseLong(args[4]);
		long subTicks = subDaysN * dayTicks, year = 12 * subTicks;
		StringBuilder out = new StringBuilder("climate,sub,samples,snow\n");
		for (Climate c : CLIMATES) {
			long[] n = new long[12], snow = new long[12];
			for (long t = 0; t < years * year; t += step) {
				long cycle = Math.floorMod(t, year);
				int sub = (int) (cycle / subTicks);
				TempCurves.Inputs in = new TempCurves.Inputs();
				in.climate = c;
				in.y = p.precipDecisionY;
				in.sub = sub;
				in.tropical = ((sub + 11) / 2 + 5) % 6; // Serene Seasons SeasonTime.getTropicalSeason
				in.sky = true;
				in.dayTime = t;
				in.subPos = (double) cycle / subTicks;
				in.subDays = (double) subTicks / dayTicks;
				n[sub]++;
				if (TempCurves.precipSnows(in, p)) snow[sub]++;
			}
			for (int s = 0; s < 12; s++) out.append(c).append(',').append(s).append(',').append(n[s]).append(',').append(snow[s]).append('\n');
		}
		for (Climate c : CLIMATES)
			out.append("line,").append(c).append(',').append(String.format(Locale.ROOT, "%.1f", TempCurves.heightSnowLine(c, p))).append('\n');
		System.out.print(out);
	}

	/** Sets TempParams fields from "field=value" lines (reflection: double, boolean, double[]; caves as id=value;...). */
	static void apply(TempParams p, Path file) throws IOException, ReflectiveOperationException {
		for (String line : Files.readAllLines(file)) {
			line = line.strip();
			if (line.isEmpty() || line.startsWith("#")) continue;
			int eq = line.indexOf('=');
			String name = line.substring(0, eq).strip(), value = line.substring(eq + 1).strip();
			if (name.equals("caves")) { // "id=value;id=depth" (TempParams.parseCaves: depth is NaN, by depth)
				java.util.List<String> bad = new java.util.ArrayList<>();
				p.caves = TempParams.parseCaves(value.isEmpty() ? java.util.List.of() : java.util.List.of(value.split(";")), bad);
				if (!bad.isEmpty()) throw new IllegalArgumentException("bad cave lines " + bad);
				continue;
			}
			Field f = TempParams.class.getField(name);
			Class<?> type = f.getType();
			if (type == double.class) f.setDouble(p, Double.parseDouble(value));
			else if (type == boolean.class) f.setBoolean(p, Boolean.parseBoolean(value));
			else if (type == double[].class) {
				String[] parts = value.isEmpty() ? new String[0] : value.split(",");
				double[] arr = new double[parts.length];
				for (int i = 0; i < parts.length; i++) arr[i] = Double.parseDouble(parts[i].strip());
				f.set(p, arr);
			} else throw new IllegalArgumentException("unsupported field " + name);
		}
	}
}
