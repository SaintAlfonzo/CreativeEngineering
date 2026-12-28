// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.itemphysic;

/**
 * When a dropped item may reuse the answer of its last check ({@link LootPiles}). Plain Java, no game classes
 * (tools/test_loot_piles.sh).
 */
public final class RestRule {

	private RestRule() {}

	/**
	 * True when the last answer still counts: fewer than {@code wait} ticks old and not this item's own check tick
	 * (its entity id spreads the checks of a pile over the ticks). {@code wait} 1 checks every tick.
	 */
	public static boolean fresh(int checkedAt, int now, int id, int wait) {
		int age = now - checkedAt;
		return wait > 1 && age >= 0 && age < wait && Math.floorMod(now + id, wait) != 0;
	}

	/** The stuck check: only an item found free that has not moved since reuses its answer. */
	public static boolean stillFree(boolean wasFree, boolean moved, int checkedAt, int now, int id, int wait) {
		return wasFree && !moved && fresh(checkedAt, now, id, wait);
	}
}
