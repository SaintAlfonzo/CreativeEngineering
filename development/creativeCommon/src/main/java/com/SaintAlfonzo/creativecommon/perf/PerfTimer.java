// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import java.util.Arrays;

/**
 * Nested timers of the T2 server tick hooks (server thread only). A hook pushes a key at its start and pops the same
 * key at its end; {@link #pop} returns the total time and leaves the self time (total minus the timed hooks nested in
 * it) in {@link #lastSelf}. Pairing is by key identity, so a start whose end never ran (another mod canceled the
 * method after our HEAD inject, or an exception) is dropped when an outer key pops, and an end without a start is
 * ignored. {@link #reset} runs at the end of every server tick, so nothing leaks past one tick.
 */
public final class PerfTimer {
	private static Object[] keys = new Object[32];
	private static long[] starts = new long[32];
	private static long[] child = new long[32];
	private static int depth;
	/** Self time of the last successful pop. */
	public static long lastSelf;

	private PerfTimer() {}

	public static void push(Object key) {
		if (depth == keys.length) {
			if (depth >= 4096) return; // runaway (pushes without pops): stop growing until the tick ends
			keys = Arrays.copyOf(keys, depth * 2);
			starts = Arrays.copyOf(starts, depth * 2);
			child = Arrays.copyOf(child, depth * 2);
		}
		keys[depth] = key;
		child[depth] = 0;
		starts[depth++] = System.nanoTime();
	}

	/** Total nanoseconds since the matching push, or -1 when the key is not on the stack. */
	public static long pop(Object key) {
		int d = depth - 1;
		while (d >= 0 && keys[d] != key) d--;
		if (d < 0) return -1; // not timed (outside the stride) or never started: no clock read
		long dt = System.nanoTime() - starts[d];
		lastSelf = dt - child[d];
		for (int i = d; i < depth; i++) keys[i] = null;
		depth = d;
		if (d > 0) child[d - 1] += dt;
		return dt;
	}

	public static int depth() {
		return depth;
	}

	public static void reset() {
		for (int i = 0; i < depth; i++) keys[i] = null;
		depth = 0;
	}
}
