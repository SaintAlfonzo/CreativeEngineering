// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import java.util.List;
import java.util.Set;

/**
 * Headless checks of the quiver Curios slot rules (temperature #101, CS-180, QuiverSlotRules): only a tagged belt in the
 * first belt slot opens the slot, shift-click order quiver -> belt -> back, the inventory range that uses it.
 */
public class QuiverSlotRulesTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	/** Position picked when the slots at the given positions are taken or refuse the item. */
	static int pick(List<String> ids, Set<Integer> blocked) {
		return QuiverSlotRules.pick(ids, i -> !blocked.contains(i));
	}

	public static void main(String[] args) {
		check(QuiverSlotRules.ORDER.equals(List.of("quiver", "belt", "back")), "order: quiver, belt, back");
		check(QuiverSlotRules.BASE_SIZE == 0 && QuiverSlotRules.OPENED_SLOTS == 1, "closed by default, a belt opens 1");
		check(QuiverSlotRules.PRIORITY > 180 && QuiverSlotRules.PRIORITY < 190, "drawn between belt (180) and feet (190)");
		check(QuiverSlotRules.BELTS_TAG.equals("creativeequipment:belts") && QuiverSlotRules.QUIVER_TAG.equals("curios:quiver"),
				"tags: #creativeequipment:belts opens, #curios:quiver fits");
		java.util.UUID.fromString(QuiverSlotRules.MODIFIER_UUID);
		check(true, "modifier UUID parses");

		// what opens the slot
		check(QuiverSlotRules.opensQuiver("belt", 0, false, true), "tagged belt in belt slot 0 opens it");
		check(!QuiverSlotRules.opensQuiver("belt", 0, false, false), "untagged item in the belt slot does not");
		check(!QuiverSlotRules.opensQuiver("belt", 1, false, true), "a second belt slot does not add a second quiver slot");
		check(!QuiverSlotRules.opensQuiver("belt", 0, true, true), "a cosmetic belt does not");
		check(!QuiverSlotRules.opensQuiver("charm", 0, false, true) && !QuiverSlotRules.opensQuiver("curio", 0, false, true),
				"a belt in another slot (charm, curio) does not");

		// shift-click order; menu order is Curios priority order (back 80, belt 180, quiver 181)
		List<String> menu = List.of("head", "necklace", "back", "hands", "belt", "quiver", "feet", "charm", "curio");
		int back = 2, belt = 4, quiver = 5;
		check(pick(menu, Set.of()) == quiver, "all free: quiver slot");
		check(pick(menu, Set.of(quiver)) == belt, "quiver taken: belt, not back");
		check(pick(menu, Set.of(quiver, belt)) == back, "quiver and belt taken: back");
		check(pick(menu, Set.of(quiver, belt, back)) == -1, "all three taken: left to Curios");
		List<String> closed = List.of("head", "back", "belt", "feet");
		check(pick(closed, Set.of()) == 2, "no belt worn (quiver slot closed, not in the menu): belt");
		check(pick(List.of("head", "back", "charm"), Set.of()) == 1, "belt slot scrolled out of view: back");
		List<String> twoBacks = List.of("back", "back", "belt");
		check(pick(twoBacks, Set.of(2)) == 0, "belt taken, two back slots: the first free back");
		check(pick(twoBacks, Set.of(0, 2)) == 1, "first back taken: the second");

		// which clicks use it
		check(!QuiverSlotRules.quickMoveSource(0) && !QuiverSlotRules.quickMoveSource(8), "crafting and armor slots: Curios' own rule");
		check(QuiverSlotRules.quickMoveSource(9) && QuiverSlotRules.quickMoveSource(44) && QuiverSlotRules.quickMoveSource(45),
				"inventory, hotbar and offhand use the order");
		check(!QuiverSlotRules.quickMoveSource(46), "a click on a Curios slot: Curios' own rule (back to the inventory)");

		if (fails == 0) System.out.println("ALL " + checks + " OK");
		else System.out.println(fails + " FAILED of " + checks);
	}
}
