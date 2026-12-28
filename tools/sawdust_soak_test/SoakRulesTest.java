// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativeengineering.coke.SoakRules;

/** Run by tools/test_sawdust_soak.sh. */
public class SoakRulesTest {
	static int bad;

	static void check(String name, boolean pass) {
		if (!pass) {
			bad++;
			System.out.println("FAIL " + name);
		}
	}

	static void step(String name, int tank, int held, int count, boolean room, int drain, boolean done) {
		SoakRules.Step s = SoakRules.step(tank, held, count, room);
		check(name + " " + s, s.drain() == drain && s.done() == done);
	}

	public static void main(String[] args) {
		step("full tank", 1000, 0, 64, true, 50, true);
		step("exactly enough", 50, 0, 1, true, 50, true);
		step("single takes a part", 30, 0, 1, true, 30, false);
		step("part adds up", 20, 30, 1, true, 20, true);
		step("part grows", 10, 30, 1, true, 10, false);
		step("stack waits", 49, 0, 2, true, 0, false);
		step("stack of parts", 20, 30, 5, true, 20, true);
		step("output full", 1000, 0, 64, false, 0, false);
		step("part, output full", 10, 30, 1, false, 10, false);
		step("part, output full, enough", 20, 30, 1, false, 0, false);
		step("already full", 5, 50, 1, true, 0, true);
		step("empty tank", 0, 0, 5, true, 0, false);

		// a whole run: nothing lost or doubled, output blocked for a while, creosote trickling in
		java.util.Random random = new java.util.Random(7);
		for (int run = 0; run < 500; run++) {
			int count = 1 + random.nextInt(64), start = count, held = 0, tank = random.nextInt(200), poured = tank, out = 0;
			for (int tick = 0; tick < 2000; tick++) {
				if (random.nextInt(20) == 0) {
					int in = random.nextInt(60);
					tank += in;
					poured += in;
				}
				boolean room = random.nextInt(3) > 0 && out < 64;
				SoakRules.Step s = SoakRules.step(tank, held, count, room);
				tank -= s.drain();
				if (s.done()) {
					check("finished without room", room);
					count--;
					out++;
					held = 0;
				} else {
					held += s.drain();
				}
				check("tank below 0", tank >= 0);
			}
			check("sawdust " + run, count + out == start);
			check("creosote " + run, tank + held + out * SoakRules.FULL == poured);
		}
		System.out.println(bad == 0 ? "sawdust soak: ok" : "sawdust soak: " + bad + " failed");
		if (bad > 0) System.exit(1);
	}
}
