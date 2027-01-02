// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeloot.treasure;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * A circle an unread map has searched without finding anything, kept in the map's tag so the next search skips it
 * (STP-228). {@code player}: the circle only counts for this player, because a treasure in it was passed over for being on
 * one of their maps; null for everyone. No Minecraft types, tested without the game (tools/test_treasure_maps.sh).
 */
public record SearchedArea(String dimension, int x, int z, int radius, UUID player) {

	/** How much smaller than the search the remembered circle is: a structure's part can lie this far from its start. */
	public static final int MARGIN = 128;
	/** Circles one map remembers; the oldest go first. */
	public static final int MOST = 16;

	public boolean holds(double blockX, double blockZ) {
		double dx = blockX - x, dz = blockZ - z;
		return dx * dx + dz * dz <= (double) radius * radius;
	}

	public boolean countsFor(String dimension, UUID player) {
		return this.dimension.equals(dimension) && (this.player == null || this.player.equals(player));
	}

	/** This circle lies in the other one, which counts wherever this one does. */
	private boolean within(SearchedArea o) {
		if (!dimension.equals(o.dimension) || o.player != null && !Objects.equals(player, o.player) || radius > o.radius) return false;
		double dx = x - o.x, dz = z - o.z, room = o.radius - radius;
		return dx * dx + dz * dz <= room * room;
	}

	/** The list with one more circle: without those the new one covers, and no longer than {@link #MOST}. */
	public static List<SearchedArea> with(List<SearchedArea> old, SearchedArea add) {
		List<SearchedArea> out = new ArrayList<>();
		for (SearchedArea a : old) {
			if (add.within(a)) return List.copyOf(old);
			if (!a.within(add)) out.add(a);
		}
		out.add(add);
		return List.copyOf(out.subList(Math.max(0, out.size() - MOST), out.size()));
	}
}
