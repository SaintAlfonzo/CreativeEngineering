// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import java.util.List;
import java.util.function.IntPredicate;
import java.util.function.Predicate;

/**
 * The rules of the pack's Curios slots in one place (feature_writeup/curios_slots.md): slot ids and priorities, what a
 * belt opens, the shift-click order per item tag, and where an item of the removed Face slot goes. Plain Java (no
 * Minecraft or Curios classes), so tools/test_pack_slots.sh checks it headless; {@link PackSlots} is the Curios half,
 * {@link CuriosSlots} the registration.
 */
public final class PackSlotRules {

	private PackSlotRules() {
	}

	/** Slot types this jar registers by IMC. */
	public static final String EYES = "eyes";
	public static final String MOUTH = "mouth";
	public static final String FEET = "feet";
	public static final String QUIVER = "quiver";
	public static final String SPYGLASS = "spyglass";
	public static final String COMPASS = "compass";
	/** Slot type of older worlds, split into Eyes and Mouth (creative-compat-publish #58). */
	public static final String FACE = "face";
	/** Curios' preset slot types the rules name. */
	public static final String HEAD = "head";
	public static final String BELT = "belt";
	public static final String BACK = "back";
	public static final String CHARM = "charm";

	/**
	 * Priorities, which are the order on the screen. Curios' presets: head 40, necklace 60, back 80, body 100, bracelet
	 * 120, hands 140, ring 160, belt 180, charm 200, curio 220.
	 */
	public static final int EYES_PRIORITY = 45;
	public static final int MOUTH_PRIORITY = 50;
	public static final int QUIVER_PRIORITY = 181;
	public static final int SPYGLASS_PRIORITY = 182;
	public static final int FEET_PRIORITY = 190;
	public static final int COMPASS_PRIORITY = 210;

	/** Item tags: the belts, and the items of a slot ({@code curios:<slot>}). */
	public static final String BELTS_TAG = "creativeequipment:belts";

	public static String tag(String slot) {
		return "curios:" + slot;
	}

	/** Only the first belt slot opens slots, so a second belt never adds a second set. */
	public static final int BELT_INDEX = 0;

	/** Slots a worn belt adds. The modifier ids are fixed, so reapplying one never stacks. */
	public record Opening(String slot, int amount, String modifierId) {
	}

	public static final List<Opening> BELT_OPENS = List.of(
			new Opening(QUIVER, 1, "6f1c2a4e-9b7d-4e3a-8c21-5d0e7b3f9a14"),
			new Opening(SPYGLASS, 1, "0b8f6a52-3c1e-4d77-9a45-e2c7d41b6f08"),
			new Opening(CHARM, 2, "c94d7e13-58a2-4f6b-b1d0-7a3e92f5c866"));

	/** Whether an item worn in this Curios slot adds {@link #BELT_OPENS}. */
	public static boolean opensSlots(String slotId, int index, boolean cosmetic, boolean taggedBelt) {
		return taggedBelt && !cosmetic && index == BELT_INDEX && BELT.equals(slotId);
	}

	/**
	 * Shift-click order by item: an item tagged for {@link #slot} goes to the first free slot of the first type in
	 * {@link #order}; with none free, Curios' own rule (slot-type priority) decides. The first matching row counts.
	 */
	public record Order(String slot, List<String> order) {
	}

	public static final List<Order> ORDERS = List.of(
			new Order(QUIVER, List.of(QUIVER, BELT, BACK)),
			new Order(SPYGLASS, List.of(SPYGLASS, BELT)),
			new Order(EYES, List.of(EYES, HEAD)),
			new Order(MOUTH, List.of(MOUTH, HEAD)),
			new Order(COMPASS, List.of(COMPASS)));

	/** The order of an item, by its tags ({@code tagged}: is it in this tag); null when it has none. */
	public static List<String> orderFor(Predicate<String> tagged) {
		for (Order o : ORDERS) {
			if (tagged.test(tag(o.slot()))) return o.order();
		}
		return null;
	}

	/** CuriosContainer slot indices a shift-click moves to Curios from: the main inventory, hotbar and offhand (9..45). */
	public static final int FIRST_INVENTORY_SLOT = 9;
	public static final int OFFHAND_SLOT = 45;

	/** Whether a shift-click from this CuriosContainer slot index goes through {@link #pick}. */
	public static boolean quickMoveSource(int index) {
		return index >= FIRST_INVENTORY_SLOT && index <= OFFHAND_SLOT;
	}

	/**
	 * The position in {@code slotIds} (the menu's Curios slot types, in menu order) an item with this order goes to: the
	 * first slot that {@code accepts} of the first type in {@code order} that has one; -1 when none does.
	 */
	public static int pick(List<String> order, List<String> slotIds, IntPredicate accepts) {
		for (String want : order) {
			for (int i = 0; i < slotIds.size(); i++) {
				if (want.equals(slotIds.get(i)) && accepts.test(i)) return i;
			}
		}
		return -1;
	}

	/** The slot an item worn in the old Face slot moves to. */
	public static String faceTarget(boolean mouthItem) {
		return mouthItem ? MOUTH : EYES;
	}
}
