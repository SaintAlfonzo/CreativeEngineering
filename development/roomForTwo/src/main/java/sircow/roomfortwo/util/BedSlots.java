// SPDX-License-Identifier: GPL-3.0-only
// Who lies where in one bed (row room-for-two-fork #3, ruling PFR-11 in feature_writeup/plan_performance.md). Slots as
// upstream Room For Two 0.2.0 numbers them (BedOccupancyTracker, MIT, see NOTICE-upstream-MIT.txt): an even slot lies on
// the right side, an odd slot on the left, slot / 2 is the row toward the foot (a third sleeper and on); plus MIDDLE,
// face-up in the middle. Rules:
//   - the first sleeper in an empty bed: right, left or face-up, one in three each (the caller's roll 0, 1, 2);
//   - the next sleeper takes the side nearer where they clicked; a face-up sleeper rolls to the other side and stays
//     there when the second leaves; when the clicked side is taken, the other side of the first row;
//   - when both sides of the first row are taken, upstream's rule (the first free slot on the clicked side, rows
//     moving up when a sleeper leaves).
// Pure Java (no Minecraft classes) so tools/test_room_for_two.sh can run it.
package sircow.roomfortwo.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;

public final class BedSlots {
	public static final int MIDDLE = -2;
	public static final int RIGHT = 0;
	public static final int LEFT = 1;
	private static final int EMPTY = -1;

	private final List<Integer> order = new ArrayList<>();
	private int middle = EMPTY;

	public boolean isEmpty() {
		return this.middle == EMPTY && this.order.stream().allMatch(id -> id == EMPTY);
	}

	// The slot of a sleeper, or -1 when it is not in this bed.
	public int slotOf(int id) {
		if (id != EMPTY && id == this.middle) {
			return MIDDLE;
		}
		return id == EMPTY ? -1 : this.order.indexOf(id);
	}

	// Drops every sleeper the predicate rejects (left the bed or gone); later rows move up as upstream's did.
	public void retain(IntPredicate keep) {
		if (this.middle != EMPTY && !keep.test(this.middle)) {
			this.middle = EMPTY;
		}
		for (int i = 0; i < this.order.size(); i++) {
			int id = this.order.get(i);
			if (id != EMPTY && !keep.test(id)) {
				this.order.set(i, EMPTY);
			}
		}
		for (int i = 0; i < this.order.size(); i++) {
			if (this.order.get(i) == EMPTY) {
				for (int x = i + 2; x < this.order.size(); x += 2) {
					this.order.set(x - 2, this.order.get(x));
					this.order.set(x, EMPTY);
				}
			}
		}
		trim();
	}

	// roll: 0 right, 1 left, 2 face-up (used only when the bed is empty).
	public void enter(int id, boolean clickedLeft, int roll) {
		retain(other -> other != id);
		if (isEmpty()) {
			this.order.clear();
			if (roll == 2) {
				this.middle = id;
			} else {
				put(roll == 1 ? LEFT : RIGHT, id);
			}
			return;
		}
		int clicked = clickedLeft ? LEFT : RIGHT;
		int other = clickedLeft ? RIGHT : LEFT;
		if (this.middle != EMPTY) {
			int rolled = this.middle;
			this.middle = EMPTY;
			this.order.clear();
			put(clicked, id);
			put(other, rolled);
			return;
		}
		if (get(clicked) == EMPTY) {
			put(clicked, id);
		} else if (get(other) == EMPTY) {
			put(other, id);
		} else {
			// upstream: the first free slot on the clicked side, else a new one at the end
			for (int i = 0; i < this.order.size(); i++) {
				if (this.order.get(i) == EMPTY && i % 2 == clicked) {
					this.order.set(i, id);
					return;
				}
			}
			if (this.order.size() % 2 != clicked) {
				this.order.add(EMPTY);
			}
			this.order.add(id);
		}
	}

	// entity id -> slot, for the client sync and the renderers.
	public Map<Integer, Integer> slots() {
		Map<Integer, Integer> map = new HashMap<>();
		if (this.middle != EMPTY) {
			map.put(this.middle, MIDDLE);
		}
		for (int i = 0; i < this.order.size(); i++) {
			if (this.order.get(i) != EMPTY) {
				map.put(this.order.get(i), i);
			}
		}
		return map;
	}

	private int get(int slot) {
		return slot < this.order.size() ? this.order.get(slot) : EMPTY;
	}

	private void put(int slot, int id) {
		while (this.order.size() <= slot) {
			this.order.add(EMPTY);
		}
		this.order.set(slot, id);
	}

	private void trim() {
		for (int i = this.order.size() - 1; i >= 0 && this.order.get(i) == EMPTY; i--) {
			this.order.remove(i);
		}
	}
}
