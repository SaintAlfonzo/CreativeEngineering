// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ListenerSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ListenerStats;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.IEventListener;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Times the listeners on Forge's main event bus (T2 spike, perf.md 3.8). The event bus loads before mixins, so no
 * mixin can time it; instead, once a recording enables ListenerStats or ListenerSlow, every registered listener is
 * replaced by a {@link Timed} wrapper, in both places the bus keeps it:
 *  - EventBus.listeners (target object -> its listeners), which EventBus.unregister reads, so unregistering a wrapped
 *    object removes the wrappers it holds;
 *  - each event's ListenerList$ListenerListInst.priorities for this bus, under its own write lock, then forceRebuild.
 * Listeners registered later are wrapped by the next scan (once a second while recording, when the bus's target count
 * changed, and every 30 s). EventPriority markers are left alone (the bus checks their class). With no recording the
 * wrapper costs one static boolean read per call. If the bus internals are not as expected (another eventbus version),
 * nothing is wrapped and {@link #status()} says why; listeners are then only in the CPU samples (report_md sampled
 * handler table).
 */
public final class PerfListeners {
	private static final Logger LOGGER = LogUtils.getLogger();
	/** ASMEventHandler.toString is "ASM: " + target + " " + method name + descriptor; the method is the last token. */
	private static final Pattern ASM_METHOD = Pattern.compile("^ASM: .* ([\\w$]+)\\([^ ]*$");

	private PerfListeners() {}

	private static boolean failed;
	private static String status = "not wrapped yet (no recording has enabled listener events)";
	private static int lastTargets = -1, wrapped;
	private static long lastFullScan;
	private static final List<Timed> ACTIVE = new ArrayList<>();
	private static final List<Timed> ACTIVE_CLIENT = new ArrayList<>(); // render thread (T4)

	public static String status() {
		return status;
	}

	public static int wrappedCount() {
		return wrapped;
	}

	/** One listener's wrapper. Totals are server-thread calls only; slow calls are recorded from any thread. */
	public static final class Timed implements IEventListener {
		final IEventListener inner;
		final String name, mod;
		final Map<Class<?>, long[]> perEvent = new IdentityHashMap<>();
		boolean listed;

		Timed(IEventListener inner, String name, String mod) {
			this.inner = inner;
			this.name = name;
			this.mod = mod;
		}

		/** Render thread totals (T4, perf.md 3.11), kept apart from the server thread's. */
		final Map<Class<?>, long[]> perEventClient = new IdentityHashMap<>();
		boolean listedClient;

		@Override
		public void invoke(Event event) {
			if (PerfFrames.listeners && Thread.currentThread() == PerfFrames.renderThread()) {
				invokeClient(event);
				return;
			}
			if (!PerfT2.listeners) {
				inner.invoke(event);
				return;
			}
			boolean server = Thread.currentThread() == PerfEvents.serverThread();
			// other threads (render, workers) are timed only for the deep slow-call event; the server thread at the stride
			if (server ? !PerfT2.timeThis(PerfT2.K_LISTENER, PerfT2.deepListeners) : !PerfT2.deepListeners) {
				inner.invoke(event);
				if (server) count(event.getClass());
				return;
			}
			if (server && PerfT2.deepListeners) PerfT2.deepTimers++;
			long t0 = System.nanoTime();
			try {
				inner.invoke(event);
			} finally {
				long dt = System.nanoTime() - t0;
				if (server) {
					long[] a = count(event.getClass());
					a[3]++;
					a[1] += dt;
					if (dt > a[2]) a[2] = dt;
				}
				if (PerfT2.deepListeners && dt >= PerfT2.SLOW_LISTENER_NANOS) {
					ListenerSlow e = new ListenerSlow();
					if (e.isEnabled()) {
						e.event = event.getClass().getName();
						e.listener = name;
						e.mod = mod;
						e.callTime = dt;
						e.commit();
					}
				}
			}
		}

