// SPDX-License-Identifier: GPL-3.0-only
import com.SaintAlfonzo.creativecompat.afk.AfkPuzzle;

import java.util.Random;

/** Headless checks of the AFK test's puzzle (misc-gameplay #11), run by tools/test_afk.sh. */
public class AfkPuzzleTest {

	private static int fails, checks;

	private static void check(String what, boolean ok) {
		checks++;
		if (!ok) fails++;
		if (!ok || checks <= 8) System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	public static void main(String[] args) {
		Random random = new Random(7);
		for (int n = 0; n < 2000; n++) {
			AfkPuzzle p = AfkPuzzle.make(random);
			AfkPuzzle.Kind kind = AfkPuzzle.KINDS.stream().filter(k -> k.name().equals(p.kind)).findFirst().orElseThrow();
			int right = Integer.bitCount(p.answer);
			check("nine items, 2 to 4 of the kind", p.items.size() == 9 && right >= 2 && right <= 4);
			boolean match = true;
			for (int i = 0; i < 9; i++) {
				String item = p.items.get(i);
				boolean of = kind.items().contains(item);
				if (of != ((p.answer & (1 << i)) != 0)) match = false;
				if (!of && AfkPuzzle.KINDS.stream().anyMatch(k -> k.items().contains(item) && k != kind)) match = false;
			}
			check("the answer bits are exactly the items of the kind, the others of no kind", match);
			check("the right bits pass, one more or one less fail", p.right(p.answer) && !p.right(p.answer ^ 1) && !p.right(0)
					&& p.right(p.answer | (1 << 12)));
		}
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
	}
}
