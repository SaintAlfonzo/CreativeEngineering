// SPDX-License-Identifier: GPL-3.0-only
import static com.SaintAlfonzo.creativecommon.effect.ShockRules.*;

public class ShockRulesTest {
	static int failures;

	static void check(String what, Object want, Object got) {
		if (!want.equals(got)) {
			failures++;
			System.out.println("FAIL " + what + ": want " + want + ", got " + got);
		}
	}

	static void push(String what, double x, double z, double[] got) {
		if (Math.abs(x - got[0]) > 1e-6 || Math.abs(z - got[1]) > 1e-6) {
			failures++;
			System.out.println("FAIL " + what + ": want " + x + "," + z + ", got " + got[0] + "," + got[1]);
		}
	}

	public static void main(String[] args) {
		// on the ground, then in the air (one lower)
		for (int l = 0; l <= 3; l++) {
			check("ground " + l, l, acting(l, false));
			check("air " + l, Math.max(0, l - 1), acting(l, true));
		}
		check("above the cap", 3, acting(9, false));
		// contact: III -> II for 2 s, II -> I for 1 s, I -> nothing
		check("contact III", 2, contactLevel(3));
		check("contact II", 1, contactLevel(2));
		check("contact I", 0, contactLevel(1));
		check("II lasts", 40, contactTicks(2));
		check("I lasts", 20, contactTicks(1));
		check("pass", true, passes(2, 1, 100));
		check("no pass to an equal level", false, passes(1, 1, 100));
		check("no pass to a higher level", false, passes(1, 3, 100));
		check("no pass inside the cooldown", false, passes(2, 0, 19));
		check("pass after the cooldown", true, passes(2, 0, 20));
		check("level 0 passes nothing", false, passes(0, 0, 100));
		// wires
		check("copper", 1, wireLevel(0.5F));
		check("electrum", 2, wireLevel(1.0F));
		check("steel", 3, wireLevel(1.5F));
		// random use
		check("strip a log", true, changeAllowed(false, false));
		check("place", false, changeAllowed(true, false));
		check("break", false, changeAllowed(false, true));
		// push
		push("away only", 1, 0, pushDirection(5, 0, 0, 0));
		push("back only", -1, 0, pushDirection(0, 0, 3, 0));
		push("walked into it", 1, 0, pushDirection(2, 0, -1, 0));
		push("passing by", Math.sqrt(0.5), -Math.sqrt(0.5), pushDirection(1, 0, 0, 1));
		push("ran past it", 1, 0, pushDirection(1, 0, 1, 0));
		push("nothing known", 0, 0, pushDirection(0, 0, 0, 0));
		if (failures > 0) {
			System.out.println(failures + " failure(s)");
			System.exit(1);
		}
		System.out.println("ShockRules: all checks passed");
	}
}
