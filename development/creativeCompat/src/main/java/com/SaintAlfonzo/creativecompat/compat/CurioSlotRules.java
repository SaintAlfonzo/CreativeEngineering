// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * What the Curios slot audit reports (feature_writeup/curios_slots.md 5). Plain Java (no Minecraft or Curios classes), so
 * tools/test_curio_slot_audit.sh checks it headless; {@link CurioSlots} is the Curios half. Nothing here changes a slot.
 */
public final class CurioSlotRules {

	/** Item ids named per finding; the rest are counted. */
	static final int SHOWN = 8;

	private CurioSlotRules() {
	}

	/** One registration as a mod asked for it. A null priority or icon leaves the choice to Curios. */
	public record Request(String mod, String slot, int size, Integer priority, String icon) {
	}

	/** One slot type as Curios built it, with every mod that asked for it. */
	public record Slot(String id, int size, int priority, String icon, List<String> mods) {
	}

	/**
	 * @param slots    the built slot types by id
	 * @param items    the items that fit a slot, by slot id (also ids that are no slot type)
	 * @param homeless items with a curio capability that fit no slot
	 */
	public static List<String> audit(List<Request> requests, Map<String, Slot> slots, Map<String, List<String>> items,
			List<String> homeless) {
		List<String> out = new ArrayList<>();
		for (Request r : requests) {
			Slot s = slots.get(r.slot());
			if (s == null) {
				out.add("slot " + r.slot() + " of " + r.mod() + " does not exist (removed by a config or a mixin)");
				continue;
			}
			List<String> diff = new ArrayList<>();
			if (s.size() != r.size()) diff.add("size " + r.size() + " -> " + s.size());
			if (r.priority() != null && s.priority() != r.priority()) diff.add("priority " + r.priority() + " -> " + s.priority());
			if (r.icon() != null && !r.icon().equals(s.icon())) diff.add("icon " + r.icon() + " -> " + s.icon());
			if (!diff.isEmpty()) out.add("slot " + r.slot() + " of " + r.mod() + " was changed: " + String.join(", ", diff) + "; asked for by "
					+ String.join(" ", new TreeSet<>(s.mods())));
		}
		for (Slot s : slots.values()) {
			if (items.getOrDefault(s.id(), List.of()).isEmpty())
				out.add("slot " + s.id() + " fits no item; asked for by " + String.join(" ", new TreeSet<>(s.mods())));
		}
		items.forEach((slot, ids) -> {
			// CuriosHelper.isStackValid: an item tagged curio fits every slot, so that tag needs no slot of its own
			if (!slots.containsKey(slot) && !slot.equals("curio") && !ids.isEmpty()) out.add("no slot " + slot + ", but its tag has " + list(ids));
		});
		if (!homeless.isEmpty()) out.add("curio items that fit no slot: " + list(homeless));
		return out;
	}

	private static String list(List<String> ids) {
		List<String> sorted = new ArrayList<>(new TreeSet<>(ids));
		String shown = String.join(" ", sorted.subList(0, Math.min(SHOWN, sorted.size())));
		return sorted.size() + " item(s): " + shown + (sorted.size() > SHOWN ? " and " + (sorted.size() - SHOWN) + " more" : "");
	}
}
