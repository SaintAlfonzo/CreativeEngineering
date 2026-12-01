// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

/**
 * One per-second total of a T2 hook (a block id in one dimension, a function, a listener ...): up to three names and
 * the counters. Owned by the server thread; {@link Table#flush} walks the entries used since the last flush.
 */
public final class PerfStat {
	public final String a, b, c;
	public final int n;
	/** calls = every call; timed = the calls that were timed (all of them, or a stride of them, see PerfT2.timeThis). */
	public long calls, timed, nanos, self, longest, x1, x2;
	boolean listed;

	public PerfStat(String a, String b, String c, int n) {
		this.a = a;
		this.b = b;
		this.c = c;
		this.n = n;
	}

	public void add(Table t, long dt, long selfNanos) {
		if (!listed) {
			listed = true;
			t.active.add(this);
		}
		calls++;
		timed++;
		nanos += dt;
		self += selfNanos;
		if (dt > longest) longest = dt;
	}

	/** A call that was not timed (outside the timing stride): counted, its time estimated from the timed ones. */
	public void count(Table t) {
		if (!listed) {
			listed = true;
			t.active.add(this);
		}
		calls++;
	}

	/** A timed total scaled up to every call (equal to v when every call was timed). */
	public long scaled(long v) {
		if (timed == 0) return 0;
		return timed == calls ? v : (long) ((double) v * calls / timed);
	}

	/** Counts without time (spawn results, spawns). */
	public void touch(Table t) {
		if (!listed) {
			listed = true;
			t.active.add(this);
		}
	}

	void reset() {
		calls = timed = nanos = self = longest = x1 = x2 = 0;
	}

	/** Entries keyed by a scope object (a level, a mob category, ...) and a key object, both by identity. */
	public abstract static class Table {
		final List<PerfStat> active = new ArrayList<>();
		private final IdentityHashMap<Object, IdentityHashMap<Object, PerfStat>> byScope = new IdentityHashMap<>();
		private Object lastScope;
		private IdentityHashMap<Object, PerfStat> last;

		protected abstract PerfStat create(Object scope, Object key);

		public PerfStat get(Object scope, Object key) {
			IdentityHashMap<Object, PerfStat> m;
			if (scope == lastScope && last != null) {
				m = last;
			} else {
				m = byScope.computeIfAbsent(scope, k -> new IdentityHashMap<>());
				lastScope = scope;
				last = m;
			}
			PerfStat s = m.get(key);
			if (s == null) {
				s = create(scope, key);
				m.put(key, s);
			}
			return s;
		}

		public interface Sink {
			void write(PerfStat s);
		}

		/** Writes and resets every entry used since the last call. */
		public void flush(Sink sink) {
			for (PerfStat s : active) {
				if (s.calls != 0 || s.self != 0 || s.x1 != 0 || s.x2 != 0) sink.write(s);
				s.reset();
				s.listed = false;
			}
			active.clear();
		}

		/** Drops everything (a level unloaded, a reload replaced the keys): entries rebuild on next use. */
		public void clear() {
			for (PerfStat s : active) s.listed = false;
			active.clear();
			byScope.clear();
			lastScope = null;
			last = null;
		}

		public int size() {
			int n = 0;
			for (IdentityHashMap<Object, PerfStat> m : byScope.values()) n += m.size();
			return n;
		}
	}
}
