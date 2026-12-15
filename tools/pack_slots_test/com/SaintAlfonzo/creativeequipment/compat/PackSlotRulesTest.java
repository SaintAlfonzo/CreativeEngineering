// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Headless checks of the pack's Curios slot rules (PackSlotRules): what a belt opens (temperature #101,
 * creative-compat-publish #53, #54), the shift-click orders, the inventory range that uses them, and where an item of the
 * removed Face slot goes (#58).
 */
public class PackSlotRulesTest {
	static int fails = 0, checks = 0;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) fails++;
		System.out.println((ok ? "ok   " : "FAIL ") + what);
	}

	static List<String> order(String... tags) {
		return PackSlotRules.orderFor(Set.of(tags)::contains);
	}

	/** Position picked when the slots at the given positions are taken or refuse the item. */
	static int pick(List<String> order, List<String> ids, Set<Integer> blocked) {
		return PackSlotRules.pick(order, ids, i -> !blocked.contains(i));
	}

	static int opened(String slot) {
		return PackSlotRules.BELT_OPENS.stream().filter(o -> o.slot().equals(slot)).mapToInt(PackSlotRules.Opening::amount).sum();
	}

	public static void main(String[] args) {
		// what a belt opens
		check(opened("quiver") == 1 && opened("spyglass") == 1, "a belt opens one quiver and one spyglass slot");
		check(opened("charm") == 2, "a belt adds two charm slots");
		check(PackSlotRules.BELT_OPENS.size() == 3, "and nothing else");
		Set<UUID> ids = new HashSet<>();
		PackSlotRules.BELT_OPENS.forEach(o -> ids.add(UUID.fromString(o.modifierId())));
		check(ids.size() == PackSlotRules.BELT_OPENS.size(), "modifier ids parse and differ");
		check(ids.contains(UUID.fromString("6f1c2a4e-9b7d-4e3a-8c21-5d0e7b3f9a14")), "the quiver's id is the one saved in worlds");
		check(PackSlotRules.opensSlots("belt", 0, false, true), "tagged belt in belt slot 0 opens them");
		check(!PackSlotRules.opensSlots("belt", 0, false, false), "untagged item in the belt slot (quiver, spyglass) does not");
		check(!PackSlotRules.opensSlots("belt", 1, false, true), "a second belt slot does not add a second set");
		check(!PackSlotRules.opensSlots("belt", 0, true, true), "a cosmetic belt does not");
		check(!PackSlotRules.opensSlots("charm", 0, false, true), "a belt in another slot does not");

		// screen order
		int[] p = {40, PackSlotRules.EYES_PRIORITY, PackSlotRules.MOUTH_PRIORITY, 60, 180, PackSlotRules.QUIVER_PRIORITY,
				PackSlotRules.SPYGLASS_PRIORITY, PackSlotRules.FEET_PRIORITY, 200, PackSlotRules.COMPASS_PRIORITY, 220};
		boolean rising = true;
		for (int i = 1; i < p.length; i++) rising &= p[i - 1] < p[i];
		check(rising, "priorities: head, eyes, mouth, necklace ... belt, quiver, spyglass, feet, charm, compass, curio");

		// shift-click orders; menu order is Curios priority order
		List<String> menu = List.of("head", "eyes", "mouth", "necklace", "back", "belt", "quiver", "spyglass", "feet", "charm", "compass");
		int head = 0, eyes = 1, mouth = 2, back = 4, belt = 5, quiver = 6, spyglass = 7, compass = 10;
		List<String> q = order("curios:quiver", "curios:belt", "curios:back");
		check(q.equals(List.of("quiver", "belt", "back")), "quiver order: quiver, belt, back");
		check(pick(q, menu, Set.of()) == quiver, "all free: quiver slot");
		check(pick(q, menu, Set.of(quiver)) == belt, "quiver taken: belt, not back");
		check(pick(q, menu, Set.of(quiver, belt)) == back, "quiver and belt taken: back");
		check(pick(q, menu, Set.of(quiver, belt, back)) == -1, "all three taken: left to Curios");
		List<String> s = order("curios:spyglass", "curios:belt");
		check(s.equals(List.of("spyglass", "belt")), "spyglass order: spyglass, belt");
		check(pick(s, menu, Set.of()) == spyglass && pick(s, menu, Set.of(spyglass)) == belt, "spyglass slot first, then belt");
		check(pick(s, List.of("head", "belt", "feet"), Set.of()) == 1, "no belt worn (spyglass slot closed): belt slot");
		List<String> mask = order("curios:eyes", "curios:head");
		check(pick(mask, menu, Set.of()) == eyes && pick(mask, menu, Set.of(eyes)) == head, "mask or goggles: eyes, then head");
		List<String> pipe = order("curios:mouth", "curios:head");
		check(pick(pipe, menu, Set.of()) == mouth && pick(pipe, menu, Set.of(mouth)) == head, "pipe: mouth, then head");
		check(pick(order("curios:compass"), menu, Set.of()) == compass, "compass: compass slot");
		check(order("curios:ring") == null && order() == null, "any other item: left to Curios");
		List<String> twoBacks = List.of("back", "back", "belt");
		check(pick(q, twoBacks, Set.of(0, 2)) == 1, "first back taken: the second");

		// which clicks use it
		check(!PackSlotRules.quickMoveSource(0) && !PackSlotRules.quickMoveSource(8), "crafting and armor slots: Curios' own rule");
		check(PackSlotRules.quickMoveSource(9) && PackSlotRules.quickMoveSource(44) && PackSlotRules.quickMoveSource(45),
				"inventory, hotbar and offhand use the order");
		check(!PackSlotRules.quickMoveSource(46), "a click on a Curios slot: Curios' own rule (back to the inventory)");

		// the old Face slot
		check(PackSlotRules.faceTarget(true).equals("mouth") && PackSlotRules.faceTarget(false).equals("eyes"),
				"a pipe worn in Face moves to Mouth, anything else to Eyes");

		// the compass beside the hotbar
		int box = 480 / 2 - 91 - 29; // vanilla's offhand box, 29 px wide
		int near = CompassHudRules.itemX(480, false, true);
		int far = CompassHudRules.itemX(480, false, false);
		check(near == 480 / 2 - 91 - 26 && near + 16 <= 480 / 2 - 91, "offhand empty: where the offhand item would be");
		check(far == near - 20 && far + 16 <= box, "offhand box shown: one more slot left, clear of the box");
		check(CompassHudRules.itemX(480, true, true) == far && CompassHudRules.itemX(480, true, false) == far,
				"left-handed: clear of the Thermometer gauge on that side");
		check(CompassHudRules.distance(3, -4).equals("5 m") && CompassHudRules.distance(0, 9999).equals("9999 m")
				&& CompassHudRules.distance(12345, 0).equals("12.3 km") && CompassHudRules.distance(0.2, 0).equals("0 m"), "distance text");

		if (fails == 0) System.out.println("ALL " + checks + " OK");
		else System.out.println(fails + " FAILED of " + checks);
	}
}
