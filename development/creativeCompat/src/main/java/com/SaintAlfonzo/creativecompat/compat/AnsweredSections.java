// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Sections of distant terrain a server has answered for, so the game does not ask again for ten minutes. Distant Horizons
 * itself puts a refused section straight back into its list of missing ones, asks again within a tick or two, and logs an
 * error with a stack trace each time; a section the server has only in part counts as missing just the same.
 * Filled by {@code mixin.DhRemoteAnswerMixin}, read by {@code mixin.DhRemoteQueueMixin}. No Distant Horizons or game classes.
 */
public final class AnsweredSections {

	public static final AnsweredSections CLIENT = new AnsweredSections();

	static final long KEEP_MS = 10 * 60 * 1000;
	/** Above this many, old entries are looked for and dropped. */
	private static final int TIDY_AT = 4096;

	private record Section(String dimension, long pos) {}

	private final Map<Section, Long> until = new ConcurrentHashMap<>();
	private volatile int tidyAt = TIDY_AT;

	public void add(String dimension, long pos, long now) {
		until.put(new Section(dimension, pos), now + KEEP_MS);
		if (until.size() < tidyAt) return;
		until.values().removeIf(end -> end <= now);
		tidyAt = Math.max(TIDY_AT, until.size() * 2);
	}

	public boolean has(String dimension, long pos, long now) {
		Long end = until.get(new Section(dimension, pos));
		return end != null && now < end;
	}

	public void clear() {
		until.clear();
	}

	int size() {
		return until.size();
	}
}