		/** A render thread call: counted, timed at the client stride (every call while ListenerSlow is on). */
		private void invokeClient(Event event) {
			if (!PerfFrames.timeListener()) {
				inner.invoke(event);
				countClient(event.getClass());
				return;
			}
			if (PerfFrames.deepListeners) PerfFrames.deepTimers++;
			long t0 = System.nanoTime();
			try {
				inner.invoke(event);
			} finally {
				long dt = System.nanoTime() - t0;
				long[] a = countClient(event.getClass());
				a[3]++;
				a[1] += dt;
				if (dt > a[2]) a[2] = dt;
				if (PerfFrames.deepListeners && dt >= PerfT2.SLOW_LISTENER_NANOS) {
					ListenerSlow e = new ListenerSlow();
					if (e.isEnabled()) {
						e.event = event.getClass().getName();
						e.listener = name;
						e.mod = mod;
						e.callTime = dt;
						e.commit();
					}
				}
			}
		}

		private long[] countClient(Class<?> ev) {
			long[] a = perEventClient.get(ev);
			if (a == null) {
				a = new long[4];
				perEventClient.put(ev, a);
			}
			a[0]++;
			if (!listedClient) {
				listedClient = true;
				ACTIVE_CLIENT.add(this);
			}
			return a;
		}

		/** [calls, timed nanos, longest, timed calls] of one event class; server thread only. */
		private long[] count(Class<?> ev) {
			long[] a = perEvent.get(ev);
			if (a == null) {
				a = new long[4];
				perEvent.put(ev, a);
			}
			a[0]++;
			if (!listed) {
				listed = true;
				ACTIVE.add(this);
			}
			return a;
		}

		@Override
		public String listenerName() {
			return inner.listenerName();
		}

		@Override
		public String toString() {
			return inner.toString();
		}
	}

	/** The next scan wraps again even when the bus's target count did not change. */
	static void forceRescan() {
		lastTargets = -1;
	}

	/** Once a second (server thread) while listener events are recorded. */
	static void scan() {
		scan(MinecraftForge.EVENT_BUS);
	}

	/**
	 * Wraps what is not wrapped yet on {@code bus} (Forge's main bus in the game; a test bus headless). Synchronized: the
	 * server thread (T2) and the render thread (T4, PerfFrames) both scan once a second.
	 */
	static synchronized void scan(IEventBus bus) {
		PerfT2.seen(PerfT2.HOOK_LISTENERS);
		if (failed) return;
		try {
			Map<?, ?> targets = (Map<?, ?>) field(bus.getClass(), "listeners").get(bus);
			long now = System.currentTimeMillis();
			if (targets.size() == lastTargets && now - lastFullScan < 30_000L) return;
			lastTargets = targets.size();
			lastFullScan = now;
			wrap(bus, targets);
		} catch (Throwable t) {
			failed = true;
			status = "not wrapped: the event bus is not as expected (" + t + "); listeners are in the CPU samples only";
			LOGGER.warn("[perf] event listener timing off: {}", t.toString());
		}
	}

