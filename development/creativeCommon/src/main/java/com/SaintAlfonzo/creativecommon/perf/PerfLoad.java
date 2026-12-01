// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.DataFixStats;
import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.JeiFilterPart;
import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.JeiStage;
import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.LoadStage;
import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.ReloadListener;
import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.SavedDataRead;
import com.SaintAlfonzo.creativecommon.perf.PerfLoadEvents.ScriptLoad;
import jdk.jfr.Event;
import jdk.jfr.EventType;

import java.lang.annotation.Annotation;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Loading hooks of row T5 (feature_writeup/perf.md 3.9): stage marks, reload listeners, KubeJS script files, saved-data
 * reads with their data fixer time, and JEI's start steps, plugins and ingredient filter parts. Called by the
 * *PerfMixin classes and the stage listeners ({@link PerfLoadStages}, client: {@code PerfLoadClient}); no game types in
 * signatures beyond plain objects, so the headless test drives it directly.
 *
 * Switching: loading runs before the first server tick, where PerfT2 refreshes its flags, so these hooks ask JFR
 * directly ({@link EventType#isEnabled()}, a field read) on each call. Every call is timed: loading calls are few
 * (hundreds of listeners and scripts, a few thousand saved-data files), except the JEI filter parts, which use a stride
 * on a slow clock (PerfT2.TIMER_PAIR_NANOS).
 */
public final class PerfLoad {
	private PerfLoad() {}

	static final EventType STAGE = type(LoadStage.class), RELOAD = type(ReloadListener.class), SCRIPT = type(ScriptLoad.class),
			SAVED = type(SavedDataRead.class), FIX = type(DataFixStats.class), JEI = type(JeiStage.class),
			JEI_PART = type(JeiFilterPart.class);

	private static EventType type(Class<? extends Event> c) {
		try {
			return EventType.getEventType(c);
		} catch (Throwable t) {
			return null; // no JFR in this JVM: every hook stays off
		}
	}

	static boolean on(EventType t) {
		return t != null && t.isEnabled();
	}

	// ── stages ──

	private static final long JVM_START_MS = jvmStart();
	private static final Set<String> ONCE = new HashSet<>();
	/** 0 before the first world, then the number of the world opened in this JVM. */
	public static volatile int world;

	private static long jvmStart() {
		try {
			return ManagementFactory.getRuntimeMXBean().getStartTime();
		} catch (Throwable t) {
			return System.currentTimeMillis();
		}
	}

	/** A stage boundary. Also writes the data fix totals so far, so they split at the stages. */
	public static void stage(String stage, String side) {
		flushFixes();
		if (!on(STAGE)) return;
		LoadStage e = new LoadStage();
		e.stage = stage;
		e.sinceJvmStart = Math.max(0, System.currentTimeMillis() - JVM_START_MS) * 1_000_000L;
		e.world = world;
		e.side = side;
		e.commit();
	}

	/** A stage that happens once per JVM (mods constructing, title screen ...); later calls are ignored. */
	public static void stageOnce(String stage, String side) {
		synchronized (ONCE) {
			if (!ONCE.add(stage)) return;
		}
		stage(stage, side);
	}

	/** A world opens (server about to start): the world stages count again. */
	public static void worldOpened(String side) {
		world++;
		stage("world open", side);
	}

	// ── reload listeners ──

	private static final AtomicInteger RELOADS = new AtomicInteger();

	/** One listener of one reload: CPU time in its prepare (background) and apply (game thread) tasks. */
	public static final class ReloadTimer {
		final Object listener;
		String name;
		final AtomicLong prepare = new AtomicLong(), apply = new AtomicLong();
		final AtomicInteger prepareTasks = new AtomicInteger(), applyTasks = new AtomicInteger();
		ReloadListener event;

		ReloadTimer(Object listener) {
			this.listener = listener;
		}
	}

	/** Timers created while a reload instance is being constructed (its constructor runs on one thread). */
	private static final ThreadLocal<List<ReloadTimer>> PENDING = ThreadLocal.withInitial(ArrayList::new);

	private static ReloadTimer timer(Object listener, String name) {
		List<ReloadTimer> l = PENDING.get();
		for (int i = l.size() - 1; i >= 0; i--) if (l.get(i).listener == listener) return l.get(i);
		ReloadTimer t = new ReloadTimer(listener);
		t.name = name == null ? listener.getClass().getName() : name;
		l.add(t);
		return t;
	}

	private static Executor timed(Executor ex, AtomicLong time, AtomicInteger tasks) {
		return r -> ex.execute(() -> {
			long t0 = System.nanoTime();
			try {
				r.run();
			} finally {
				time.addAndGet(System.nanoTime() - t0);
				tasks.incrementAndGet();
			}
		});
	}

	/** The background executor handed to one listener's reload, wrapped to time its tasks. */
	public static Executor prepareExecutor(Object listener, String name, Executor ex) {
		if (!on(RELOAD) || ex == null) return ex;
		PerfT2.seen(PerfT2.HOOK_RELOAD);
		ReloadTimer t = timer(listener, name);
		return timed(ex, t.prepare, t.prepareTasks);
	}

	/** The game-thread executor handed to one listener's reload, wrapped to time its tasks. */
	public static Executor applyExecutor(Object listener, String name, Executor ex) {
		if (!on(RELOAD) || ex == null) return ex;
		ReloadTimer t = timer(listener, name);
		return timed(ex, t.apply, t.applyTasks);
	}

	/** End of the reload instance's constructor: one event per listener when the whole reload is done. */
	public static void reloadCreated(CompletableFuture<?> allDone) {
		List<ReloadTimer> l = PENDING.get();
		if (l.isEmpty()) return;
		List<ReloadTimer> timers = new ArrayList<>(l);
		l.clear();
		if (allDone == null) return;
		int id = RELOADS.incrementAndGet();
		String kind = "data packs";
		for (ReloadTimer t : timers) {
			if (t.listener.getClass().getName().startsWith("net.minecraft.client.")) {
				kind = "resource packs";
				break;
			}
		}
		for (ReloadTimer t : timers) {
			t.event = new ReloadListener();
			t.event.begin();
		}
		String k = kind;
		allDone.whenComplete((v, err) -> {
			for (ReloadTimer t : timers) {
				ReloadListener e = t.event;
				e.end();
				e.reload = id;
				e.kind = k;
				e.listener = t.name;
				e.listenerClass = t.listener.getClass().getName();
				e.prepare = t.prepare.get();
				e.prepareTasks = t.prepareTasks.get();
				e.apply = t.apply.get();
				e.applyTasks = t.applyTasks.get();
				e.listeners = timers.size();
				e.commit();
			}
		});
	}

	// ── KubeJS script files ──

	public static boolean scriptsOn() {
		return on(SCRIPT);
	}

	public static void scriptLoaded(String scriptType, String pack, String file, long nanos, boolean failed) {
		PerfT2.seen(PerfT2.HOOK_SCRIPT);
		ScriptLoad e = new ScriptLoad();
		e.scriptType = scriptType;
		e.pack = pack;
		e.file = file;
		e.time = nanos;
		e.failed = failed;
		e.commit();
	}

	// ── saved data and data fixes ──

	static final class SavedRead {
		String id;
		long start, fix, vanilla;
		int from, to;
	}

	static final class FixState {
		long start, vanillaStart, vanilla;
		Object type;
		int from, to;
		boolean timing;
	}

	private static final ThreadLocal<SavedRead> SAVED_NOW = new ThreadLocal<>();
	private static final ThreadLocal<FixState> FIX_NOW = ThreadLocal.withInitial(FixState::new);

	public static void savedStart(String id) {
		if (!on(SAVED)) return;
		PerfT2.seen(PerfT2.HOOK_SAVED);
		SavedRead r = new SavedRead();
		r.id = id;
		SAVED_NOW.set(r); // no nesting; a read that threw leaves its entry, replaced here
		r.start = System.nanoTime();
	}

	/** End of a saved-data read (a read that throws is not reported). */
	public static void savedEnd(String id) {
		SavedRead r = SAVED_NOW.get();
		if (r == null) return;
		long dt = System.nanoTime() - r.start;
		SAVED_NOW.remove();
		if (!r.id.equals(id)) return;
		SavedDataRead e = new SavedDataRead();
		e.id = id;
		e.fixTime = r.fix;
		e.vanillaFixTime = r.vanilla;
		e.readTime = Math.max(0, dt - r.fix);
		e.fromVersion = r.from;
		e.toVersion = r.to;
		e.fixers = fixers();
		e.commit();
	}

	/**
	 * Just before a caller's NbtUtils.update call (saved data, chunks, entities, players, structures): timed from the
	 * caller's side, so every mod's hook on update counts (one that cancels at RETURN, as Steam 'n' Rails does, would
	 * skip a RETURN inject inside update).
	 */
	public static void fixCall(Object type, int from, int to) {
		FixState s = FIX_NOW.get();
		s.timing = SAVED_NOW.get() != null || on(FIX);
		if (!s.timing) return;
		PerfT2.seen(PerfT2.HOOK_DATAFIX);
		s.type = type;
		s.from = from;
		s.to = to;
		s.vanilla = 0;
		s.vanillaStart = 0;
		s.start = System.nanoTime();
	}

	/** Around DataFixer.update inside NbtUtils.update: the vanilla DataFixerUpper part. */
	public static void vanillaStart() {
		FixState s = FIX_NOW.get();
		if (s.timing) s.vanillaStart = System.nanoTime();
	}

	public static void vanillaEnd() {
		FixState s = FIX_NOW.get();
		if (s.timing && s.vanillaStart != 0) {
			s.vanilla += System.nanoTime() - s.vanillaStart;
			s.vanillaStart = 0;
		}
	}

	/** Just after the caller's NbtUtils.update call returned. */
	public static void fixReturned() {
		FixState s = FIX_NOW.get();
		if (!s.timing) return;
		s.timing = false;
		long dt = System.nanoTime() - s.start;
		SavedRead r = SAVED_NOW.get();
		if (r != null) {
			r.fix += dt;
			r.vanilla += s.vanilla;
			r.from = s.from;
			r.to = s.to;
		}
		Object t = s.type;
		s.type = null;
		if (on(FIX)) addFix(t == null ? "?" : t instanceof Enum<?> en ? en.name() : t.toString(), dt, s.vanilla, s.from < s.to);
	}

	static final class FixAgg {
		long calls, upgraded, time, vanilla, longest;
	}

	private static final Map<String, FixAgg> FIXES = new LinkedHashMap<>();

	static void addFix(String type, long dt, long vanilla, boolean upgraded) {
		synchronized (FIXES) {
			FixAgg a = FIXES.computeIfAbsent(type, k -> new FixAgg());
			a.calls++;
			if (upgraded) a.upgraded++;
			a.time += dt;
			a.vanilla += vanilla;
			if (dt > a.longest) a.longest = dt;
		}
	}

	/** Writes the data fix totals since the last call (at every stage, and once a second from PerfT2.second). */
	public static void flushFixes() {
		List<DataFixStats> out = new ArrayList<>();
		synchronized (FIXES) {
			if (FIXES.isEmpty()) return;
			String fx = fixers();
			for (Map.Entry<String, FixAgg> en : FIXES.entrySet()) {
				FixAgg a = en.getValue();
				DataFixStats e = new DataFixStats();
				e.fixType = en.getKey();
				e.calls = a.calls;
				e.upgraded = a.upgraded;
				e.time = a.time;
				e.vanillaTime = a.vanilla;
				e.longest = a.longest;
				e.fixers = fx;
				out.add(e);
			}
			FIXES.clear();
		}
		for (DataFixStats e : out) e.commit();
	}

	private static volatile String fixers;
	/** The class whose merged mixins are the data fixer hooks: NbtUtils (set by the mixin; the test sets its own). */
	public static volatile Class<?> fixerHost;

	/** Mixins merged into NbtUtils that hook its update methods (a DataFixer or DataFixTypes parameter), our own left out. */
	public static String fixers() {
		String f = fixers;
		if (f != null) return f;
		f = fixersOf(fixerHost);
		fixers = f;
		return f;
	}

	@SuppressWarnings("unchecked")
	static String fixersOf(Class<?> host) {
		if (host == null) return "?";
		Set<String> out = new TreeSet<>();
		try {
			Class<? extends Annotation> merged = (Class<? extends Annotation>) Class.forName(
					"org.spongepowered.asm.mixin.transformer.meta.MixinMerged", false, host.getClassLoader());
			Method mixin = merged.getMethod("mixin");
			for (Method m : host.getDeclaredMethods()) {
				Annotation a = m.getAnnotation(merged);
				if (a == null) continue;
				boolean fix = false;
				for (Class<?> p : m.getParameterTypes()) {
					String n = p.getName();
					if (n.equals("com.mojang.datafixers.DataFixer") || n.endsWith(".DataFixTypes")) fix = true;
				}
				String name = (String) mixin.invoke(a);
				if (fix && !name.startsWith("com.SaintAlfonzo.")) out.add(name);
			}
		} catch (Throwable t) {
			return "?";
		}
		return out.isEmpty() ? "vanilla" : String.join(", ", out);
	}

	// ── JEI (types kept out: the JEI mixins pass plain objects) ──

	private static final Map<Object, long[]> JEI_TIMERS = new IdentityHashMap<>();
	private static final Map<Object, String> JEI_MESSAGES = new IdentityHashMap<>();

	/** LoggedTimer.start(message): a JEI start step. "Building ingredient filter" also opens the filter part timing. */
	public static void jeiTimerStart(Object timer, String message) {
		if (!on(JEI) && !on(JEI_PART)) return;
		PerfT2.seen(PerfT2.HOOK_JEI_TIMER);
		synchronized (JEI_TIMERS) {
			JEI_TIMERS.put(timer, new long[]{System.nanoTime()});
			JEI_MESSAGES.put(timer, message);
		}
		if (message != null && message.toLowerCase().contains("ingredient filter") && on(JEI_PART)) filterOpen();
	}

	public static void jeiTimerStop(Object timer) {
		long[] t;
		String msg;
		synchronized (JEI_TIMERS) {
			t = JEI_TIMERS.remove(timer);
			msg = JEI_MESSAGES.remove(timer);
		}
		if (t == null) return;
		long dt = System.nanoTime() - t[0];
		if (msg != null && msg.toLowerCase().contains("ingredient filter")) filterClose();
		JeiStage e = new JeiStage();
		e.stage = msg;
		e.plugin = "";
		e.time = dt;
		e.commit();
	}

	/** PluginCaller.callOnPlugins(title, plugins, func): each plugin's call timed. */
	public static <T> Consumer<T> jeiPlugins(String title, Consumer<T> func, Function<T, String> uid) {
		if (func == null || !on(JEI)) return func;
		PerfT2.seen(PerfT2.HOOK_JEI_PLUGIN);
		return p -> {
			long t0 = System.nanoTime();
			try {
				func.accept(p);
			} finally {
				long dt = System.nanoTime() - t0;
				JeiStage e = new JeiStage();
				e.stage = title;
				String u;
				try {
					u = uid.apply(p);
				} catch (Throwable x) {
					u = p == null ? "?" : p.getClass().getName();
				}
				e.plugin = u;
				e.time = dt;
				e.commit();
			}
		};
	}

	private static volatile Thread filterThread;
	private static final long[] P_CALLS = new long[128], P_TIMED = new long[128], P_STRINGS = new long[128],
			P_TIME = new long[128], P_LONGEST = new long[128];
	private static final long[] P_COUNTER = new long[128];
	private static int partMask;
	private static long partStart;

	static void filterOpen() {
		synchronized (P_CALLS) {
			java.util.Arrays.fill(P_CALLS, 0);
			java.util.Arrays.fill(P_TIMED, 0);
			java.util.Arrays.fill(P_STRINGS, 0);
			java.util.Arrays.fill(P_TIME, 0);
			java.util.Arrays.fill(P_LONGEST, 0);
		}
		// time one call in 4 on a slow clock (HPET: ~1.2 us per read; a filter build makes ~200k of these calls)
		partMask = PerfT2.TIMER_PAIR_NANOS > 400 ? 3 : 0;
		java.util.Arrays.fill(P_COUNTER, 0);
		partStart = 0;
		filterThread = Thread.currentThread();
		PerfT2.seen(PerfT2.HOOK_JEI_PART);
	}

	/**
	 * HEAD of PrefixInfo.getStrings: true when this call is timed. The stride counts per prefix: JEI calls the prefixes
	 * in a fixed order per element, so one shared counter would time the same few prefixes every time.
	 */
	public static boolean partStart(char prefix) {
		if (Thread.currentThread() != filterThread) return false;
		if ((++P_COUNTER[prefix & 127] & partMask) != 0) {
			partStart = 0;
			return false;
		}
		partStart = System.nanoTime();
		return true;
	}

	/** RETURN of PrefixInfo.getStrings, with the prefix char and how many strings it made. */
	public static void partEnd(char prefix, int strings) {
		if (Thread.currentThread() != filterThread) return;
		int i = prefix & 127;
		P_CALLS[i]++;
		P_STRINGS[i] += strings;
		if (partStart != 0) {
			long dt = System.nanoTime() - partStart;
			partStart = 0;
			P_TIMED[i]++;
			P_TIME[i] += dt;
			if (dt > P_LONGEST[i]) P_LONGEST[i] = dt;
		}
	}

	static void filterClose() {
		if (filterThread == null) return;
		filterThread = null;
		for (int i = 0; i < 128; i++) {
			if (P_CALLS[i] == 0) continue;
			JeiFilterPart e = new JeiFilterPart();
			e.prefix = i == 0 ? "" : String.valueOf((char) i);
			e.part = partName((char) i);
			e.calls = P_CALLS[i];
			e.timed = P_TIMED[i];
			e.strings = P_STRINGS[i];
			e.time = P_TIMED[i] == 0 ? 0 : (long) ((double) P_TIME[i] * P_CALLS[i] / P_TIMED[i]);
			e.longest = P_LONGEST[i];
			e.commit();
		}
	}

	/** JEI 11's search prefixes (ElementPrefixParser): '\0' plain name, @ mod, # tooltip, $ tag, ^ color, & resource id. */
	static String partName(char c) {
		switch (c) {
			case 0: return "name (no prefix)";
			case '@': return "mod name";
			case '#': return "tooltip";
			case '$': return "tag";
			case '^': return "color";
			case '&': return "resource id";
			case '%': return "creative tab";
			default: return "prefix " + c;
		}
	}
}
