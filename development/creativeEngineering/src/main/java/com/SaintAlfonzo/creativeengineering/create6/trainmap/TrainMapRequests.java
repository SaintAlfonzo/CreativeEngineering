// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Who has a train map open, by the tick of the last request. A player who stops asking drops out after {@link #KEEP} ticks;
 * asking more often brings nothing, since only a player not on the list is answered at once.
 */
final class TrainMapRequests {
	static final int KEEP = 20;

	private final Map<UUID, Integer> lastRequest = new HashMap<>();

	/** @return whether the player is new on the list and gets an answer now */
	boolean request(UUID player, int tick) {
		Integer last = lastRequest.put(player, tick);
		return last == null || isOver(last, tick);
	}

	/** Drops the players who stopped asking. */
	void expire(int tick) {
		for (Iterator<Integer> it = lastRequest.values().iterator(); it.hasNext(); ) if (isOver(it.next(), tick)) it.remove();
	}

	private static boolean isOver(int last, int tick) {
		return tick - last > KEEP || tick < last;
	}

	boolean isEmpty() {
		return lastRequest.isEmpty();
	}

	Set<UUID> players() {
		return lastRequest.keySet();
	}

	void remove(UUID player) {
		lastRequest.remove(player);
	}

	void clear() {
		lastRequest.clear();
	}
}