	private static void wrap(IEventBus bus, Map<?, ?> targets) throws Exception {
		int busId = field(bus.getClass(), "busID").getInt(bus);
		Map<IEventListener, Timed> swap = new IdentityHashMap<>();
		for (Map.Entry<?, ?> en : targets.entrySet()) {
			@SuppressWarnings("unchecked")
			List<IEventListener> list = (List<IEventListener>) en.getValue();
			synchronized (list) { // Collections.synchronizedList
				for (int i = 0; i < list.size(); i++) {
					IEventListener l = list.get(i);
					if (l instanceof Timed || l instanceof EventPriority) continue;
					Timed t = new Timed(l, name(en.getKey(), l), module(en.getKey()));
					swap.put(l, t);
					list.set(i, t);
				}
			}
		}
		if (swap.isEmpty()) return;
		Class<?> listClass = Class.forName("net.minecraftforge.eventbus.ListenerList");
		Class<?> instClass = Class.forName("net.minecraftforge.eventbus.ListenerList$ListenerListInst");
		Field allLists = field(listClass, "allLists"), lists = field(listClass, "lists");
		Field priorities = field(instClass, "priorities"), lock = field(instClass, "writeLock");
		Method rebuild = instClass.getDeclaredMethod("forceRebuild");
		rebuild.setAccessible(true);
		int n = 0;
		for (Object ll : new ArrayList<>((List<?>) allLists.get(null))) {
			Object[] insts = (Object[]) lists.get(ll);
			if (insts == null || busId >= insts.length || insts[busId] == null) continue;
			Object inst = insts[busId];
			Semaphore sem = (Semaphore) lock.get(inst);
			boolean changed = false;
			sem.acquireUninterruptibly();
			try {
				@SuppressWarnings("unchecked")
				List<List<IEventListener>> prio = (List<List<IEventListener>>) priorities.get(inst);
				for (List<IEventListener> p : prio) {
					for (int i = 0; i < p.size(); i++) {
						Timed t = swap.get(p.get(i));
						if (t != null) {
							p.set(i, t);
							changed = true;
							n++;
						}
					}
				}
			} finally {
				sem.release();
			}
			if (changed) rebuild.invoke(inst);
		}
		wrapped += swap.size();
		status = "wrapped " + wrapped + " listeners on the Forge event bus (" + n + " registrations)";
		LOGGER.info("[perf] {}", status);
	}

	private static Field field(Class<?> c, String name) throws NoSuchFieldException {
		Field f = c.getDeclaredField(name);
		f.setAccessible(true);
		return f;
	}

	/** "class#method" for an ASM handler, the target's class (without the lambda suffix) for addListener lambdas. */
	static String name(Object target, IEventListener l) {
		Class<?> c = target instanceof Class<?> k ? k : target.getClass();
		String n = c.getName();
		int lam = n.indexOf("$$Lambda");
		if (lam > 0) return n.substring(0, lam) + " (lambda)";
		Matcher m = ASM_METHOD.matcher(String.valueOf(l));
		return m.find() ? n + "#" + m.group(1) : n;
	}

	static String module(Object target) {
		Class<?> c = target instanceof Class<?> k ? k : target.getClass();
		String m = c.getModule().getName();
		return m == null ? "?" : m;
	}

	static void flush() {
		for (Timed t : ACTIVE) {
			for (Map.Entry<Class<?>, long[]> en : t.perEvent.entrySet()) {
				long[] a = en.getValue();
				if (a[0] == 0) continue;
				ListenerStats e = new ListenerStats();
				e.event = en.getKey().getName();
				e.listener = t.name;
				e.mod = t.mod;
				e.calls = a[0];
				e.timed = a[3];
				e.time = a[3] == 0 ? 0 : (long) ((double) a[1] * a[0] / a[3]);
				e.longest = a[2];
				e.commit();
				a[0] = a[1] = a[2] = a[3] = 0;
			}
			t.listed = false;
		}
		ACTIVE.clear();
	}

	/** Once a second on the render thread (PerfFrames): ClientListenerStats per listener and event class. */
	static void flushClient() {
		boolean write = PerfFrames.listeners;
		for (Timed t : ACTIVE_CLIENT) {
			for (Map.Entry<Class<?>, long[]> en : t.perEventClient.entrySet()) {
				long[] a = en.getValue();
				if (a[0] == 0) continue;
				if (write) {
					PerfFrameEvents.ClientListenerStats e = new PerfFrameEvents.ClientListenerStats();
					if (e.isEnabled()) {
						e.event = en.getKey().getName();
						e.listener = t.name;
						e.mod = t.mod;
						e.calls = a[0];
						e.timed = a[3];
						e.time = a[3] == 0 ? 0 : (long) ((double) a[1] * a[0] / a[3]);
						e.longest = a[2];
						e.commit();
					}
				}
				a[0] = a[1] = a[2] = a[3] = 0;
			}
			t.listedClient = false;
		}
		ACTIVE_CLIENT.clear();
	}
}
