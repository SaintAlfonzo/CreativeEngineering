// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.melting;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

/**
 * The melt ticks {@link Melting} has scheduled in one level: position (BlockPos.asLong) to the game time the tick is
 * due. Scheduled ticks are keyed by position and block only, so a block's scheduled tick cannot say who scheduled it;
 * other code schedules ticks on the same targets (Snow! Real Magic's {@code snowGravity} schedules one 2 ticks after
 * every snow layer change, so each melt was followed by another melt 2 ticks later and a stack went in about a
 * second). {@link Melting#onScheduledTick} melts only on a tick this table says is due ({@link #MELT}); an earlier
 * tick ({@link #EARLY}) re-arms the pending melt tick; a tick this table does not know ({@link #UNKNOWN}: saved before
 * a restart, or another mod's on a target nothing found) only arms one when a source still reaches the target.
 * In memory only (the vanilla tick itself is saved with the chunk); server thread only. Pure, for headless tests.
 */
final class MeltTicks {

	static final int MELT = 0, EARLY = 1, UNKNOWN = 2;
	/** Entries this far past their due time are dropped (their tick ran on another block or the target is gone). */
	static final long STALE = 1200;
	private static final long NONE = Long.MIN_VALUE;

	private final Long2LongOpenHashMap due = new Long2LongOpenHashMap();
	private long nextPurge = NONE;

	MeltTicks() {
		due.defaultReturnValue(NONE);
	}

	/**
	 * A melt tick wanted in {@code delay} ticks: the due time kept. A melt tick still pending (due later than now)
	 * stays as it is, so a second finder does not push it back.
	 */
	long arm(long pos, long now, int delay) {
		purge(now);
		long old = due.get(pos);
		if (old != NONE && old > now) return old;
		long at = now + Math.max(1, delay);
		due.put(pos, at);
		return at;
	}

	/** What a scheduled tick at {@code pos} running at {@code now} is. */
	int kind(long pos, long now) {
		long at = due.get(pos);
		if (at == NONE) return UNKNOWN;
		return now >= at ? MELT : EARLY;
	}

	/** Ticks left until the pending melt tick (at least 1); call on {@link #EARLY}. */
	int left(long pos, long now) {
		long at = due.get(pos);
		return (int) Math.max(1, Math.min(Integer.MAX_VALUE, at - now));
	}

	/** The melt tick at {@code pos} ran. */
	void consume(long pos) {
		due.remove(pos);
	}

	int size() {
		return due.size();
	}

	/** Drops entries more than {@link #STALE} ticks past due, at most once per {@link #STALE} ticks. */
	void purge(long now) {
		if (nextPurge != NONE && now < nextPurge) return;
		nextPurge = now + STALE;
		long cutoff = now - STALE;
		due.long2LongEntrySet().removeIf(e -> e.getLongValue() < cutoff);
	}
}
