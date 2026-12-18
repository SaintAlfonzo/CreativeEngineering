// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

/** Offline checks of roofs and rooms (RoomRules, TempCurves.indoors; row temperature #136). Run by tools/test_temperature.sh. */
public final class RoomRulesTest {

	static int ok, bad;

	static void near(String what, double got, double want) {
		if (Math.abs(got - want) < 1e-6) ok++;
		else {
			bad++;
			System.out.println("FAIL " + what + ": " + got + ", want " + want);
		}
	}

	public static void main(String[] args) {
		TempParams p = new TempParams();
		HeatParams h = new HeatParams();
		double c = TempScale.comfortableCenter(p), lv = p.levelPoints;
		near("cold roof", RoomRules.comfort(17.5, h.roofLevels, p), 17.5 + 0.5 * lv);
		near("cold room", RoomRules.comfort(17.5, h.roomLevels, p), 17.5 + 1.25 * lv);
		near("hot room", RoomRules.comfort(90, h.roomLevels, p), 90 - 1.25 * lv);
		near("never past the middle, cold", RoomRules.comfort(c - 3, h.roomLevels, p), c);
		near("never past the middle, hot", RoomRules.comfort(c + 3, h.roomLevels, p), c);
		// Volumes (CA-30, CA-36): campfire and furnace 1000, Hearth 12000, Boiler and Icebox 2000; nothing over 12000 is a room
		near("largest room", h.roomMaxAir, 12000);
		near("campfire in a hut", RoomRules.spread(75, h.roomFullAir), 1);
		near("campfire in a 1000 room", RoomRules.spread(1000, h.roomFullAir), 1);
		near("campfire in a 1785 hall", RoomRules.spread(1785, h.roomFullAir), 1000.0 / 1785);
		near("campfire in a 4000 hall", RoomRules.spread(4000, h.roomFullAir), 0.25);
		near("Hearth in a 3213 hall", RoomRules.spread(3213, h.hearthAir), 1);
		near("Hearth in the largest room", RoomRules.spread(h.roomMaxAir, h.hearthAir), 1);
		near("Boiler in a 4000 hall", RoomRules.spread(4000, h.boilerAir), 0.5);
		near("Icebox in a 8000 hall", RoomRules.spread(8000, h.iceboxAir), 0.25);

		double cold = 36.25;
		near("campfire", RoomRules.heat(cold, new double[] {32.5}, new double[] {82.5}, 1), 32.5);
		near("three campfires stop at their own temperature", RoomRules.heat(cold, new double[] {32.5, 32.5, 32.5}, new double[] {82.5, 82.5, 82.5}, 3), 82.5 - cold);
		near("ice cools a warm room", RoomRules.heat(60, new double[] {-25}, new double[] {25}, 1), -25);
		near("ice does nothing to a colder room", RoomRules.heat(20, new double[] {-25}, new double[] {25}, 1), 0);
		near("a cool heater does nothing to a hotter room", RoomRules.heat(80, new double[] {25}, new double[] {75}, 1), 0);

		near("no heater: 10% outside", RoomRules.room(17.5, new double[0], new double[0], 0, p, h), cold + (17.5 - cold) * 0.1);
		near("heated", RoomRules.room(17.5, new double[] {37.5}, new double[] {74.99}, 1, p, h), 73.75 + (17.5 - 73.75) * 0.1);
		near("a comfortable place stays", RoomRules.room(c, new double[0], new double[0], 0, p, h), c);

		TempCurves.Inputs in = new TempCurves.Inputs();
		in.climate = TempCurves.Climate.TEMPERATE;
		in.sub = 10;
		in.y = 64;
		in.sky = true;
		in.rain = 1;
		in.precip = TempCurves.Precip.SNOW;
		in.dayTime = 18000;
		double at = TempCurves.overworld(TempCurves.indoors(in, p), p).total;
		for (long t = 0; t < 10 * 24000; t += 12000) {
			in.dayTime = t;
			near("no time, weather or fluctuation indoors, " + t, TempCurves.overworld(TempCurves.indoors(in, p), p).total, at);
		}
		in.surfaceY = 70;
		in.y = 10;
		TempCurves.Inputs up = in.copy();
		up.y = 70;
		near("a room underground has the surface outside", TempCurves.overworld(TempCurves.indoors(in, p), p).total,
				TempCurves.overworld(TempCurves.indoors(up, p), p).total);
		in.cave = 32.5;
		near("in a cave biome too", TempCurves.overworld(TempCurves.indoors(in, p), p).total,
				TempCurves.overworld(TempCurves.indoors(up, p), p).total);
		System.out.println(bad == 0 ? "ALL " + ok + " OK" : bad + " FAILED");
		if (bad > 0) System.exit(1);
	}
}
