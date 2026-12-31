// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import com.SaintAlfonzo.creativeatmosphere.temperature.EffectRules.Feature;
import com.SaintAlfonzo.creativeatmosphere.temperature.TempScale.Level;

/**
 * Headless checks of the phase 3 rules (plan_cold_sweat.md 2.6, 2.13, EX-9, EX-16, CS-33; rows temperature #6, #191, #27,
 * #33, #52; CSW-H26 level effect swaps, CS-106; CSW-H60 no heat slowness, burning sprints, CS-217) against the shipped defaults (EffectParams.DEFAULTS = the config defaults). Run by tools/test_temperature.sh.
 */
public final class EffectRulesTest {

	private static int fails, oks;
	private static final TempParams P = TempParams.DEFAULTS;
	private static final EffectParams E = EffectParams.DEFAULTS;

	public static void main(String[] args) {
		features();
		tradeOff();
		damage();
		frost();
		coldSweat();
		bow();
		swaps();
		System.out.println(fails == 0 ? "ALL " + oks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static void features() {
		// every feature is on for its own level and every more extreme level on its side, off elsewhere
		for (Feature f : Feature.values()) {
			for (Level l : Level.values()) {
				boolean want = l.steps() != 0 && Integer.signum(l.steps()) == Integer.signum(f.from.steps())
						&& Math.abs(l.steps()) >= Math.abs(f.from.steps());
				if (EffectRules.has(l, f) != want) fail("has " + l + " " + f + " expected " + want);
				else oks++;
			}
		}
		eq("comfortable has nothing", false, EffectRules.hungry(Level.COMFORTABLE) || EffectRules.slowness(Level.COMFORTABLE));
		eq("freezing shivers (from cold)", true, EffectRules.has(Level.FREEZING, Feature.SHIVER));
		eq("freezing breath (from chilly)", true, EffectRules.has(Level.FREEZING, Feature.BREATH));
		eq("chilly no shiver", false, EffectRules.has(Level.CHILLY, Feature.SHIVER));
		eq("burning sways (from hot)", true, EffectRules.has(Level.BURNING, Feature.VIEW_SWAY));
		eq("warm no sway", false, EffectRules.has(Level.WARM, Feature.VIEW_SWAY));
		eq("hot no cold feature", false, EffectRules.has(Level.HOT, Feature.SLOW_ATTACK));
		eq("no sprint freezing", true, EffectRules.noSprint(Level.FREEZING));
		// CSW-H60 (CS-217, row temperature #103): burning may sprint at the normal cost; no heat level slows
		eq("burning may sprint (CS-217)", false, EffectRules.noSprint(Level.BURNING));
		eq("no slowness warm (CS-217)", false, EffectRules.slowness(Level.WARM));
		eq("no slowness hot (CS-217)", false, EffectRules.slowness(Level.HOT));
		eq("no slowness burning (CS-217)", false, EffectRules.slowness(Level.BURNING));
		eq("slowness cold", true, EffectRules.slowness(Level.COLD));
		eq("slowness freezing", true, EffectRules.slowness(Level.FREEZING));
		eq("costly sprint warm", true, EffectRules.costlySprint(Level.WARM, false));
		eq("costly sprint hot", true, EffectRules.costlySprint(Level.HOT, false));
		eq("burning sprints at the normal cost (CS-217)", false, EffectRules.costlySprint(Level.BURNING, false));
		eq("burning keeps the jump cost", true, EffectRules.has(Level.BURNING, Feature.COSTLY_SPRINT));
		eq("no costly sprint comfortable", false, EffectRules.costlySprint(Level.COMFORTABLE, false));
		eq("sprint cold", false, EffectRules.noSprint(Level.COLD));
		eq("mining fatigue cold", true, EffectRules.miningFatigue(Level.COLD));
		eq("mining fatigue hot", true, EffectRules.miningFatigue(Level.HOT));
		eq("no mining fatigue chilly", false, EffectRules.miningFatigue(Level.CHILLY));
		eq("hungry chilly", true, EffectRules.hungry(Level.CHILLY));
		eq("hungry burning", true, EffectRules.hungry(Level.BURNING));
		// 2.13: no sleeping at hot, burning, cold, freezing
		eq("sleep chilly", false, EffectRules.noSleep(Level.CHILLY));
		eq("sleep warm", false, EffectRules.noSleep(Level.WARM));
		eq("cold may sleep (CS-123)", false, EffectRules.noSleep(Level.COLD));
		eq("hot may sleep (CS-123)", false, EffectRules.noSleep(Level.HOT));
		eq("no sleep freezing", true, EffectRules.noSleep(Level.FREEZING));
		eq("no sleep burning", true, EffectRules.noSleep(Level.BURNING));
	}

	static void tradeOff() {
		near("speed warm", 0.05, EffectRules.speedBonus(Level.WARM, E));
		near("speed hot", 0.10, EffectRules.speedBonus(Level.HOT, E));
		near("speed burning = Speed III", 0.60, EffectRules.speedBonus(Level.BURNING, E));
		near("speed cold side", 0, EffectRules.speedBonus(Level.FREEZING, E));
		near("resist chilly", 0.05, EffectRules.resistance(Level.CHILLY, E));
		near("resist cold", 0.10, EffectRules.resistance(Level.COLD, E));
		near("resist freezing = Resistance III", 0.60, EffectRules.resistance(Level.FREEZING, E));
		near("resist hot side", 0, EffectRules.resistance(Level.BURNING, E));
		// what it applies to (temperature #191): ignores resistance, magic, thorns, tagged, melee
		eq("cold lowers a tagged source", true, EffectRules.coldLowers(false, false, false, true, false));
		eq("cold lowers a melee hit", true, EffectRules.coldLowers(false, false, false, false, true));
		eq("cold lowers thorns, which are magic", true, EffectRules.coldLowers(false, true, true, true, true));
		eq("cold leaves a mob's magic", false, EffectRules.coldLowers(false, true, false, false, true));
		eq("cold leaves tagged magic", false, EffectRules.coldLowers(false, true, false, true, false));
		eq("cold leaves what ignores Resistance", false, EffectRules.coldLowers(true, false, false, true, true));
		eq("cold leaves the rest", false, EffectRules.coldLowers(false, false, false, false, false));
	}

	static void damage() {
		near("peaceful none (EX-9)", 0, EffectRules.damage(0, 20, 0, E));
		near("easy stops at half a heart", 1, EffectRules.damage(1, 2, 0, E));
		near("easy full when healthy", 2, EffectRules.damage(1, 20, 0, E));
		near("easy at 1 hp none", 0, EffectRules.damage(1, 1, 0, E));
		near("normal kills", 2, EffectRules.damage(2, 1, 0, E));
		near("hard kills", 2, EffectRules.damage(3, 2, 0, E));
		near("grace none (EX-16)", 0, EffectRules.damage(3, 20, 100, E));
		eq("grace 1 hour", 72000, E.graceTicks);
		eq("damage every 3 s", 60, E.damageInterval);
	}

	static void frost() {
		eq("1 layer none", 0, EffectRules.frostStage(1.9, E));
		eq("2 layers feet", 1, EffectRules.frostStage(2, E));
		eq("9 layers feet", 1, EffectRules.frostStage(9.9, E));
		eq("10 layers hands", 2, EffectRules.frostStage(10, E));
		eq("12 layers shoulders", 3, EffectRules.frostStage(12, E));
		eq("16 layers shoulders", 3, EffectRules.frostStage(16, E));
		eq("melts warm", true, EffectRules.frostMelts(Level.WARM));
		eq("melts burning", true, EffectRules.frostMelts(Level.BURNING));
		eq("stays comfortable", false, EffectRules.frostMelts(Level.COMFORTABLE));
		eq("stays freezing", false, EffectRules.frostMelts(Level.FREEZING));
		eq("15 s", 300, E.frostTicks);
	}

	static void coldSweat() {
		near("cs 0", -100, EffectRules.coldSweatBody(0, P));
		near("cs freezing edge", -80, EffectRules.coldSweatBody(10, P));
		near("cs cold edge", -50, EffectRules.coldSweatBody(25, P));
		near("cs comfortable", 0, EffectRules.coldSweatBody(50, P));
		near("cs hot edge", 50, EffectRules.coldSweatBody(75, P));
		near("cs burning edge", 80, EffectRules.coldSweatBody(90, P));
		near("cs 100", 100, EffectRules.coldSweatBody(100, P));
		near("cs mid cold", -65, EffectRules.coldSweatBody(17.5, P));
		// data ranges (kubejs/data/cold_sweat/.../default_player.json): shiver from -40 is inside cold, sway from 40 inside hot
		eq("shiver starts in cold", Level.COLD, TempScale.levelOf(24.9, P));
		eq("cs just into cold below -40", true, EffectRules.coldSweatBody(24.9, P) < -40);
		eq("cs top of chilly above -40", true, EffectRules.coldSweatBody(25.1, P) > -50);
	}

	static void bow() {
		eq("bow every 4th tick", 4, EffectRules.bowTickEvery(E));
	}

	// CSW-H26: level effect swaps (CS-106, row temperature #52)
	static void swaps() {
		EffectRules.Swap A = EffectRules.Swap.APPLY, N = EffectRules.Swap.NONE, W = EffectRules.Swap.WAIT;
		eq("same level: nothing", N, EffectRules.swap(Level.COLD, Level.COLD, 1000, 0, false, E));
		eq("change after the 9 s cooldown: swap", A, EffectRules.swap(Level.CHILLY, Level.COLD, 1000, 800, false, E));
		eq("change inside the cooldown: waits", W, EffectRules.swap(Level.CHILLY, Level.COLD, 1000, 950, false, E));
		eq("queued change applies on the first evaluation after it", A, EffectRules.swap(Level.CHILLY, Level.COLD, 1150, 950, false, E));
		eq("back to the applied level inside the cooldown: nothing", N, EffectRules.swap(Level.CHILLY, Level.CHILLY, 1000, 950, false, E));
		eq("forced (safety check): at once", A, EffectRules.swap(Level.CHILLY, Level.COLD, 1000, 999, true, E));
		eq("missing effect inside the cooldown: waits (CS-136)", W, EffectRules.swap(Level.COLD, Level.COLD, 1000, 950, false, true, E));
		eq("missing effect after the cooldown: re-applied", A, EffectRules.swap(Level.COLD, Level.COLD, 1000, 800, false, true, E));
		check("safety check due after a minute", EffectRules.safetyDue(1200, 0, E) && !EffectRules.safetyDue(1199, 0, E));
		near("/effect give cold: body to cold's middle", 17.5, EffectRules.bodyForLevel(Level.COLD, 40, 40, P));
		near("with a +5 food offset the body sits 5 under", 12.5, EffectRules.bodyForLevel(Level.COLD, 40, 45, P));
	}

	static void eq(String what, Object want, Object got) {
		if (!want.equals(got)) fail(what + ": want " + want + " got " + got);
		else oks++;
	}

	static void near(String what, double want, double got) {
		if (Math.abs(want - got) > 1e-6) fail(what + ": want " + want + " got " + got);
		else oks++;
	}

	static void check(String what, boolean ok) {
		if (ok) oks++;
		else fail(what);
	}

	static void fail(String msg) {
		fails++;
		System.out.println("FAIL " + msg);
	}
}
