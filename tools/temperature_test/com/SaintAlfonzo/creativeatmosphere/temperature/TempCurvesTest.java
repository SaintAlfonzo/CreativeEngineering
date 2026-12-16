// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.HeightRow;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Precip;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Unit;

/**
 * Headless checks of the temperature rules (plan_cold_sweat.md 2.1 to 2.5, EX-11, EX-12) against the shipped defaults
 * (TempParams.DEFAULTS = the config defaults). Run by tools/test_temperature.sh.
 */
public final class TempCurvesTest {

	private static int fails, oks;
	private static final TempParams P = TempParams.DEFAULTS;

	public static void main(String[] args) {
		scale();
		season();
		height();
		weather();
		time();
		depth();
		overworld();
		region();
		gradient();
		fluctuation();
		precipitation();
		caveList();
		caveSkyAndBlizzard();
		body();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static void scale() {
		eq("levelOf 9.99", Level.FREEZING, TempScale.levelOf(9.99, P));
		eq("levelOf 10", Level.COLD, TempScale.levelOf(10, P));
		eq("levelOf 40", Level.COMFORTABLE, TempScale.levelOf(40, P));
		eq("levelOf 59.9", Level.COMFORTABLE, TempScale.levelOf(59.9, P));
		eq("levelOf 60", Level.WARM, TempScale.levelOf(60, P));
		eq("levelOf 100", Level.BURNING, TempScale.levelOf(100, P));
		near("center chilly", 32.5, TempScale.center(Level.CHILLY, P));
		near("center burning", 95, TempScale.center(Level.BURNING, P));
		eq("plus/minus 50", "0", TempScale.format(50, Unit.PLUS_MINUS, P));
		eq("plus/minus 62.5", "+12.5", TempScale.format(62.5, Unit.PLUS_MINUS, P));
		eq("plus/minus 0", "-50", TempScale.format(0, Unit.PLUS_MINUS, P));
		eq("plus/minus 100", "+50", TempScale.format(100, Unit.PLUS_MINUS, P));
		eq("celsius 25 (cold top = water freezes)", "0°C", TempScale.format(25, Unit.CELSIUS, P));
		eq("fahrenheit 50", "68°F", TempScale.format(50, Unit.FAHRENHEIT, P));
		eq("kelvin 50", "293.2 K", TempScale.format(50, Unit.KELVIN, P));
		eq("raw 62.5", "62.5", TempScale.format(62.5, Unit.RAW, P));
		near("Cold Sweat MC at 40", 0.48, TempScale.toColdSweat(40, P));
		near("Cold Sweat MC at 60", 1.12, TempScale.toColdSweat(60, P));
		near("Cold Sweat round trip", 73.0, TempScale.fromColdSweat(TempScale.toColdSweat(73, P), P));
	}

	static void season() {
		eq("temperate mid summer warm", Level.WARM, lvl(TempCurves.base(Climate.TEMPERATE, 4, 0, P)));
		eq("temperate mid winter chilly", Level.CHILLY, lvl(TempCurves.base(Climate.TEMPERATE, 10, 0, P)));
		eq("temperate mid spring comfortable", Level.COMFORTABLE, lvl(TempCurves.base(Climate.TEMPERATE, 1, 0, P)));
		eq("cold late autumn cold", Level.COLD, lvl(TempCurves.base(Climate.COLD, 8, 0, P)));
		eq("cold mid autumn chilly", Level.CHILLY, lvl(TempCurves.base(Climate.COLD, 7, 0, P)));
		eq("cold mid summer comfortable", Level.COMFORTABLE, lvl(TempCurves.base(Climate.COLD, 4, 0, P)));
		eq("tropical mid dry warm", Level.WARM, lvl(TempCurves.base(Climate.TROPICAL, 0, 1, P)));
		eq("tropical mid wet hot", Level.HOT, lvl(TempCurves.base(Climate.TROPICAL, 0, 4, P)));
		eq("dry mid wet hot", Level.HOT, lvl(TempCurves.base(Climate.DRY, 0, 4, P)));
		eq("arid hot", Level.HOT, lvl(TempCurves.base(Climate.ARID, 10, 1, P)));
		eq("frozen cold", Level.COLD, lvl(TempCurves.base(Climate.FROZEN, 4, 0, P)));
		eq("extreme freezing", Level.FREEZING, lvl(TempCurves.base(Climate.EXTREME_COLD, 4, 0, P)));
		eq("seasonless comfortable", Level.COMFORTABLE, lvl(TempCurves.base(Climate.SEASONLESS, 4, 0, P)));
	}

	static void height() {
		near("no height below y64", 0, TempCurves.heightOffset(HeightRow.TEMPERATE, 60, P));
		near("temperate y128", -7.5, TempCurves.heightOffset(HeightRow.TEMPERATE, 128, P));
		near("temperate y192", -15, TempCurves.heightOffset(HeightRow.TEMPERATE, 192, P));
		near("temperate y320", -30, TempCurves.heightOffset(HeightRow.TEMPERATE, 320, P));
		near("temperate y500 held", -45, TempCurves.heightOffset(HeightRow.TEMPERATE, 500, P));
		near("warm y320", -45, TempCurves.heightOffset(HeightRow.WARM, 320, P));
		near("frozen y192", -15, TempCurves.heightOffset(HeightRow.FROZEN, 192, P));
		// 2.4 table, read on the season's own value
		eq("frozen at y192 freezing", Level.FREEZING, lvl(17.5 + TempCurves.heightOffset(HeightRow.FROZEN, 192, P)));
		eq("temperate spring at y192 chilly", Level.CHILLY, lvl(50 + TempCurves.heightOffset(HeightRow.TEMPERATE, 192, P)));
		eq("arid at build limit chilly", Level.CHILLY, lvl(82.5 + TempCurves.heightOffset(HeightRow.WARM, 320, P)));
		// height no longer decides rain or snow (CS-197): CSW-H55
	}

	static void weather() {
		near("rain on comfortable", 35, TempCurves.weather(50, Climate.TEMPERATE, 1, 0, Precip.RAIN, P));
		near("rain stops at cold", 10, TempCurves.weather(17.5, Climate.TEMPERATE, 1, 0, Precip.RAIN, P));
		near("rain never warms", 9, TempCurves.weather(9, Climate.TEMPERATE, 1, 0, Precip.RAIN, P));
		near("half rain", 42.5, TempCurves.weather(50, Climate.TEMPERATE, 0.5, 0, Precip.RAIN, P));
		near("snow down to freezing", 2.5, TempCurves.weather(17.5, Climate.FROZEN, 1, 0, Precip.SNOW, P));
		near("thunder temperate 2 levels", 20, TempCurves.weather(50, Climate.TEMPERATE, 1, 1, Precip.RAIN, P));
		near("thunder temperate floor cold", 10, TempCurves.weather(30, Climate.TEMPERATE, 1, 1, Precip.RAIN, P));
		near("blizzard", 0, TempCurves.weather(17.5, Climate.FROZEN, 1, 1, Precip.SNOW, P));
		near("thunder arid without rain", 67.5, TempCurves.weather(82.5, Climate.ARID, 1, 1, Precip.NONE, P));
		near("no precipitation here", 50, TempCurves.weather(50, Climate.TEMPERATE, 1, 0, Precip.NONE, P));
	}

	static void time() {
		near("noon", 0, TempCurves.timeOffset(6000, P));
		near("flat edge", 0, TempCurves.timeOffset(3000, P));
		near("midnight", -15, TempCurves.timeOffset(18000, P));
		near("midnight flat", -15, TempCurves.timeOffset(21000, P));
		near("dusk halfway", -7.5, TempCurves.timeOffset(12000, P));
		near("dawn halfway", -7.5, TempCurves.timeOffset(24000, P));
		near("next day", -15, TempCurves.timeOffset(18000 + 24000 * 5, P));
	}

	static void depth() {
		near("hot y48", 82.5, TempCurves.depth(48, 82.5, P));
		near("hot y-16", 60, TempCurves.depth(-16, 82.5, P));
		near("comfortable y32", 32.5, TempCurves.depth(32, 50, P));
		near("comfortable y8", 36.25, TempCurves.depth(8, 50, P));
		near("comfortable y-16", 40, TempCurves.depth(-16, 50, P));
		near("cold y-16", 40, TempCurves.depth(-16, 17.5, P));
		near("cold y16", 28.75, TempCurves.depth(16, 17.5, P));
		near("shared y-32", 60, TempCurves.depth(-32, 50, P));
		near("shared y-40", 67.5, TempCurves.depth(-40, 50, P));
		near("shared y-48", 75, TempCurves.depth(-48, 17.5, P));
		near("shared y-64", 90, TempCurves.depth(-64, 82.5, P));
		near("held below", 90, TempCurves.depth(-100, 50, P));
	}

	static void overworld() {
		P.dayFluctuation = false;
		try {
			overworldSteady();
		} finally {
			P.dayFluctuation = true;
		}
	}

	private static void overworldSteady() {
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = Climate.TEMPERATE;
		in.sub = 1;
		in.y = 70;
		in.surfaceY = 66;
		in.sky = true;
		in.dayTime = 18000;
		TempCurves.Breakdown b = TempCurves.overworld(in, P);
		near("plains spring midnight (height at y70)", 50 - 15 + TempCurves.heightAt(Climate.TEMPERATE, 70, P), b.total);
		in.dayTime = 6000;
		in.rain = 1;
		in.precip = Precip.RAIN;
		near("plains spring noon rain (height at y70)", 35 + TempCurves.heightAt(Climate.TEMPERATE, 70, P), TempCurves.overworld(in, P).total);
		in.rain = 0;
		in.sky = false;
		in.y = 49;
		in.surfaceY = 66;
		b = TempCurves.overworld(in, P);
		eq("y49 under y66 surface is underground", true, b.underground);
		near("high ground keeps the biome value (region)", 50 + TempCurves.regionOffset(Climate.TEMPERATE, P), b.total);
		in.y = 32;
		near("depth below the line", 32.5, TempCurves.overworld(in, P).total);
		in.cave = 67.5;
		b = TempCurves.overworld(in, P);
		eq("cave source", "cave", b.source);
		near("lush caves warm", 67.5, b.total);
		in.cave = Double.NaN;
		in.y = 55;
		in.surfaceY = 66;
		P.fromSurface = false;
		try {
			b = TempCurves.overworld(in, P);
			eq("y48 option: y55 is surface", false, b.underground);
		} finally {
			P.fromSurface = true;
		}
		in.surfaceY = 160;
		in.y = 120;
		b = TempCurves.overworld(in, P);
		eq("inside a mountain: underground", true, b.underground);
		near("inside a mountain: biome and height (above the y64 region top)", 50 + TempCurves.heightAt(Climate.TEMPERATE, 120, P), b.total);
		in.y = 47;
		in.sky = true;
		in.surfaceY = 40;
		in.dayTime = 18000;
		b = TempCurves.overworld(in, P);
		near("no time below y48", 0, b.time);
		in.climate = Climate.EXTREME_COLD;
		in.y = 300;
		in.surfaceY = 200;
		in.rain = 1;
		in.thunder = 1;
		in.precip = Precip.SNOW;
		near("clamped at 0", 0, TempCurves.overworld(in, P).total);
	}

	static void body() {
		near("bare with sky", 1.5625, TempCurves.driftFactor(false, true, 0, 0, P));
		near("full armor 40% slower", 0.6, TempCurves.driftFactor(false, false, 4, 0, P));
		near("full warm clothing slower", 0.4, TempCurves.driftFactor(false, false, 4, 4, P));
		near("snow or fluid speeds it", 0.9, TempCurves.driftFactor(true, false, 4, 0, P));
		near("powder snow: fast (row temperature #59)", 1.8, TempCurves.driftFactor(true, true, false, false, false, 4, 0, P));
		near("on fire: faster", 3.6, TempCurves.driftFactor(false, false, true, false, false, 4, 0, P));
		near("lava: fastest", 7.2, TempCurves.driftFactor(false, false, true, true, false, 4, 0, P));
		double body = 50;
		for (int s = 0; s < 15; s++) body = TempCurves.drift(body, 0, 1, 1, P);
		near("1 level in 15 s", 35, body);
		near("no overshoot", 20, TempCurves.drift(20.5, 20, 1, 1, P));
	}

	private static Level lvl(double t) {
		return TempScale.levelOf(t, P);
	}

	/** CSW-H28: CS-48, CS-138, CS-174 (row temperature #65): snow line region and the snow season lowering. */
	static void region() {
		TempParams q = new TempParams();
		q.dayFluctuation = false;
		near("snow line temperate y64 (CS-138)", 64, TempCurves.snowLine(Climate.TEMPERATE, q));
		near("snow line cold = heightStartY", 64, TempCurves.snowLine(Climate.COLD, q));
		near("region offset temperate 0", 0, TempCurves.regionOffset(Climate.TEMPERATE, q));
		eq("in region y48", true, TempCurves.inRegion(Climate.TEMPERATE, 48, q));
		eq("not in region y64", false, TempCurves.inRegion(Climate.TEMPERATE, 64, q));
		eq("arid no region", false, TempCurves.inRegion(Climate.ARID, 70, q));
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = Climate.TEMPERATE;
		in.y = 56;
		in.surfaceY = 70;
		in.sky = true;
		in.dayTime = 6000;
		in.sub = 10;
		in.subPos = 10.5;
		in.subDays = 8;
		near("region winter noon = 24.9 (cold, CS-197 edge)", 24.9, TempCurves.overworld(in, q).total);
		eq("region winter snows by day", true, TempCurves.precipSnows(in, q));
		// CS-174: winter snows from y48 all the way up; height cooling adds on top
		in.y = 100;
		near("winter y100 = 24.9 + height", 24.9 + TempCurves.heightOffset(HeightRow.TEMPERATE, 100, q), TempCurves.overworld(in, q).total);
		eq("winter y100 snows", true, TempCurves.precipSnows(in, q));
		in.y = 40;
		eq("winter y40 pit takes the y48 answer (CS-197)", true, TempCurves.precipSnows(in, q));
		in.y = 56;
		// mid autumn: no snow even at night
		in.sub = 7;
		in.subPos = 7.5;
		in.dayTime = 18000;
		eq("mid autumn night rain", false, TempCurves.precipSnows(in, q));
		// late autumn, the last day before winter: inside the gradient; night snows, noon rains (CS-48 edge sub-seasons)
		in.sub = 8;
		in.subPos = 9 - 0.5 / 8;
		in.dayTime = 18000;
		eq("late autumn last night snows", true, TempCurves.precipSnows(in, q));
		in.dayTime = 6000;
		eq("late autumn last noon rains", false, TempCurves.precipSnows(in, q));
		// above the region in summer the height table applies as built
		in.y = 200;
		in.sub = 4;
		in.subPos = 4.5;
		near("above line summer", 67.5 + TempCurves.heightOffset(HeightRow.TEMPERATE, 200, q), TempCurves.overworld(in, q).total);
	}

	/** CSW-H44: CS-49, CS-138 (rows temperature #66, #108): season gradient 3 days each side, once a day, nights ahead. */
	static void gradient() {
		TempParams q = new TempParams();
		q.dayFluctuation = false;
		double[] v = {0, 10, 20};
		near("blend mid sub", 10, TempCurves.blended(v, 1.5, 6.0 / 8));
		near("blend on the change", 15, TempCurves.blended(v, 2.0, 6.0 / 8));
		near("blend width 0 steps", 10, TempCurves.blended(v, 1.99, 0));
		near("blend wraps", 10, TempCurves.blended(v, 3.0, 6.0 / 8));
		near("day pos middle of day", 2.5 / 8, TempCurves.dayPos(2.01 / 8, 8));
		near("day pos same all day", TempCurves.dayPos(2.01 / 8, 8), TempCurves.dayPos(2.99 / 8, 8));
		// temperate Late Spring -> Early Summer (50 -> 67.5) on sub 3, 8-day sub-seasons: days -3..-1 and 0..2
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = Climate.TEMPERATE;
		in.y = 40;
		in.sky = false;
		in.subDays = 8;
		in.sub = 2;
		in.subPos = 3 - 4.0 / 8 + 0.1 / 8;
		near("4 days before: step value", 50, TempCurves.seasonBase(in, false, q));
		in.subPos = 3 - 3.0 / 8 + 0.9 / 8;
		near("3rd day before: 1/12 of the way", 50 + 17.5 / 12, TempCurves.seasonBase(in, false, q));
		in.sub = 3;
		in.subPos = 3 + 2.0 / 8 + 0.3 / 8;
		near("3rd day after: 11/12 of the way", 50 + 17.5 * 11 / 12, TempCurves.seasonBase(in, false, q));
		in.subPos = 3 + 3.0 / 8 + 0.3 / 8;
		near("4th day after: step value", 67.5, TempCurves.seasonBase(in, false, q));
		// tropical: Late Dry (67.5) -> Early Wet (82.5) is tropical pos 3 = sub-season pos 6 + ... (SeasonTime mapping)
		near("tropical pos of sub 0 = Mid Wet", 4.5, TempCurves.tropicalPos(0));
		near("tropical pos of sub 1 = Late Wet", 5, TempCurves.tropicalPos(1));
		in.climate = Climate.TROPICAL;
		in.subPos = 9 - 0.9 / 8;
		in.tropical = 2;
		near("tropical last day before the wet season: 5/12", 67.5 + 15 * 5.0 / 12, TempCurves.seasonBase(in, false, q));
		in.climate = Climate.ARID;
		near("arid has no gradient", 82.5, TempCurves.seasonBase(in, false, q));
		// nights run one day ahead: the last day before summer at midnight reads tomorrow's value
		in.climate = Climate.TEMPERATE;
		in.sky = true;
		in.y = 70;
		in.sub = 2;
		in.subPos = 3 - 4.0 / 8 + 0.1 / 8;
		in.dayTime = 18000;
		near("midnight reads the next day", 50 + 17.5 / 12, TempCurves.seasonBase(in, false, q));
		in.dayTime = 6000;
		near("noon reads today", 50, TempCurves.seasonBase(in, false, q));
	}

	/** CSW-H45: CS-138 (row temperature #107): day fluctuation picked per half day, under halfway to the nearest neighbor. */
	static void fluctuation() {
		eq("fluctuation on by default", true, P.dayFluctuation);
		near("limit: band middles 17.5 away", 0.25 * 17.5, TempCurves.fluctuationLimit(50, 50, 50, P));
		near("limit: neighbor season nearer", 0.25 * 5, TempCurves.fluctuationLimit(50, 45, 50, P));
		near("limit: on an edge, middles 7.5 away", 0.25 * 7.5, TempCurves.fluctuationLimit(25, 25, 25, P));
		eq("same pick all day", TempCurves.fluctuationPick(100), TempCurves.fluctuationPick(11999));
		eq("night picks anew", false, TempCurves.fluctuationPick(100) == TempCurves.fluctuationPick(12000));
		double lo = 1, hi = -1;
		for (long d = 0; d < 2000; d++) {
			double f = TempCurves.fluctuationPick(d * 12000);
			lo = Math.min(lo, f);
			hi = Math.max(hi, f);
		}
		eq("picks inside -1..1 and spread", true, lo >= -1 && hi <= 1 && lo < -0.9 && hi > 0.9);
		// a temperate winter keeps snowing: the pick never lifts it past 24.9 from y48 up
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = Climate.TEMPERATE;
		in.y = 56;
		in.sky = true;
		in.sub = 10;
		in.subPos = 10.5;
		in.subDays = 8;
		boolean allSnow = true, anyBelow = false;
		for (long d = 0; d < 200; d++) {
			in.dayTime = d * 12000 + 6000;
			double t = TempCurves.seasonBase(in, true, P);
			allSnow &= TempCurves.precipSnows(in, P);
			anyBelow |= t < 24.9 - 1e-9;
			if (t > 24.9 + 1e-9) allSnow = false;
		}
		eq("winter never lifted past 24.9", true, allSnow);
		eq("winter fluctuates downward", true, anyBelow);
	}

	/**
	 * CSW-H55: CS-197 precipitation (row temperature #117): one bool from season type, time of day, gradient and day
	 * fluctuation; fixed height snowlines; pits; cave values; the 25 edge matches the levels. A grid over every climate x
	 * 12 sub-seasons x days 1 and 5 x noon and midnight x 64 fluctuation picks.
	 */
	static void precipitation() {
		eq("fluctuation share 0.25 (CS-196)", true, Math.abs(P.fluctuationShare - 0.25) < 1e-9);
		long[] times = {6000, 18000};
		int[] days = {0, 4};
		int bad = 0, levelMismatch = 0, cells = 0;
		int[] snowCount = new int[Climate.values().length];
		for (Climate c : Climate.values()) {
			for (int sub = 0; sub < 12; sub++) {
				for (int day : days) {
					for (long tod : times) {
						for (int k = 0; k < 64; k++) {
							TempCurves.Inputs in = inputs(c, sub, day, tod + 24000L * k, 64);
							boolean snow = TempCurves.precipSnows(in, P);
							cells++;
							if (snow) snowCount[c.ordinal()]++;
							switch (c) {
								case FROZEN, EXTREME_COLD, PERMANENT_WINTER -> bad += snow ? 0 : 1;
								case TROPICAL, DRY, ARID, PERMANENT_SUMMER, SEASONLESS -> bad += snow ? 1 : 0;
								default -> { }
							}
							// HUD agreement at y64 (no height offset, no weather): snow exactly when the level is cold or colder
							if (c != Climate.PERMANENT_SPRING && c != Climate.PERMANENT_AUTUMN) {
								double t = TempCurves.seasonBase(in, TempCurves.lowered(c, 64, P), P) + TempCurves.timeOffset(in.dayTime, P);
								boolean cold = TempScale.levelOf(t, P).ordinal() <= Level.COLD.ordinal();
								if (cold != snow) levelMismatch++;
							}
						}
					}
				}
			}
		}
		eq("grid: always-snow and never-snow climates hold (" + cells + " cells)", 0, bad);
		eq("grid: snow iff the level reads cold or colder", 0, levelMismatch);
		System.out.println("CSW-H55 snow cells per climate of " + (cells / Climate.values().length) + ":");
		for (Climate c : Climate.values()) System.out.println("  " + c + " " + snowCount[c.ordinal()]);
		// temperate: winter snows day and night at every pick; summer and spring nights rain
		eq("temperate mid winter noon snows", true, snows(Climate.TEMPERATE, 10, 4, 6000, 64));
		eq("temperate mid winter midnight snows", true, snows(Climate.TEMPERATE, 10, 4, 18000, 64));
		eq("temperate mid summer midnight rains", false, snows(Climate.TEMPERATE, 4, 4, 18000, 64));
		eq("temperate mid spring midnight rains (35)", false, snows(Climate.TEMPERATE, 1, 4, 18000, 64));
		// cold: winter snows, summer rains, a cold spring night snows from the ground up
		eq("cold mid winter noon snows", true, snows(Climate.COLD, 10, 4, 6000, 64));
		eq("cold mid summer noon rains", false, snows(Climate.COLD, 4, 4, 6000, 64));
		eq("cold mid spring midnight snows (17.5)", true, snows(Climate.COLD, 1, 4, 18000, 64));
		eq("cold mid spring noon rains (32.5)", false, snows(Climate.COLD, 1, 4, 6000, 64));
		// fixed height snowlines: always snow from the line up, whatever the season; a warm winter keeps them
		eq("temperate summer y320 snows", true, snows(Climate.TEMPERATE, 4, 4, 6000, 320));
		eq("temperate summer y319 rains", false, snows(Climate.TEMPERATE, 4, 4, 6000, 319));
		eq("cold summer y192 snows", true, snows(Climate.COLD, 4, 4, 6000, 192));
		eq("cold summer y191 rains", false, snows(Climate.COLD, 4, 4, 6000, 191));
		eq("tropical y448 snows", true, snows(Climate.TROPICAL, 4, 4, 6000, 448));
		eq("tropical y447 rains", false, snows(Climate.TROPICAL, 4, 4, 6000, 447));
		eq("frozen y48 snows", true, snows(Climate.FROZEN, 4, 4, 6000, 48));
		// height never decides below the line (the old height rule snowed temperate spring from y280)
		eq("temperate spring noon y300 rains", false, snows(Climate.TEMPERATE, 1, 4, 6000, 300));
		eq("temperate spring noon y64 rains", false, snows(Climate.TEMPERATE, 1, 4, 6000, 64));
		// pits: below y48 the y48 answer; nothing below y16; snow layers from y32
		for (int sub = 0; sub < 12; sub++) {
			for (long tod : times) {
				eq("pit y20 = y48 (temperate sub " + sub + " t" + tod + ")", snows(Climate.TEMPERATE, sub, 4, tod, 48),
						snows(Climate.TEMPERATE, sub, 4, tod, 20));
			}
		}
		eq("nothing falls at y15", false, TempCurves.precipReaches(15, P));
		eq("falls at y16", true, TempCurves.precipReaches(16, P));
		eq("no snow layer at y31", false, TempCurves.snowLayerReaches(31, P));
		eq("snow layer at y32", true, TempCurves.snowLayerReaches(32, P));
		// cave biomes: their own value decides
		TempCurves.Inputs cave = inputs(Climate.SEASONLESS, 4, 4, 6000, 30);
		cave.cave = 17.5;
		eq("ice cave snows", true, TempCurves.precipSnows(cave, P));
		cave.cave = 67.5;
		eq("lush cave rains", false, TempCurves.precipSnows(cave, P));
		// permanent islands: spring and autumn snow in the world's winter, summer never
		eq("permanent spring in world winter snows", true, snows(Climate.PERMANENT_SPRING, 10, 4, 6000, 100));
		eq("permanent spring in world summer rains", false, snows(Climate.PERMANENT_SPRING, 4, 4, 18000, 100));
		eq("permanent summer in world winter rains", false, snows(Climate.PERMANENT_SUMMER, 10, 4, 18000, 100));
		// the 25 edge: a value of exactly 25 reads chilly and rains
		TempParams q = new TempParams();
		q.dayFluctuation = false;
		q.night = 0;
		q.cold = new double[]{25, 25, 25, 25, 25, 25, 25, 25, 25, 25, 25, 25};
		q.snowRegion = false;
		eq("25 reads chilly", Level.CHILLY, TempScale.levelOf(25, q));
		eq("25 rains", false, TempCurves.precipSnows(inputs(Climate.COLD, 4, 4, 6000, 64), q));
	}

	private static TempCurves.Inputs inputs(Climate c, int sub, int day, long dayTime, double y) {
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = c;
		in.sub = sub;
		in.subDays = 8;
		in.subPos = sub + (day + 0.5) / 8;
		in.tropical = (int) Math.floor(TempCurves.tropicalPos(in.subPos));
		in.dayTime = dayTime + 24000L * (sub * 8 + day);
		in.y = y;
		in.sky = true;
		return in;
	}

	private static boolean snows(Climate c, int sub, int day, long dayTime, double y) {
		return TempCurves.precipSnows(inputs(c, sub, day, dayTime, y), P);
	}

	/**
	 * CSW-H58 (CS-208, row temperature #117): every cave biome of the pack's jars is in the default cave list, so none
	 * falls back to Serene Seasons for rain or snow; the by-depth Terralith caves are written "depth" and read back as
	 * NaN (temperature by depth), 26.4's ice caves read cold like Terralith's.
	 */
	static void caveList() {
		java.util.Map<String, Double> c = TempParams.defaultCaves();
		String[] all = {"minecraft:lush_caves", "minecraft:dripstone_caves", "minecraft:deep_dark", "frostbittenbackport:ice_caves",
				"terralith:cave/andesite_caves", "terralith:cave/crystal_caves", "terralith:cave/deep_caves",
				"terralith:cave/desert_caves", "terralith:cave/diorite_caves", "terralith:cave/frostfire_caves",
				"terralith:cave/fungal_caves", "terralith:cave/granite_caves", "terralith:cave/ice_caves",
				"terralith:cave/infested_caves", "terralith:cave/mantle_caves", "terralith:cave/thermal_caves",
				"terralith:cave/tuff_caves", "terralith:cave/underground_jungle"};
		for (String id : all) eq("cave list has " + id, true, c.containsKey(id));
		near("26.4 ice caves cold", 17.5, c.get("frostbittenbackport:ice_caves"));
		eq("andesite caves by depth", true, Double.isNaN(c.get("terralith:cave/andesite_caves")));
		java.util.List<String> lines = TempParams.caveLines(c);
		eq("depth written as depth", true, lines.contains("terralith:cave/tuff_caves=depth"));
		java.util.List<String> bad = new java.util.ArrayList<>();
		java.util.Map<String, Double> back = TempParams.parseCaves(lines, bad);
		eq("round trip: no bad lines", 0, bad.size());
		eq("round trip: same size", c.size(), back.size());
		eq("round trip: depth back to NaN", true, Double.isNaN(back.get("terralith:cave/tuff_caves")));
		near("round trip: lush value", 67.5, back.get("minecraft:lush_caves"));
	}

	/**
	 * CSW-H59 (CS-214, the blizzard and frozen-snow rulings, row temperature #117): Terralith's fungal caves read
	 * temperate (50, not depth); a cave column open to the sky at precipDecisionY (y48) takes the surface season's
	 * answer, a covered one does not; blizzards only in winter in climates whose snow is seasonal; the frozen climate
	 * snows in summer (its biomes declare snow in data).
	 */
	static void caveSkyAndBlizzard() {
		TempParams q = new TempParams();
		java.util.Map<String, Double> c = TempParams.defaultCaves();
		near("fungal caves temperate (CS-214)", 50.0, c.get("terralith:cave/fungal_caves"));
		eq("tuff caves still by depth", true, Double.isNaN(c.get("terralith:cave/tuff_caves")));
		eq("pit open at y48: y20 position", true, TempCurves.caveOpen(48, 20, q));
		eq("ravine floor y30: open", true, TempCurves.caveOpen(30, 20, q));
		eq("covered at y49: not open", false, TempCurves.caveOpen(49, 20, q));
		eq("cave mouth y70 open at its own height", true, TempCurves.caveOpen(70, 70, q));
		eq("cave under a y90 roof at y70: not open", false, TempCurves.caveOpen(90, 70, q));
		for (int sub = 0; sub < 12; sub++) {
			boolean winter = sub >= 9;
			eq("temperate blizzard sub " + sub, winter, TempCurves.blizzardClimate(TempCurves.Climate.TEMPERATE, sub));
			eq("cold blizzard sub " + sub, winter, TempCurves.blizzardClimate(TempCurves.Climate.COLD, sub));
			eq("permanent autumn blizzard sub " + sub, winter, TempCurves.blizzardClimate(TempCurves.Climate.PERMANENT_AUTUMN, sub));
			eq("frozen never a blizzard sub " + sub, false, TempCurves.blizzardClimate(TempCurves.Climate.FROZEN, sub));
			eq("extreme cold never a blizzard sub " + sub, false, TempCurves.blizzardClimate(TempCurves.Climate.EXTREME_COLD, sub));
			eq("permanent winter never a blizzard sub " + sub, false, TempCurves.blizzardClimate(TempCurves.Climate.PERMANENT_WINTER, sub));
			eq("tropical never a blizzard sub " + sub, false, TempCurves.blizzardClimate(TempCurves.Climate.TROPICAL, sub));
		}
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = TempCurves.Climate.FROZEN;
		in.y = 100;
		in.sub = 4;
		in.dayTime = 6000;
		eq("frozen snows in Mid Summer at noon", true, TempCurves.precipSnows(in, q));
	}

	private static void near(String what, double want, double got) {
		if (Math.abs(want - got) < 1e-6) ok(what);
		else fail(what, want, got);
	}

	private static void eq(String what, Object want, Object got) {
		if (want.equals(got)) ok(what);
		else fail(what, want, got);
	}

	private static void ok(String what) {
		oks++;
		System.out.println("ok   " + what);
	}

	private static void fail(String what, Object want, Object got) {
		fails++;
		System.out.println("FAIL " + what + ": want " + want + ", got " + got);
	}
}
