// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.share;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Ids kept for a while, at most a set number of them; the oldest go first. */
final class RecentIds {

	private final int most;
	private final long keep;
	private final Map<UUID, Long> ids = new LinkedHashMap<>();

	RecentIds(int most, long keep) {
		this.most = most;
		this.keep = keep;
	}

	void add(UUID id, long now) {
		ids.remove(id);
		ids.put(id, now);
		ids.values().removeIf(at -> now - at > keep);
		while (ids.size() > most) {
			Iterator<UUID> oldest = ids.keySet().iterator();
			oldest.next();
			oldest.remove();
		}
	}

	boolean has(UUID id, long now) {
		Long at = ids.get(id);
		return at != null && now - at <= keep;
	}
}
