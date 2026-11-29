// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import java.util.Arrays;

/**
 * Per-thread state of the T3 hooks (perf.md 3.10): a nested timer stack like {@link PerfTimer} (which is server
 * thread only) for the deep noise hooks and density functions, which run on every worldgen worker; the depth of biome
 * source calls (a wrapping source such as Blueprint's calls the vanilla one: only the outermost call counts); the
 * level of the chunk status and the stat of the feature, carver or structure call in progress; and the light engine
 * whose batch runs on this thread. Pairing is by key identity, so a start whose end never ran is dropped
 * when an outer key pops.
 */
public final class PerfGenTimer {
	/** Statuses, features, carvers, structures, surface, biome lookups, light batches: timed by their own stride. */
	private static final ThreadLocal<PerfGenTimer> OUTER = ThreadLocal.withInitial(PerfGenTimer::new);
	/** Deep noise parts and density functions: a call inside a timed one is always timed, so self times are exact. */
	private static final ThreadLocal<PerfGenTimer> NOISE = ThreadLocal.withInitial(PerfGenTimer::new);

	private Object[] keys = new Object[16];
	private long[] starts = new long[16];
	private long[] child = new long[16];
	private int depth;
	/** Self time and start of the last successful pop. */
	public long lastSelf, lastStart;
	/** Level of the chunk status running on this thread (carvers and structure starts have none of their own). */
	public Object genLevel;
	/** The stat of the feature, carver, structure start or placement in progress (they do not nest in each other). */
	public PerfGenStat curFeature, curCarver, curStart, curPlace;
	/** Last biome source class and its stat; the flag epoch the biome depth belongs to. */
	public Object biomeSource;
	public PerfGenStat biomeStat;
	public int biomeEpoch;
	/** Biome source calls in progress on this thread. */
	public int biomeDepth;
	/** Totals of the light engine whose batch runs on this thread, or null. */
	public Object lightAcc;
	public long lightBlock, lightSky;

	public static PerfGenTimer outer() {
		return OUTER.get();
	}

	public static PerfGenTimer noise() {
		return NOISE.get();
	}

	public void push(Object key) {
		if (depth == keys.length) {
			if (depth >= 4096) return;
			keys = Arrays.copyOf(keys, depth * 2);
			starts = Arrays.copyOf(starts, depth * 2);
			child = Arrays.copyOf(child, depth * 2);
		}
		keys[depth] = key;
		child[depth] = 0;
		starts[depth++] = System.nanoTime();
	}

	/** Total nanoseconds since the matching push, or -1 when the key is not on the stack (not timed). */
	public long pop(Object key) {
		int d = depth - 1;
		while (d >= 0 && keys[d] != key) d--;
		if (d < 0) return -1;
		long dt = System.nanoTime() - starts[d];
		lastStart = starts[d];
		lastSelf = dt - child[d];
		for (int i = d; i < depth; i++) keys[i] = null;
		depth = d;
		if (d > 0) child[d - 1] += dt;
		return dt;
	}

	public int depth() {
		return depth;
	}

	public void reset() {
		for (int i = 0; i < depth; i++) keys[i] = null;
		depth = 0;
	}
}
