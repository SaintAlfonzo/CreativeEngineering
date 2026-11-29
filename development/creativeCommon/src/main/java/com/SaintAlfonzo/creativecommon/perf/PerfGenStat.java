// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;

/**
 * One per-second total of a T3 world generation or lighting hook (perf.md 3.10). Unlike {@link PerfStat} (server thread
 * only) these are written by every worldgen worker and the light threads at once: the counters are {@link LongAdder}s
 * and the flush (once a second, any thread, under {@link PerfGen}'s lock) takes and resets them. A flush that races a
 * hook moves that call into the next second; nothing is lost.
 */
public final class PerfGenStat {
	public final String a, b, c;
	public final LongAdder calls = new LongAdder(), timed = new LongAdder(), nanos = new LongAdder(), self = new LongAdder(),
			x1 = new LongAdder(), x2 = new LongAdder();
	private final AtomicLong longest = new AtomicLong(), longest2 = new AtomicLong();
	/** Per-id timing counter (a shared counter would time the same ids every chunk: features run in a fixed order). */
	int seq;

	public PerfGenStat(String a, String b, String c) {
		this.a = a;
		this.b = b;
		this.c = c;
	}

	/** A call (counted at the hook's start, timed or not). */
	public void count() {
		calls.increment();
	}

	/** The time of a timed call (its call was counted by {@link #count}). */
	public void time(long dt, long selfNanos) {
		timed.increment();
		nanos.add(dt);
		self.add(selfNanos);
		long l = longest.get();
		while (dt > l && !longest.compareAndSet(l, dt)) l = longest.get();
	}

	/** A second maximum (the chunk status wall time). */
	public void max2(long v) {
		long l = longest2.get();
		while (v > l && !longest2.compareAndSet(l, v)) l = longest2.get();
	}

	/** Values taken by one flush; nanos and self are raw (the timed calls only), {@link #scaled} brings them to all calls. */
	public static final class Taken {
		public long calls, timed, nanos, self, longest, longest2, x1, x2;

		public long scaled(long v) {
			return scale(v, calls, timed);
		}
	}

	Taken take() {
		Taken t = new Taken();
		t.calls = calls.sumThenReset();
		t.timed = timed.sumThenReset();
		t.nanos = nanos.sumThenReset();
		t.self = self.sumThenReset();
		t.longest = longest.getAndSet(0);
		t.longest2 = longest2.getAndSet(0);
		t.x1 = x1.sumThenReset();
		t.x2 = x2.sumThenReset();
		return t;
	}

	static long scale(long v, long calls, long timed) {
		if (timed <= 0) return 0;
		return timed >= calls ? v : (long) ((double) v * calls / timed);
	}

	/**
	 * Entries keyed by a scope object (a level, a biome source class ...) and a key object (a placed feature, a carver
	 * ...), both by identity. Each thread keeps its own identity cache in front of one shared map by name, so a hook costs
	 * a thread-local read and an identity lookup; names are resolved once per thread and object.
	 */
	public abstract static class Table {
		private final ConcurrentHashMap<String, PerfGenStat> shared = new ConcurrentHashMap<>();
		private final ThreadLocal<Cache> cache = ThreadLocal.withInitial(Cache::new);
		private volatile int generation;

		private static final class Cache {
			int generation = -1;
			Object lastScope;
			IdentityHashMap<Object, PerfGenStat> last;
			final IdentityHashMap<Object, IdentityHashMap<Object, PerfGenStat>> byScope = new IdentityHashMap<>();
		}

		/** Names of (scope, key); {@code ctx} carries what the hook has to resolve them (a registry access). */
		protected abstract String[] names(Object scope, Object key, Object ctx);

		public PerfGenStat get(Object scope, Object key, Object ctx) {
			Cache c = cache.get();
			if (c.generation != generation) {
				c.byScope.clear();
				c.lastScope = null;
				c.last = null;
				c.generation = generation;
			}
			IdentityHashMap<Object, PerfGenStat> m;
			if (scope == c.lastScope && c.last != null) {
				m = c.last;
			} else {
				m = c.byScope.computeIfAbsent(scope, k -> new IdentityHashMap<>());
				c.lastScope = scope;
				c.last = m;
			}
			PerfGenStat s = m.get(key);
			if (s == null) {
				String[] n = names(scope, key, ctx);
				String id = n[0] + '\u0001' + n[1] + '\u0001' + (n.length > 2 ? n[2] : "");
				s = shared.computeIfAbsent(id, k -> new PerfGenStat(n[0], n[1], n.length > 2 ? n[2] : ""));
				m.put(key, s);
			}
			return s;
		}

		/** A stat by names only (no identity cache), for rare calls. */
		public PerfGenStat byName(String a, String b, String c) {
			return shared.computeIfAbsent(a + '\u0001' + b + '\u0001' + c, k -> new PerfGenStat(a, b, c));
		}

		public interface Sink {
			void write(PerfGenStat s, Taken t);
		}

		public void flush(Sink sink) {
			List<PerfGenStat> all = new ArrayList<>(shared.values());
			for (PerfGenStat s : all) {
				Taken t = s.take();
				if (t.calls != 0 || t.timed != 0 || t.x1 != 0 || t.x2 != 0) sink.write(s, t);
			}
		}

		/** Drops every entry (another server): the thread caches notice the new generation on their next call. */
		public void clear() {
			shared.clear();
			generation++;
		}

		public int size() {
			return shared.size();
		}
	}
}
