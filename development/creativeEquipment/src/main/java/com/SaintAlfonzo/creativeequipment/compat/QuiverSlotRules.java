// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeequipment.compat;

import java.util.List;
import java.util.function.IntPredicate;

/**
 * The quiver Curios slot's rules in one place (temperature #101, plan_cold_sweat.md CS-180; feature_writeup/curios_slots.md):
 * the slot exists with 0 slots and opens 1 while the first belt slot holds an item tagged #creativeequipment:belts; a
 * shift-clicked #curios:quiver item tries the quiver slot, then belt, then back. Plain Java (no Minecraft or Curios
 * classes), so tools/test_quiver_slot.sh checks it headless; {@link QuiverSlot} is the Curios half.
 */
public final class QuiverSlotRules {

	private QuiverSlotRules() {
	}

	/** The slot type this jar registers by IMC. */
	public static final String SLOT = "quiver";
	/** Curios' belt and back preset slot types. */
	public static final String BELT = "belt";
	public static final String BACK = "back";
	/** Shift-click order for a #curios:quiver item. */
	public static final List<String> ORDER = List.of(SLOT, BELT, BACK);

	/** Registered size (closed until a belt opens it) and the slots a belt adds. */
	public static final int BASE_SIZE = 0;
	public static final int OPENED_SLOTS = 1;
	/** Only the first belt slot opens it, so a second belt slot never adds a second quiver slot. */
	public static final int BELT_INDEX = 0;
	/** Between belt (180) and feet (190): drawn right under the belt slot. */
	public static final int PRIORITY = 181;

	/**
	 * Slot icon: Supplementaries' own empty quiver slot art (textures/gui/slots/quiver.png, stitched into the block atlas by
	 * the client half), else Curios' generic curio slot icon. Existing art only, no pack texture.
	 */
	public static final String ICON = "supplementaries:gui/slots/quiver";
	public static final String FALLBACK_ICON = "curios:slot/empty_curio_slot";

	/** Items that open the slot when worn as a belt; items the slot takes. */
	public static final String BELTS_TAG = "creativeequipment:belts";
	public static final String QUIVER_TAG = "curios:quiver";

	/** Fixed id of the slot modifier, so reapplying it never stacks. */
	public static final String MODIFIER_UUID = "6f1c2a4e-9b7d-4e3a-8c21-5d0e7b3f9a14";

	/** CuriosContainer slot indices a shift-click moves to Curios from: the main inventory, hotbar and offhand (9..45). */
	public static final int FIRST_INVENTORY_SLOT = 9;
	public static final int OFFHAND_SLOT = 45;

	/** Whether an item worn in this Curios slot opens the quiver slot. */
	public static boolean opensQuiver(String slotId, int index, boolean cosmetic, boolean taggedBelt) {
		return taggedBelt && !cosmetic && index == BELT_INDEX && BELT.equals(slotId);
	}

	/** Whether a shift-click from this CuriosContainer slot index goes through {@link #pick}. */
	public static boolean quickMoveSource(int index) {
		return index >= FIRST_INVENTORY_SLOT && index <= OFFHAND_SLOT;
	}

	/**
	 * The position in {@code slotIds} (the menu's Curios slot types, in menu order) a quiver goes to: the first slot that
	 * {@code accepts} of the first type in {@link #ORDER} that has one; -1 when none does.
	 */
	public static int pick(List<String> slotIds, IntPredicate accepts) {
		for (String want : ORDER) {
			for (int i = 0; i < slotIds.size(); i++) {
				if (want.equals(slotIds.get(i)) && accepts.test(i)) return i;
			}
		}
		return -1;
	}
}
