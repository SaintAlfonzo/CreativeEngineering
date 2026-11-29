// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.logic;

import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Memo for the bundled Spice of Life configs' {@code matchesAnyPattern(itemId, patterns)} (Apple Pie's
 * SOLSweetPotatoConfig and Carrot's SOLCarrotConfig, mixin.ApplePieConfigPatternMixin and
 * mixin.CarrotConfigPatternMixin). Upstream turns every glob into a fresh regex on every call; it runs for every item
 * in JEI's ingredient filter build through the food tooltips (about 5% of filter samples, plan_load_tick_perf.md
 * Phase 2, row P4). Same answers: one result per item id and pattern list.
 *
 * <p>Keyed by the list's identity: Forge's ConfigValue hands out the same cached list until a config load, reload or
 * world change clears it, so a new list means new results. Cleared whole on each config's {@code onConfigReload}, and
 * when more lists than any config holds have been seen (configs with caching off).
 */
public final class PatternMemo {
	private static final int MAX_LISTS = 16;
	private static final Map<Collection<?>, Map<String, Boolean>> MEMO = new IdentityHashMap<>();

	private PatternMemo() {}

	/** The memoized answer, or null when not yet known. */
	public static Boolean get(String id, Collection<?> patterns) {
		Map<String, Boolean> m;
		synchronized (MEMO) {
			m = MEMO.get(patterns);
		}
		return m == null ? null : m.get(id);
	}

	public static void put(String id, Collection<?> patterns, boolean result) {
		Map<String, Boolean> m;
		synchronized (MEMO) {
			m = MEMO.get(patterns);
			if (m == null) {
				if (MEMO.size() >= MAX_LISTS) MEMO.clear();
				m = new ConcurrentHashMap<>();
				MEMO.put(patterns, m);
			}
		}
		m.put(id, result);
	}

	public static void clear() {
		synchronized (MEMO) {
			MEMO.clear();
		}
	}
}
