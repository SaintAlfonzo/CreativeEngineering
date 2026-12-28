// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativecommon.client.EffectColumnWidths;
import com.SaintAlfonzo.creativecommon.effect.GearRules;
import com.SaintAlfonzo.creativecommon.effect.PhantomRules;
import com.SaintAlfonzo.creativecommon.effect.SteadyMath;

/** Run by tools/test_effect_rules.sh. */
public class EffectRulesTest {
	static int ok;
	static int bad;

	static void check(String name, boolean pass) {
		if (pass) ok++;
		else {
			bad++;
			System.out.println("FAIL " + name);
		}
	}

	/** Adds over {@code ticks} ticks, and the fewest ticks left seen just after a check, with a check every {@code pass}. */
	static int[] wear(int seconds, int renew, int pass, int ticks) {
		int duration = GearRules.wornDuration(seconds, pass > 1 ? pass : 0);
		int renewAt = GearRules.wornRenewAt(seconds, renew, pass > 1 ? pass : 0);
		int left = 0, adds = 0, low = Integer.MAX_VALUE;
		for (int t = 0; t < ticks; t++) {
			if (t % pass == 0 && (left <= 0 || GearRules.needsRenewal(0, left, 0, renewAt))) {
				left = duration;
				adds++;
			}
			low = Math.min(low, left);
			left--;
		}
		return new int[] {adds, low};
	}

	public static void main(String[] args) {
		check("worn 40 s", GearRules.wornDuration(40, 0) == 800);
		check("renewed one second before 10 s", GearRules.wornRenewAt(40, 10, 0) == 220);
		int[] player = wear(40, 10, 1, 12000);
		check("ten minutes: 21 adds, was 1200", player[0] == 21);
		check("never in the last 10 s", player[1] > 200);
		int[] horse = wear(40, 10, 100, 12000);
		check("horse never in the last 10 s", horse[1] > 200);
		check("horse adds " + horse[0], horse[0] < 25);
		check("renew above length still works", wear(5, 60, 1, 100)[0] == 50 || wear(5, 60, 1, 100)[0] == 100);
		check("higher level needs renewal", GearRules.needsRenewal(0, 500, 1, 220));
		check("higher potion left alone", !GearRules.needsRenewal(2, 500, 1, 220));

		check("4 nights are too few", !PhantomRules.isSleepless(4, 5) && PhantomRules.spawnerRest(4, 5) == 1);
		check("5 nights: 1 in 4", PhantomRules.isSleepless(5, 5) && PhantomRules.spawnerRest(5, 5) == 96000);
		check("more with each night", PhantomRules.spawnerRest(6, 5) == 120000);
		check("no overflow", PhantomRules.spawnerRest(Integer.MAX_VALUE, 0) == Integer.MAX_VALUE);
		// look: (day, rest, night). Long and short days count the same, since only sunrises do.
		for (int dayTicks : new int[] {24000, 72000}) {
			PhantomRules.Nights n = PhantomRules.Nights.since(0, 0, 0, false);
			for (int t = 20; t <= 5 * dayTicks; t += 20) n = n.next(t / dayTicks, t, t % dayTicks >= dayTicks / 2);
			check("5 sunrises awake, day of " + dayTicks, n.count() == 5);
		}
		PhantomRules.Nights four = PhantomRules.Nights.since(4, 10, 9000, false);
		check("skipped by others counts", four.next(11, 9020, false).count() == 5);
		PhantomRules.Nights woke = four.next(11, 5, false);
		check("slept until sunrise", woke.count() == 0 && !woke.slept() && woke.next(12, 9000, false).count() == 1);
		PhantomRules.Nights late = four.next(11, 9020, false).next(11, 5, false);
		check("rest reset seen after sunrise", late.count() == 0 && late.next(12, 9000, false).count() == 1);
		PhantomRules.Nights nap = four.next(10, 5, true);
		check("nap in the night", nap.count() == 0 && nap.next(11, 6000, false).count() == 0 && nap.next(11, 6000, false).next(12, 30000, false).count() == 1);
		check("time set back", four.next(3, 9020, false).count() == 4);
		double[] away = PhantomRules.awayFrom(3, 80, 4, 0, 0, 25);
		check("straight away", Math.abs(away[0] - 18) < 1e-9 && Math.abs(away[2] - 24) < 1e-9 && away[1] > 80);
		double[] above = PhantomRules.awayFrom(5, 80, 5, 5, 5, 24);
		check("right above", Math.hypot(above[0] - 5, above[2] - 5) > 23);

		check("soul sand", SteadyMath.factor(0.4F) == 1.0F);
		check("gain kept", SteadyMath.factor(1.3F) == 1.3F);
		check("slime slows", SteadyMath.slowed(0.2, 0.1, 0.1, 0.05));
		check("push kept", !SteadyMath.slowed(0.1, 0, 0.3, 0) && !SteadyMath.slowed(0.1, 0, 0.1, 0));

		check("speed gain counts", SteadyMath.counts(0.3, true, false) && SteadyMath.counts(0.02, false, false));
		check("slowdown does not count", !SteadyMath.counts(-0.15, true, false) && !SteadyMath.counts(-0.03, false, false));
		check("Slowness counts", SteadyMath.counts(-0.15, true, true));
		check("held in place counts", SteadyMath.counts(-1.0, true, false) && !SteadyMath.counts(-1.0, false, false));
		check("weak jump put back", SteadyMath.jump(0.42, 0.3) == 0.42);
		check("strong jump and no jump kept", SteadyMath.jump(0.42, 0.5) == 0.5 && SteadyMath.jump(0.42, 0.0) == 0.0);

		check("box around text", EffectColumnWidths.box(50) == 85);
		check("box never wider than the texture", EffectColumnWidths.box(400) == 120);
		check("room", EffectColumnWidths.fits(207, 85) && !EffectColumnWidths.fits(206, 85));

		System.out.println("effect rules: " + ok + " ok, " + bad + " failed");
		if (bad > 0) System.exit(1);
	}
}
