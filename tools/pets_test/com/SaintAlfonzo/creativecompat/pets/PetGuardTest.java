// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.pets.GuardRules.Click;
import com.SaintAlfonzo.creativecompat.pets.GuardRules.Scheme;

/** Headless checks of the wander and guard modes of pets (mod-integration #257), run by tools/test_pets.sh. */
public class PetGuardTest {

	private static int fails, checks;

	private static void check(String what, Object expected, Object got) {
		checks++;
		boolean ok = expected.equals(got);
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what + (ok ? "" : ": expected " + expected + ", got " + got));
	}

	/** A pet as its mod runs it: a click takes the next command, or changes between sitting and standing. */
	private static final class Pet {
		final Scheme scheme;
		final int modes;
		int command;
		boolean sitting, slept, guarding;

		Pet(Scheme scheme, int modes, int command, boolean slept) {
			this.scheme = scheme;
			this.modes = modes;
			this.command = command;
			this.slept = slept;
		}

		Click click(boolean modeClick) {
			Click click = GuardRules.click(scheme, command, scheme.commands() ? modes - 1 : 0, sitting, slept, guarding, true, modeClick);
			int before = command;
			if (click == Click.SKIP_WANDER) command = 0;
			if (click == Click.GUARD) guarding = true;
			if (click == Click.RELEASE || click == Click.RELEASE_ONLY) guarding = false;
			boolean own = click != Click.GUARD && click != Click.RELEASE_ONLY && modeClick;
			if (own && scheme.commands()) command = (command + 1) % modes;
			if (own && scheme == Scheme.SIT) sitting = !sitting;
			if (click == Click.SKIP_WANDER && command == 0) command = before; // the server tick's end
			return click;
		}

		String state() {
			if (guarding) return "guard";
			return scheme.commands() ? String.valueOf(command) : sitting ? "sit" : "stand";
		}

		String clicks(int count) {
			StringBuilder out = new StringBuilder();
			for (int i = 0; i < count; i++) {
				click(true);
				out.append(i == 0 ? "" : " ").append(state());
			}
			return out.toString();
		}
	}

	public static void main(String[] args) {
		check("DI pet with a bed", "guard 1 2 0 guard 1", new Pet(Scheme.CITADEL, 3, 0, true).clicks(6));
		check("DI pet without a bed never wanders", "2 1 2 1", new Pet(Scheme.CITADEL, 3, 1, false).clicks(4));
		check("Alex's Mobs pet with a bed", "2 0 guard 1 2 0", new Pet(Scheme.ALEX, 3, 1, true).clicks(6));
		check("Alex's Mobs pet without a bed", "2 1 2 1", new Pet(Scheme.ALEX, 3, 1, false).clicks(4));
		check("crow with a bed", "2 3 0 guard 1", new Pet(Scheme.ALEX, 4, 1, true).clicks(5));
		check("crow without a bed", "2 3 1 2", new Pet(Scheme.ALEX, 4, 1, false).clicks(4));
		check("goose with a bed", "guard sit stand guard", new Pet(Scheme.SIT, 0, 0, true).clicks(4));
		check("goose without a bed", "sit stand sit", new Pet(Scheme.SIT, 0, 0, false).clicks(3));
		check("elephant with a bed", "guard stand guard", new Pet(Scheme.NONE, 0, 0, true).clicks(3));
		check("elephant without a bed", "stand stand", new Pet(Scheme.NONE, 0, 0, false).clicks(2));
		check("wandering since before, no bed: first click goes on", "1 2 1", new Pet(Scheme.CITADEL, 3, 0, false).clicks(3));

		Pet fed = new Pet(Scheme.CITADEL, 3, 2, false);
		fed.click(false);
		check("feeding a following pet leaves it following", "2", fed.state());
		Pet riding = new Pet(Scheme.NONE, 0, 0, true);
		check("a click that mounts is not ours", Click.PASS, riding.click(false));
		Pet guard = new Pet(Scheme.ALEX, 3, 0, true);
		guard.click(true);
		check("feeding a guard leaves it guarding", Click.PASS, guard.click(false));
		check("still guarding", "guard", guard.state());
		check("guard turned off in the config", Click.PASS, GuardRules.click(Scheme.CITADEL, 0, 2, false, true, false, false, true));
		check("a guard can be released with the config off", Click.RELEASE, GuardRules.click(Scheme.CITADEL, 0, 2, false, true, true, false, true));

		check("goes on", false, GuardRules.ends(Scheme.CITADEL, 0, false, true, true, true));
		check("ends on another command", true, GuardRules.ends(Scheme.CITADEL, 1, false, true, true, true));
		check("ends when a goose sits", true, GuardRules.ends(Scheme.SIT, 0, true, true, true, true));
		check("ends without a bed (potato)", true, GuardRules.ends(Scheme.SIT, 0, false, false, true, true));
		check("ends in another dimension", true, GuardRules.ends(Scheme.ALEX, 0, false, true, false, true));
		check("ends with the config off", true, GuardRules.ends(Scheme.ALEX, 0, false, true, true, false));

		check("owner 32 blocks from the pet is near", true, GuardRules.ownerNear(32 * 32, 80 * 80, 32));
		check("owner near the bed, pet farther off", true, GuardRules.ownerNear(60 * 60, 10 * 10, 32));
		check("owner 33 blocks from both is away", false, GuardRules.ownerNear(33 * 33, 33 * 33, 32));
		check("owner offline or in another dimension is away", false, GuardRules.ownerNear(-1, -1, 32));
		check("range 0 guards alone", true, GuardRules.ownerNear(-1, -1, 0));
		check("owner near: the post's radius", new GuardRules.Watch(true, 10), GuardRules.watch(true, 10, 3));
		check("owner away: only next to the pet", new GuardRules.Watch(false, 3), GuardRules.watch(false, 10, 3));
		check("a fight goes on to the leash", true, GuardRules.holds(true, 15 * 15, 12 * 12, 9 * 9, 16, 3));
		check("a fight ends past the leash", false, GuardRules.holds(true, 17 * 17, 12 * 12, 4, 16, 3));
		check("owner gone: the fight ends with a mob that is not close", false, GuardRules.holds(false, 25, 4, 7 * 7, 16, 3));
		check("owner gone: a mob at the pet is fought", true, GuardRules.holds(false, 25, 4, 2 * 2, 16, 3));

		check("new DI pet that sits stays", 1, GuardRules.first(Scheme.CITADEL, true));
		check("new DI pet that stands follows", 2, GuardRules.first(Scheme.CITADEL, false));
		check("new Alex's Mobs pet that sits stays", 2, GuardRules.first(Scheme.ALEX, true));
		check("new Alex's Mobs pet that stands follows", 1, GuardRules.first(Scheme.ALEX, false));

		check("drum: wander without a bed", false, GuardRules.drum(0, false));
		check("drum: wander with a bed", true, GuardRules.drum(0, true));
		check("drum: stay and follow always", true, GuardRules.drum(1, false) && GuardRules.drum(2, false));
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
