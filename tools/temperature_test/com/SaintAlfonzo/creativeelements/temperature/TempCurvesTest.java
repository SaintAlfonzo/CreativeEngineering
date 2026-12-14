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
		gradient();
		fluctuation();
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
		near("region winter noon = 25", 25, TempCurves.overworld(in, q).total);
		eq("region winter snows by day", true, TempCurves.regionSnows(in, q));
		// CS-174: winter snows from y48 all the way up; height cooling adds on top
		in.y = 100;
		near("winter y100 = 25 + height", 25 + TempCurves.heightOffset(HeightRow.TEMPERATE, 100, q), TempCurves.overworld(in, q).total);
		eq("winter y100 snows", true, TempCurves.snows(in, q));
		in.y = 40;
		eq("winter y40 below the line: height never decides", false, TempCurves.snows(in, q));
		in.y = 56;
		// mid autumn: no snow even at night
		in.sub = 7;
		in.subPos = 7.5;
		in.dayTime = 18000;
		eq("mid autumn night rain", false, TempCurves.snows(in, q));
		// late autumn, the last day before winter: inside the gradient; night snows, noon rains (CS-48 edge sub-seasons)
		in.sub = 8;
		in.subPos = 9 - 0.5 / 8;
		in.dayTime = 18000;
		eq("late autumn last night snows", true, TempCurves.snows(in, q));
		in.dayTime = 6000;
		eq("late autumn last noon rains", false, TempCurves.snows(in, q));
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
		near("limit: band middles 17.5 away", 0.45 * 17.5, TempCurves.fluctuationLimit(50, 50, 50, P));
		near("limit: neighbor season nearer", 0.45 * 5, TempCurves.fluctuationLimit(50, 45, 50, P));
		near("limit: on an edge, middles 7.5 away", 0.45 * 7.5, TempCurves.fluctuationLimit(25, 25, 25, P));
		eq("same pick all day", TempCurves.fluctuationPick(100), TempCurves.fluctuationPick(11999));
		eq("night picks anew", false, TempCurves.fluctuationPick(100) == TempCurves.fluctuationPick(12000));
		double lo = 1, hi = -1;
		for (long d = 0; d < 2000; d++) {
			double f = TempCurves.fluctuationPick(d * 12000);
			lo = Math.min(lo, f);
			hi = Math.max(hi, f);
		}
		eq("picks inside -1..1 and spread", true, lo >= -1 && hi <= 1 && lo < -0.9 && hi > 0.9);
		// a temperate winter keeps snowing: the pick never lifts it past 25 from y48 up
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
			allSnow &= TempCurves.snows(in, P);
			anyBelow |= t < 25 - 1e-9;
			if (t > 25 + 1e-9) allSnow = false;
		}
		eq("winter never lifted past 25", true, allSnow);
		eq("winter fluctuates downward", true, anyBelow);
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
