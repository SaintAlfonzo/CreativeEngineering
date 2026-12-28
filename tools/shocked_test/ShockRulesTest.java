// SPDX-License-Identifier: GPL-3.0-only
import static com.SaintAlfonzo.creativecommon.effect.ShockRules.*;

public class ShockRulesTest {
	static int failures;

	static void check(String what, Object want, Object got) {
		if (!java.util.Objects.equals(want, got)) {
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
		// push back along the change of position (R75): walked east into a wire to the east
		push("walked into a wire", -1, 0, pushDirection(-0.3, 0, 0.5, 0));
		// immunity (R85)
		check("immune inside", true, immune(260, 259));
		check("immunity over", false, immune(260, 260));
		check("PG below 500 V", 2, powerGridLevel(1.0F));
		check("PG at 500 V", 3, powerGridLevel(1.33F));
		// live wire hold (R70, R83)
		check("same contact", false, newContact(CONTACT_GAP));
		check("new contact", true, newContact(CONTACT_GAP + 1));
		java.util.List<Double> chances = java.util.List.of(0.1, 0.25, 0.5);
		check("LV chance", 0.1, holdChance(1, chances));
		check("HV chance", 0.5, holdChance(3, chances));
		check("no tier", 0.0, holdChance(0, chances));
		check("short list", 0.0, holdChance(3, java.util.List.of(0.1)));
		check("boots stop LV", true, holdBlocked(1, true, false, false));
		check("boots alone not MV", false, holdBlocked(2, true, false, false));
		check("boots and legs stop MV", true, holdBlocked(2, true, true, false));
		check("boots and legs not HV", false, holdBlocked(3, true, true, false));
		check("full set stops HV", true, holdBlocked(3, true, true, true));
		check("legs alone nothing", false, holdBlocked(1, false, true, false));
		check("bare LV", false, holdBlocked(1, false, false, false));
		// throw build-up (R91): the maximum after 4 s
		check("throw at once", 0.4, throwStrength(0, 0.4, 2.0, 80));
		check("throw after 2 s", true, Math.abs(1.2 - throwStrength(40, 0.4, 2.0, 80)) < 1e-9);
		check("throw at 4 s", 2.0, throwStrength(80, 0.4, 2.0, 80));
		check("throw capped", 2.0, throwStrength(400, 0.4, 2.0, 80));
		check("throw no time", 2.0, throwStrength(0, 0.4, 2.0, 0));
		check("not maxed", false, holdMaxed(79, 80));
		check("maxed", true, holdMaxed(80, 80));
		// breaking a hold (R87): switching only below acting level II
		check("switch unshocked", true, switchBreaksHold(0));
		check("switch at I", true, switchBreaksHold(1));
		check("switch blocked at II", false, switchBreaksHold(2));
		check("switch blocked at III", false, switchBreaksHold(3));
		check("jump", true, jumped(64.0, 64.2));
		check("standing", false, jumped(64.0, 64.0));
		check("step off", true, leavesHold(0.05, 0, 0));
		check("stays", false, leavesHold(0.001, 0, 0.001));
		// held in the air (R90): falling or rising leaves the spot (a jump from the ground is checked first)
		check("falls", true, leavesHold(0, -0.08, 0));
		check("rises", true, leavesHold(0, 0.1, 0));
		check("stands", false, leavesHold(0, 0, 0));
		// jump and crouch break a hold below HV (R94)
		check("LV jump breaks", true, jumpBreaksHold(1));
		check("MV jump breaks", true, jumpBreaksHold(2));
		check("HV runs to the max", false, jumpBreaksHold(3));
		// throw lift: a jump, Jump Boost I, Jump Boost II (R96)
		check("LV lift", 0.42, Math.round(throwLift(1) * 100) / 100.0);
		check("MV lift", 0.52, Math.round(throwLift(2) * 100) / 100.0);
		check("HV lift", 0.62, Math.round(throwLift(3) * 100) / 100.0);
		// wire push: a tenth of the damage, up to 12 (R95)
		check("push 8", 0.8, wirePush(8));
		check("push 40", 4.0, wirePush(40));
		check("push capped", 12.0, wirePush(300));
		check("push negative", 0.0, wirePush(-1));
		// wire burn-out only when the shock drains the source to 0 (R106)
		check("drained burns", true, burnsWires(0));
		check("left energy no burn", false, burnsWires(1));
		// death messages (R107): shocked or held, or within 5 s of the last shock
		// a real shock blames for 5 s, or while still Shocked from it; Shocked alone (potion, command) never (#14)
		check("held always", true, blamed(true, false, 1000, NEVER, NEVER));
		check("effect only, still shocked", false, blamed(false, true, 1000, NEVER, NEVER));
		check("blamed at once", true, blamed(false, false, 1000, 1000, NEVER));
		check("blamed at 5 s", true, blamed(false, false, 1100, 1000, NEVER));
		check("not blamed after 5 s", false, blamed(false, false, 1101, 1000, NEVER));
		check("still shocked from the shock", true, blamed(false, true, 1500, 1000, 1600));
		check("shocked by a later potion", false, blamed(false, true, 1700, 1000, 1600));
		check("shock ended early (milk)", false, blamed(false, false, 1500, 1000, 1600));
		// electric pool (R119)
		java.util.Set<String> plain = new java.util.HashSet<>(), fish = new java.util.HashSet<>();
		for (int r = -20; r < 20; r++) {
			plain.add(electricKey(r, false));
			fish.add(electricKey(r, true));
		}
		check("pool size", 5, plain.size());
		check("fishing pool size", 6, fish.size());
		check("fishing only on rods", false, plain.contains(FISHING_DEATH));
		check("fishing line draws it", true, fish.contains(FISHING_DEATH));
		check("default kept", true, plain.contains("death.creativecommon.electric.electrocuted"));
		check("IE wire pooled", true, pooled(true, "ieWireShock"));
		check("lightning keeps vanilla", false, pooled(true, "lightningBolt"));
		check("not electric", false, pooled(false, "fall"));
		check("fall", "death.creativecommon.shocked.fall", blameKey("fall"));
		check("void", "death.creativecommon.shocked.void", blameKey("outOfWorld"));
		check("burning", "death.creativecommon.shocked.fire", blameKey("onFire"));
		check("drown", "death.creativecommon.shocked.drown", blameKey("drown"));
		check("attack keeps its message", null, blameKey("player"));
		check("electricity keeps its message", null, blameKey("ieWireShock"));
		if (failures > 0) {
			System.out.println(failures + " failure(s)");
			System.exit(1);
		}
		System.out.println("ShockRules: all checks passed");
	}
}
