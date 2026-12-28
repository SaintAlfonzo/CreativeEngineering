// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.claims;

import java.util.Arrays;
import java.util.UUID;
import java.util.function.ToIntFunction;

/** Headless checks of the claims kept for Xaero's map (largecontent/mod-additions #42), run by tools/test_pets.sh. */
public class ClaimStoreTest {

	private static int fails, checks;

	private static void check(String what, Object expected, Object got) {
		checks++;
		boolean ok = expected == null ? got == null : expected.equals(got);
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what + (ok ? "" : ": expected " + expected + ", got " + got));
	}

	public static void main(String[] args) {
		UUID red = new UUID(1, 2), blue = new UUID(3, 4);
		ToIntFunction<UUID> color = team -> team.equals(red) ? 0xFF0000 : 0x0000FF;
		ClaimStore<String> store = new ClaimStore<>();
		check("empty: no region", false, store.hasRegion("over", 0, 0));
		check("empty: hash 0", 0, store.hash("over", 0, 0, color));

		store.put("over", -1, -33, red);
		check("negative chunk kept", red, store.get("over", -1, -33));
		check("in its region", true, store.hasRegion("over", -1, -2));
		check("not in the next region", false, store.hasRegion("over", 0, -2));
		check("other dimension free", null, store.get("nether", -1, -33));

		store.put("over", 5, 5, red);
		store.put("over", 6, 5, red);
		store.put("over", 5, 6, blue);
		check("edges: open north and west, own east, other team south", "[true, false, true, true]",
				Arrays.toString(store.borders("over", 5, 5, red)));

		int before = store.hash("over", 0, 0, color);
		check("hash stays", before, store.hash("over", 0, 0, color));
		check("hash follows a color", true, before != store.hash("over", 0, 0, team -> 7));
		store.put("over", -1, 5, blue);
		int edge = store.hash("over", 0, 0, color);
		check("hash follows a claim across the region's edge", true, before != edge);
		store.put("over", 5, 5, blue);
		check("a chunk that changes hands", blue, store.get("over", 5, 5));
		check("hash follows the change of hands", true, edge != store.hash("over", 0, 0, color));

		store.put("over", 5, 5, null);
		check("unclaimed", null, store.get("over", 5, 5));
		store.put("over", 6, 5, null);
		store.put("over", 5, 6, null);
		check("last claim gone: no region", false, store.hasRegion("over", 0, 0));
		store.put("end", 0, 0, null);
		check("unclaiming nothing", null, store.get("end", 0, 0));
		store.clear();
		check("cleared on leaving", null, store.get("over", -1, -33));
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
	}
}
