// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.MobRules.Kind;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * Headless checks of the visible body cue rules (row temperature #96, CS-182; temperature/CueRules). Run by
 * tools/test_temperature.sh. Test ids: CSW-H39 the cue byte and who shows what, CSW-H40 rates and strength by level,
 * the particle setting and mob wetness.
 */
public final class CueRulesTest {

	private static int fails, oks;

	public static void main(String[] args) {
		packAndShown();
		rates();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	// CSW-H39
	static void packAndShown() {
		check("comfortable and dry packs to 0 (never sent)", CueRules.pack(Level.COMFORTABLE, 0) == 0);
		for (Level l : Level.values()) {
			for (int w = 0; w <= 3; w++) {
				int c = CueRules.pack(l, w);
				if (CueRules.level(c) != l || CueRules.wet(c) != w || c < 0 || c > 127) {
					check("round trip " + l + " wet " + w, false);
					return;
				}
			}
		}
		check("every level and wet bucket round-trips in one byte", true);
		check("breath packs apart from the level (temperature #145)", CueRules.breath(CueRules.pack(Level.HOT, 3, 2)) == Level.COLD
				&& CueRules.level(CueRules.pack(Level.HOT, 3, 2)) == Level.HOT && CueRules.wet(CueRules.pack(Level.HOT, 3, 2)) == 3);
		check("a mob's breath is its level's", CueRules.breath(CueRules.pack(Level.FREEZING, 0)) == Level.FREEZING
				&& CueRules.breath(CueRules.pack(Level.HOT, 0)) == Level.COMFORTABLE);
		check("hands shake at cold, more at freezing (temperature #144)", CueRules.handShake(Level.CHILLY) == 0
				&& CueRules.handShake(Level.COLD) > 0 && CueRules.handShake(Level.FREEZING) > CueRules.handShake(Level.COLD));
		check("wet bucket clamps to 3", CueRules.wet(CueRules.pack(Level.HOT, 9)) == 3);
		check("dry under 0.05", CueRules.wetBucket(0.04) == 0 && CueRules.wetBucket(Double.NaN) == 0);
		check("buckets 1, 2, 3 at 0.2, 0.5, 1", CueRules.wetBucket(0.2) == 1 && CueRules.wetBucket(0.5) == 2
				&& CueRules.wetBucket(1) == 3);
		check("cold shown only when it breathes", CueRules.shown(Level.COLD, false, true) == Level.COMFORTABLE
				&& CueRules.shown(Level.COLD, true, false) == Level.COLD);
		check("hot shown only when it sweats", CueRules.shown(Level.HOT, true, false) == Level.COMFORTABLE
				&& CueRules.shown(Level.HOT, false, true) == Level.HOT);
		check("animals, villagers, generic and Nether heat mobs breathe and sweat", CueRules.breathes(Kind.ANIMAL)
				&& CueRules.breathes(Kind.VILLAGER) && CueRules.breathes(Kind.GENERIC) && CueRules.sweats(Kind.HEAT));
		boolean none = true;
		for (Kind k : new Kind[] {Kind.SKELETON, Kind.ZOMBIE, Kind.FIRE, Kind.SLIME, Kind.MAGMA_CUBE, Kind.FROZEN,
				Kind.IMMUNE, Kind.WATER, Kind.BUG, Kind.FLESH, Kind.CREEPER}) {
			none &= !CueRules.breathes(k) && !CueRules.sweats(k);
		}
		check("undead, slimes, fire, frozen, immune, water, bugs, flesh and creepers show neither", none);
	}

	// CSW-H40
	static void rates() {
		check("no breath or sweat when comfortable", CueRules.breathEvery(Level.COMFORTABLE) == 0
				&& CueRules.sweatEvery(Level.COMFORTABLE) == 0);
		check("no breath on the hot side, no sweat on the cold side", CueRules.breathEvery(Level.HOT) == 0
				&& CueRules.sweatEvery(Level.COLD) == 0);
		check("breath more often and more opaque the colder", CueRules.breathEvery(Level.CHILLY) > CueRules.breathEvery(Level.COLD)
				&& CueRules.breathEvery(Level.COLD) > CueRules.breathEvery(Level.FREEZING)
				&& CueRules.breathAlpha(Level.CHILLY) < CueRules.breathAlpha(Level.COLD)
				&& CueRules.breathAlpha(Level.COLD) < CueRules.breathAlpha(Level.FREEZING)
				&& CueRules.breathPuffs(Level.CHILLY) < CueRules.breathPuffs(Level.FREEZING));
		check("breath alpha within 0 to 1", CueRules.breathAlpha(Level.FREEZING) <= 1 && CueRules.breathAlpha(Level.CHILLY) > 0);
		check("sweat more often and larger the hotter", CueRules.sweatEvery(Level.WARM) > CueRules.sweatEvery(Level.HOT)
				&& CueRules.sweatEvery(Level.HOT) > CueRules.sweatEvery(Level.BURNING)
				&& CueRules.sweatScale(Level.WARM) < CueRules.sweatScale(Level.HOT)
				&& CueRules.sweatScale(Level.HOT) < CueRules.sweatScale(Level.BURNING));
		check("drops more often and larger the wetter", CueRules.dripEvery(0) == 0 && CueRules.dripEvery(1) > CueRules.dripEvery(2)
				&& CueRules.dripEvery(2) > CueRules.dripEvery(3) && CueRules.dripScale(1) < CueRules.dripScale(3));
		check("particles all: as is; decreased: half as often; minimal: none", CueRules.withSetting(12, 0) == 12
				&& CueRules.withSetting(12, 1) == 24 && CueRules.withSetting(12, 2) == 0 && CueRules.withSetting(0, 0) == 0);
		// due fires exactly once per interval for any entity id
		int hits = 0;
		for (int t = 0; t < 600; t++) if (CueRules.due(t, 12345, 30)) hits++;
		check("due: 20 times in 600 ticks at every 30 (" + hits + ")", hits == 20);
		check("due never at interval 0", !CueRules.due(0, 0, 0));
		// mob wetness: out of water it drips soaked, wet, a little, then stops
		int t = CueRules.mobWetTimer(0, true, false);
		check("water fills the timer", t == CueRules.MOB_WET_TICKS && CueRules.mobWetBucket(t) == 3);
		for (int i = 0; i < 150; i++) t = CueRules.mobWetTimer(t, false, false);
		check("150 ticks after: wet (" + CueRules.mobWetBucket(t) + ")", CueRules.mobWetBucket(t) == 2);
		for (int i = 0; i < 150; i++) t = CueRules.mobWetTimer(t, false, false);
		check("300 ticks after: dry", t == 0 && CueRules.mobWetBucket(t) == 0);
		t = CueRules.mobWetTimer(0, false, true);
		check("rain keeps a dry mob a little wet", CueRules.mobWetBucket(t) == 1);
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
