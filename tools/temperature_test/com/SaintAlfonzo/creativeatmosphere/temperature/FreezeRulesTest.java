// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.TempCurves.Climate;

/**
 * Headless checks of the water freezing rules (plan_cold_sweat.md 2.12 and 11.5; rows temperature #17, #84) against
 * the shipped defaults. Run by tools/test_temperature.sh. Test ids: CSW-H22 open and covered edges, CSW-H23 which
 * climates and seasons freeze or thaw, CSW-H24 frozen ocean patch rate and the cost numbers.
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
		check("openAt is the top of cold", F.openAt == P.edges[1]);
		check("coveredAt is the top of freezing", F.coveredAt == P.edges[0]);
		check("open 25 freezes", FreezeRules.freezes(25, true, F));
		check("open 25.1 does not freeze, thaws", !FreezeRules.freezes(25.1, true, F) && FreezeRules.thaws(25.1, true, F));
		check("open 25 does not thaw", !FreezeRules.thaws(25, true, F));
		check("covered 10 freezes", FreezeRules.freezes(10, false, F));
		check("covered 10.1 thaws", !FreezeRules.freezes(10.1, false, F) && FreezeRules.thaws(10.1, false, F));
		check("covered 20 does not freeze, open 20 does", !FreezeRules.freezes(20, false, F) && FreezeRules.freezes(20, true, F));
		for (double t = 0; t <= 100; t += 0.5) {
			for (boolean open : new boolean[] {true, false}) {
				if (FreezeRules.freezes(t, open, F) == FreezeRules.thaws(t, open, F)) {
					check("exactly one of freeze and thaw at " + t, false);
					return;
				}
			}
		}
		check("every temperature either freezes or thaws", true);
	}

	// CSW-H23
	static void climates() {
		// frozen and extreme cold freeze all year, never thaw
		for (int sub = 0; sub < 12; sub++) {
			double fz = TempCurves.base(Climate.FROZEN, sub, 0, P);
			check("frozen sub " + sub + " freezes open water", FreezeRules.freezes(fz, true, F) && !FreezeRules.thaws(fz, true, F));
			check("extreme cold sub " + sub + " freezes open water", FreezeRules.freezes(TempCurves.base(Climate.EXTREME_COLD, sub, 0, P), true, F));
		}
		// cold biomes: freeze Late Autumn to Early Spring, nothing in between, thaw in summer
		check("cold Early Spring freezes", FreezeRules.freezes(TempCurves.base(Climate.COLD, 0, 0, P), true, F));
		check("cold Mid Summer covered water does not freeze", !FreezeRules.freezes(TempCurves.base(Climate.COLD, 4, 0, P), false, F));
		check("cold Mid Summer thaws", FreezeRules.thaws(TempCurves.base(Climate.COLD, 4, 0, P), true, F));
		check("cold Late Autumn freezes", FreezeRules.freezes(TempCurves.base(Climate.COLD, 8, 0, P), true, F));
		check("cold Mid Winter freezes", FreezeRules.freezes(TempCurves.base(Climate.COLD, 10, 0, P), true, F));
		check("cold biomes could freeze", FreezeRules.couldFreeze(TempCurves.minBase(Climate.COLD, P), 0, F));
		// temperate winter (chilly) does not freeze at sea level, but does high up
		check("temperate winter at y64 does not freeze", !FreezeRules.freezes(TempCurves.base(Climate.TEMPERATE, 10, 0, P), true, F));
		check("temperate could not freeze at y64", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.TEMPERATE, P), 0, F));
		double hi = TempCurves.heightOffset(Climate.TEMPERATE.row(), 200, P);
		check("temperate winter at y200 freezes", FreezeRules.freezes(TempCurves.base(Climate.TEMPERATE, 10, 0, P) + hi, true, F));
		check("temperate could freeze at y200", FreezeRules.couldFreeze(TempCurves.minBase(Climate.TEMPERATE, P), hi, F));
		// warm biomes never: their ice (builds) is never thawed by this rule
		check("arid could not freeze", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.ARID, P), 0, F));
		check("tropical could not freeze", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.TROPICAL, P), 0, F));
		check("seasonless could not freeze", !FreezeRules.couldFreeze(TempCurves.minBase(Climate.SEASONLESS, P), 0, F));
		check("permanent winter freezes", FreezeRules.freezes(TempCurves.base(Climate.PERMANENT_WINTER, 4, 0, P), true, F));
		// underground water of a frozen biome reaches the cold join and stops freezing far down
		double deep = TempCurves.depth(-40, P.frozen, P);
		check("frozen biome water at y-40 does not freeze (" + deep + ")", !FreezeRules.freezes(deep, true, F));
	}

	// CSW-H24
	static void patchAndCost() {
		check("patch roll 0.1 goes through", FreezeRules.patchFreezes(0.1, F));
		check("patch roll 0.3 is held", !FreezeRules.patchFreezes(0.3, F));
		FreezeParams vanilla = new FreezeParams();
		vanilla.oceanPatchChance = 1;
		check("oceanPatchChance 1 = vanilla", FreezeRules.patchFreezes(0.999, vanilla));
		double s = FreezeRules.meanSeconds(3, F.freezeChance);
		check("one water block at randomTickSpeed 3: about 4.6 min (" + Math.round(s) + " s)", s > 250 && s < 300);
		check("chance 0: never", Double.isInfinite(FreezeRules.meanSeconds(3, 0)));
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
