// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import com.SaintAlfonzo.creativeelements.temperature.TempCurves.Climate;

/**
 * Headless checks of the phase 7 water freezing rules (plan_cold_sweat.md 2.12; row temperature #17) against the
 * shipped defaults. Run by tools/test_temperature.sh. Test ids: CSW-H22 freeze and thaw edges with hysteresis, CSW-H23
 * which climates and seasons freeze or thaw, CSW-H24 frozen ocean patch rate and the cost numbers.
 */
public final class FreezeRulesTest {

	private static int fails, oks;
	private static final TempParams P = TempParams.DEFAULTS;
	private static final FreezeParams F = FreezeParams.DEFAULTS;

	public static void main(String[] args) {
		edges();
		climates();
		patchAndCost();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	// CSW-H22
	static void edges() {
		check("freezeAt is the top of cold", F.freezeAt == P.edges[1]);
		check("thawAt is the top of chilly", F.thawAt == P.edges[2]);
		check("25 freezes", FreezeRules.freezes(25, F));
		check("25.1 does not freeze", !FreezeRules.freezes(25.1, F));
		check("39.9 does not thaw", !FreezeRules.thaws(39.9, F));
		check("40 thaws", FreezeRules.thaws(40, F));
		for (double t = 0; t <= 100; t += 0.5) {
			if (FreezeRules.freezes(t, F) && FreezeRules.thaws(t, F)) {
				check("never both at " + t, false);
				return;
			}
		}
		check("no temperature both freezes and thaws", true);
		FreezeParams bad = new FreezeParams();
		bad.freezeAt = 30;
		bad.thawAt = 20;
		check("thawAt below freezeAt is widened to freezeAt + minGap", FreezeRules.thawEdge(bad) == 35);
		check("widened config never both", !(FreezeRules.freezes(30, bad) && FreezeRules.thaws(30, bad)));
	}

	// CSW-H23
	static void climates() {
		// frozen and extreme cold freeze all year, never thaw
		for (int sub = 0; sub < 12; sub++) {
			double fz = TempCurves.base(Climate.FROZEN, sub, 0, P);
			check("frozen sub " + sub + " freezes", FreezeRules.freezes(fz, F) && !FreezeRules.thaws(fz, F));
			check("extreme cold sub " + sub + " freezes", FreezeRules.freezes(TempCurves.base(Climate.EXTREME_COLD, sub, 0, P), F));
		}
		// cold biomes: freeze Late Autumn to Early Spring, nothing in between, thaw in summer
		check("cold Early Spring freezes", FreezeRules.freezes(TempCurves.base(Climate.COLD, 0, 0, P), F));
		check("cold Mid Spring neither", !FreezeRules.freezes(TempCurves.base(Climate.COLD, 1, 0, P), F)
				&& !FreezeRules.thaws(TempCurves.base(Climate.COLD, 1, 0, P), F));
		check("cold Mid Summer thaws", FreezeRules.thaws(TempCurves.base(Climate.COLD, 4, 0, P), F));
		check("cold Late Autumn freezes", FreezeRules.freezes(TempCurves.base(Climate.COLD, 8, 0, P), F));
		check("cold Mid Winter freezes", FreezeRules.freezes(TempCurves.base(Climate.COLD, 10, 0, P), F));
		check("cold biomes could freeze", FreezeRules.couldFreeze(TempCurves.minBase(Climate.COLD, P), 0, F));
		// temperate winter (chilly) does not freeze at sea level, but does high up
		check("temperate winter at y64 does not freeze", !FreezeRules.freezes(TempCurves.base(Climate.TEMPERATE, 10, 0, P), F));
		check("temperate could not freeze at y64", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.TEMPERATE, P), 0, F));
		double hi = TempCurves.heightOffset(Climate.TEMPERATE.row(), 200, P);
		check("temperate winter at y200 freezes", FreezeRules.freezes(TempCurves.base(Climate.TEMPERATE, 10, 0, P) + hi, F));
		check("temperate could freeze at y200", FreezeRules.couldFreeze(TempCurves.minBase(Climate.TEMPERATE, P), hi, F));
		// warm biomes never: their ice (builds) is never thawed by this rule
		check("arid could not freeze", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.ARID, P), 0, F));
		check("tropical could not freeze", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.TROPICAL, P), 0, F));
		check("seasonless could not freeze", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.SEASONLESS, P), 0, F));
		check("permanent winter freezes", FreezeRules.freezes(TempCurves.base(Climate.PERMANENT_WINTER, 4, 0, P), F));
		// underground water of a frozen biome reaches the cold join and stops freezing far down
		double deep = TempCurves.depth(-40, P.frozen, P);
		check("frozen biome water at y-40 does not freeze (" + deep + ")", !FreezeRules.freezes(deep, F));
	}

	// CSW-H24
	static void patchAndCost() {
		check("patch roll 0.1 goes through", FreezeRules.patchFreezes(0.1, F));
		check("patch roll 0.3 is held", !FreezeRules.patchFreezes(0.3, F));
		FreezeParams vanilla = new FreezeParams();
		vanilla.oceanPatchChance = 1;
		check("oceanPatchChance 1 = vanilla", FreezeRules.patchFreezes(0.999, vanilla));
		double s = FreezeRules.meanSeconds(3, F.freezeChance);
		check("one covered neighbor at randomTickSpeed 3: about 27 min (" + Math.round(s) + " s)", s > 1500 && s < 1800);
		double seed = FreezeRules.seedColumnSeconds(F);
		check("one column looked at about every 205 s (" + seed + ")", Math.abs(seed - 204.8) < 0.01);
		FreezeParams off = new FreezeParams();
		off.seedOneIn = 0;
		check("seedOneIn 0: never", Double.isInfinite(FreezeRules.seedColumnSeconds(off)));
	}

	static void check(String what, boolean ok) {
		if (ok) {
			oks++;
		} else {
			fails++;
			System.out.println("FAIL " + what);
		}
	}
}
