// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.HeightRow;
import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Precip;
import com.SaintAlfonzo.creativeelements.temperature.TempScale.Level;
import com.SaintAlfonzo.creativeelements.temperature.TempScale.Unit;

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
		eq("snow: temperate winter y128", true, TempCurves.heightSnows(Climate.TEMPERATE, 10, 0, 128, P));
		eq("snow: temperate winter y100", false, TempCurves.heightSnows(Climate.TEMPERATE, 10, 0, 100, P));
		eq("snow: temperate spring y270", false, TempCurves.heightSnows(Climate.TEMPERATE, 1, 0, 270, P));
		eq("snow: temperate spring y280", true, TempCurves.heightSnows(Climate.TEMPERATE, 1, 0, 280, P));
		eq("snow: arid y320", false, TempCurves.heightSnows(Climate.ARID, 4, 4, 320, P));
		eq("snow: never at y64", false, TempCurves.heightSnows(Climate.FROZEN, 10, 0, 64, P));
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
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = Climate.TEMPERATE;
		in.sub = 1;
		in.y = 70;
		in.surfaceY = 66;
		in.sky = true;
		in.dayTime = 18000;
		TempCurves.Breakdown b = TempCurves.overworld(in, P);
		near("plains spring midnight (region, CS-48)", 50 - 15 + TempCurves.regionOffset(Climate.TEMPERATE, P), b.total);
		in.dayTime = 6000;
		in.rain = 1;
		in.precip = Precip.RAIN;
		near("plains spring noon rain (region)", 35 + TempCurves.regionOffset(Climate.TEMPERATE, P), TempCurves.overworld(in, P).total);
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
		near("inside a mountain: biome and region height", 50 + TempCurves.regionOffset(Climate.TEMPERATE, P), b.total);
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

	/** CSW-H28: CS-48, CS-49 (rows temperature #65, #66): snow line region, season blend, night lead, fluctuation. */
	static void region() {
		near("snow line temperate y128", 128, TempCurves.snowLine(Climate.TEMPERATE, P));
		near("snow line cold = heightStartY", 64, TempCurves.snowLine(Climate.COLD, P));
		near("region offset temperate -3", -3.0, Math.round(TempCurves.regionOffset(Climate.TEMPERATE, P) * 100) / 100.0);
		eq("in region y48", true, TempCurves.inRegion(Climate.TEMPERATE, 48, P));
		eq("not in region y128", false, TempCurves.inRegion(Climate.TEMPERATE, 128, P));
		eq("arid no region", false, TempCurves.inRegion(Climate.ARID, 70, P));
		// blend: a step at each change by default 0; 3 days over 8-day sub-seasons
		double[] v = {0, 10, 20};
		near("blend mid sub", 10, TempCurves.blended(v, 1.5, 3.0 / 8));
		near("blend on the change", 15, TempCurves.blended(v, 2.0, 3.0 / 8));
		near("blend just before", 12.5, TempCurves.blended(v, 2.0 - 3.0 / 32, 3.0 / 8));
		near("blend width 0 steps", 10, TempCurves.blended(v, 1.99, 0));
		near("blend wraps", 10, TempCurves.blended(v, 3.0, 3.0 / 8));
		// temperate winter in the region, noon, mid sub-season: lowered to regionSnowValue (25) with the offset
		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = Climate.TEMPERATE;
		in.y = 70;
		in.surfaceY = 70;
		in.sky = true;
		in.dayTime = 6000;
		in.sub = 10;
		in.subPos = 10.5;
		in.subDays = 8;
		near("region winter noon = 25", 25, TempCurves.overworld(in, P).total);
		eq("region winter snows by day", true, TempCurves.regionSnows(in, P));
		// mid autumn: no snow even at night
		in.sub = 7;
		in.subPos = 7.5;
		in.dayTime = 18000;
		eq("mid autumn night rain", false, TempCurves.regionSnows(in, P));
		// late autumn, a day before winter: night snows, noon rains (CS-48 edge sub-seasons)
		in.sub = 8;
		in.subPos = 9 - 1.0 / 8;
		in.dayTime = 18000;
		eq("late autumn last night snows", true, TempCurves.regionSnows(in, P));
		in.dayTime = 6000;
		eq("late autumn last noon rains", false, TempCurves.regionSnows(in, P));
		// above the line the height table applies as built
		in.y = 200;
		in.sub = 4;
		in.subPos = 4.5;
		near("above line summer", 67.5 + TempCurves.heightOffset(HeightRow.TEMPERATE, 200, P), TempCurves.overworld(in, P).total);
		// fluctuation off by default
		near("fluctuation off", 0, TempCurves.fluctuation(12345, P));
		TempParams f = new TempParams();
		f.fluctuation = true;
		near("fluctuation quarter wave", 2, TempCurves.fluctuation(30000, f));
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
