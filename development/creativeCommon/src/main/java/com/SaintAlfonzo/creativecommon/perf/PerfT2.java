// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.CommandBlockStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.FunctionLine;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.FunctionStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.GoalStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ListenerSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ListenerStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.NeighborUpdateStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.PathSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.PathfindStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.PerfLevel;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.RandomTickSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.RandomTickStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.RunConditions;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ScheduledTickSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ScheduledTickStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.SpawnAttempt;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.SpawnStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.WeatherStats;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import jdk.jfr.FlightRecorder;
import jdk.jfr.Recording;
import jdk.jfr.RecordingState;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Switching, levels and the per-second flush of the T2 hooks (feature_writeup/perf.md 3.8). Driven by
 * {@link PerfEvents} once a second at the end of a server tick: every flag below is a static boolean the hooks read
 * first, refreshed from which pack events a running recording enables, so with no recording a hook costs one read.
 *
 * Levels: normal = the *Stats events (on in ce-server.jfc). Deep = the @Enabled(false) events, on while a recording
 * enables any of them: a second recording "ce-deep" ({@link #startDeep}, /cdevperf deep, or tools/perf/sp.sh deep with
 * server/perf/ce-deep.jfc). A deep window writes PerfLevel events and an estimated cost (deep timers x nanoTime cost).
 */
public final class PerfT2 {
	public static final String DEEP_RECORDING = "ce-deep";
	/** Fixed thresholds of the deep slow-call events. */
	public static final long SLOW_RANDOM_TICK_NANOS = 500_000L, SLOW_SCHEDULED_NANOS = 500_000L,
			SLOW_LISTENER_NANOS = 2_000_000L, SLOW_PATH_NANOS = 2_000_000L;

	// normal level (a deep event of the same hook also switches the hook on)
	public static volatile boolean randomTicks, weather, spawning, functions, commandBlocks, scheduled, neighbors,
			listeners, pathfinding;
	// deep level
	public static volatile boolean deep, deepRandomTicks, deepSpawning, deepFunctionLines, deepScheduled, deepListeners,
			goals, deepPaths;
	/** Deep-only timer pairs since the window opened, for the cost estimate (server thread). */
	public static long deepTimers;

	public static final int HOOK_RANDOM_TICK = 1, HOOK_FLUID_TICK = 2, HOOK_CHUNK_TICK = 4, HOOK_SPAWN = 8,
			HOOK_CUSTOM_SPAWN = 16, HOOK_FUNCTION = 32, HOOK_FUNCTION_LINE = 64, HOOK_COMMAND_BLOCK = 128,
			HOOK_SCHEDULED = 256, HOOK_NEIGHBOR = 512, HOOK_PATHFIND = 1024, HOOK_GOAL = 2048, HOOK_LISTENERS = 4096,
			// T5 loading hooks (PerfLoad, perf.md 3.9)
			HOOK_RELOAD = 8192, HOOK_SCRIPT = 16384, HOOK_SAVED = 32768, HOOK_DATAFIX = 65536, HOOK_JEI_TIMER = 131072,
			HOOK_JEI_PLUGIN = 262144, HOOK_JEI_PART = 524288;
	private static final String[] HOOK_NAMES = {"random tick", "fluid random tick", "chunk tick (weather)", "natural spawning",
			"custom spawners", "datapack functions", "function lines", "command blocks", "scheduled ticks", "neighbor updates",
			"pathfinding", "AI goals", "event listeners", "loading: reload listeners", "loading: KubeJS script files",
			"loading: saved-data reads", "loading: data fixer", "loading: JEI steps (client)", "loading: JEI plugins (client)",
			"loading: JEI ingredient filter parts (client)"};
	private static volatile int hooksSeen;

	private static final Map<String, Class<? extends Event>> CLASSES = new LinkedHashMap<>();
	private static final List<String> DEEP = new ArrayList<>();
	private static final EventType[] TYPES;
	static {
		CLASSES.put("random ticks", RandomTickStats.class);
		CLASSES.put("chunk ticks and weather", WeatherStats.class);
		CLASSES.put("spawning", SpawnStats.class);
		CLASSES.put("datapack functions", FunctionStats.class);
		CLASSES.put("command blocks", CommandBlockStats.class);
		CLASSES.put("scheduled ticks", ScheduledTickStats.class);
		CLASSES.put("neighbor updates", NeighborUpdateStats.class);
		CLASSES.put("event listeners", ListenerStats.class);
		CLASSES.put("pathfinding", PathfindStats.class);
		CLASSES.put("level marks", PerfLevel.class);
		CLASSES.put("run conditions", RunConditions.class);
		CLASSES.put("deep: slow random ticks", RandomTickSlow.class);
		CLASSES.put("deep: spawn attempts", SpawnAttempt.class);
		CLASSES.put("deep: function lines", FunctionLine.class);
		CLASSES.put("deep: slow scheduled ticks and updates", ScheduledTickSlow.class);
		CLASSES.put("deep: slow listeners", ListenerSlow.class);
		CLASSES.put("deep: AI goals", GoalStats.class);
		CLASSES.put("deep: slow path searches", PathSlow.class);
		// T5 loading events (PerfLoad reads their switches itself; listed here for /cdevperf status)
		CLASSES.put("loading: stages", PerfLoadEvents.LoadStage.class);
		CLASSES.put("loading: reload listeners", PerfLoadEvents.ReloadListener.class);
		CLASSES.put("loading: KubeJS script files", PerfLoadEvents.ScriptLoad.class);
		CLASSES.put("loading: saved-data reads", PerfLoadEvents.SavedDataRead.class);
		CLASSES.put("loading: data fixes", PerfLoadEvents.DataFixStats.class);
		CLASSES.put("loading: JEI steps and plugins", PerfLoadEvents.JeiStage.class);
		CLASSES.put("loading: JEI ingredient filter parts", PerfLoadEvents.JeiFilterPart.class);
		// T4 client frame events (PerfFrames reads its switches itself, perf.md 3.11); the deep one is enabled by startDeep
		CLASSES.put("client: frames", PerfFrameEvents.ClientFrame.class);
		CLASSES.put("client: render stages", PerfFrameEvents.RenderStageStats.class);
		CLASSES.put("client: renderers", PerfFrameEvents.RendererStats.class);
		CLASSES.put("client: client ticks", PerfFrameEvents.ClientTickStats.class);
		CLASSES.put("client: event listeners", PerfFrameEvents.ClientListenerStats.class);
		CLASSES.put("client: chunk builds", PerfFrameEvents.ChunkBuildStats.class);
		CLASSES.put("client: hooks and conditions", PerfFrameEvents.ClientHooks.class);
		CLASSES.put("deep: client slow render calls", PerfFrameEvents.RendererSlow.class);
		PerfGenEvents.labels(CLASSES); // T3 world generation and lighting (PerfGen reads its switches itself, perf.md 3.10)
		TYPES = new EventType[CLASSES.size()];
		int i = 0;
		for (Map.Entry<String, Class<? extends Event>> e : CLASSES.entrySet()) {
			try {
				TYPES[i] = EventType.getEventType(e.getValue());
			} catch (Throwable t) {
				// JFR not available: every flag stays false
			}
			if (e.getKey().startsWith("deep: ")) DEEP.add(e.getValue().getAnnotation(jdk.jfr.Name.class).value());
			i++;
		}
	}

	/**
	 * Cost of one System.nanoTime() pair, measured at class load. It differs a lot between machines: about 2.4 us with
	 * the HPET clock source (the dev machine), tens of nanoseconds with TSC. Timing every random tick,
	 * neighbor update or listener call with a slow clock would cost milliseconds per tick, so each high-frequency hook
	 * kind times at most {@link #BUDGET_NANOS} of clock reads per tick: once a second its stride (time one call in
	 * 2^k) is set from the last second's calls. Every call is still counted, times are scaled up to all calls, and the
	 * events carry how many calls were timed. A call inside an already timed hook is always timed (exact self times),
	 * except listener calls: they do not push onto PerfTimer, so no parent subtracts them, and events posted inside
	 * timed hooks made 1 in 5 listener calls timed (about 1,000 clock pairs, 2.6 ms per tick with HPET; SQ-PF-16,
	 * r1129pf). They keep their own stride. The deep level times every call of its hooks and states the cost.
	 */
	public static final double TIMER_PAIR_NANOS = calibrate(2000);
	public static final long BUDGET_NANOS = 50_000L;
	public static final int K_RANDOM = 0, K_CHUNK = 1, K_SCHEDULED = 2, K_NEIGHBOR = 3, K_SPAWN = 4, K_LISTENER = 5, K_GOAL = 6;
	private static final String[] KIND_NAMES = {"random ticks", "chunk ticks", "scheduled ticks", "neighbor updates", "spawning",
			"listeners", "goals"};
	static final int[] MASKS = new int[7]; // package-private for the headless test
	static final int[] COUNTERS = new int[7];
	private static final long[] CALLS = new long[7];
	private static int ticksThisSecond;
	public static boolean anyStride;

	/** True for the call that gets timed: inside an already timed hook, for the deep level, or one in the kind's stride. */
	public static boolean timeThis(int kind, boolean deepAll) {
		CALLS[kind]++;
		return deepAll || (kind != K_LISTENER && PerfTimer.depth() != 0) || (++COUNTERS[kind] & MASKS[kind]) == 0;
	}

	/** Strides for the next second, from this second's calls per tick and the clock cost. */
	private static void strides() {
		int ticks = Math.max(1, ticksThisSecond);
		ticksThisSecond = 0;
		double allowed = Math.max(1, BUDGET_NANOS / TIMER_PAIR_NANOS);
		boolean any = false;
		for (int k = 0; k < MASKS.length; k++) {
			double perTick = CALLS[k] / (double) ticks;
			CALLS[k] = 0;
			int stride = 1;
			while (stride < 1024 && perTick / stride > allowed) stride <<= 1;
			MASKS[k] = stride - 1;
			any |= stride > 1;
		}
		anyStride = any;
	}

	public static String strideText() {
		StringBuilder sb = new StringBuilder();
		for (int k = 0; k < MASKS.length; k++) {
			if (sb.length() > 0) sb.append(", ");
			sb.append(KIND_NAMES[k]).append(" 1/").append(MASKS[k] + 1);
		}
		return sb.toString();
	}

	private static boolean recordingSeen;
	private static long lastConditions;
	private static PerfLevel deepEvent;
	private static long deepTickNanos, tickStart;
	private static MinecraftServer lastServer;

	private PerfT2() {}

	public static void seen(int hook) {
		if ((hooksSeen & hook) == 0) hooksSeen |= hook;
	}

	/** Event label -> enabled, for /cdevperf status. */
	public static void enabledEvents(Map<String, Boolean> out) {
		int i = 0;
		for (String label : CLASSES.keySet()) out.put(label, on(TYPES[i++]));
	}

	/** Hooks that have not run since start (not applied, or nothing to do yet). */
	public static List<String> hooksNotRun() {
		List<String> out = new ArrayList<>();
		for (int i = 0; i < HOOK_NAMES.length; i++) if ((hooksSeen & (1 << i)) == 0) out.add(HOOK_NAMES[i]);
		if (PerfFrames.renderThread() != null) out.addAll(PerfFrames.hooksNotRun()); // client (T4)
		out.addAll(PerfGen.hooksNotRun()); // world generation and lighting (T3)
		return out;
	}

	public static List<String> deepEventNames() {
		return DEEP;
	}

	private static boolean on(EventType t) {
		return t != null && t.isEnabled();
	}

	private static boolean on(int i) {
		return on(TYPES[i]);
	}

	/** Called by PerfEvents at the start of every server tick (only while deep: the cost estimate needs tick time). */
	public static void tickStarted() {
		if (deep) tickStart = System.nanoTime();
	}

	public static void tickEnded() {
		ticksThisSecond++;
		if (deep && tickStart != 0) deepTickNanos += System.nanoTime() - tickStart;
		if (PerfTimer.depth() != 0) PerfTimer.reset();
		PerfFunctions.tickEnded();
		PerfGen.tick(); // T3 chunk task queues
	}

	/** Once a second on the server thread, after PerfEvents' own flush and refresh. */
	public static void second(MinecraftServer server, boolean anyPackEvent) {
		if (server != lastServer) {
			// a new integrated server (another world): drop the keys of the old one
			lastServer = server;
			PerfTicks.clear();
			PerfSpawns.clear();
			PerfFunctions.clear();
			PerfAi.clear();
		}
		PerfTicks.flush();
		PerfSpawns.flush();
		PerfFunctions.flush();
		PerfAi.flush();
		PerfListeners.flush();
		PerfLoad.flushFixes(); // chunk and player data fixes while the server runs
		PerfGen.second(server); // T3 world generation and lighting
		boolean wasDeep = deep;
		refresh();
		strides();
		if (listeners) PerfListeners.scan();
		boolean any = anyPackEvent || randomTicks || spawning || functions || listeners || deep;
		long now = System.currentTimeMillis();
		if (any && !recordingSeen) {
			PerfLevel e = new PerfLevel();
			e.level = "normal";
			e.commit();
		}
		if (any && (!recordingSeen || now - lastConditions >= 60_000L) && server != null) {
			lastConditions = now;
			RunConditions c = new RunConditions();
			if (c.isEnabled()) {
				c.renderDistance = server.getPlayerList().getViewDistance();
				c.simulationDistance = server.getPlayerList().getSimulationDistance();
				c.players = server.getPlayerCount();
				c.dedicated = server.isDedicatedServer();
				c.timerPairNanos = TIMER_PAIR_NANOS;
				c.strides = strideText();
				c.commit();
			}
		}
		recordingSeen = any;
		if (deep && !wasDeep) deepOpened();
		else if (!deep && wasDeep) deepClosed();
	}

	private static void refresh() {
		randomTicks = on(0) || on(11);
		weather = on(1);
		spawning = on(2) || on(12);
		functions = on(3) || on(13);
		commandBlocks = on(4);
		scheduled = on(5) || on(14);
		neighbors = on(6) || on(14);
		listeners = on(7) || on(15);
		pathfinding = on(8) || on(17);
		deepRandomTicks = on(11);
		deepSpawning = on(12);
		deepFunctionLines = on(13);
		deepScheduled = on(14);
		deepListeners = on(15);
		goals = on(16);
		deepPaths = on(17);
		deep = deepRandomTicks || deepSpawning || deepFunctionLines || deepScheduled || deepListeners || goals || deepPaths;
	}

	private static void deepOpened() {
		deepTimers = 0;
		deepTickNanos = 0;
		tickStart = 0;
		deepEvent = new PerfLevel();
		deepEvent.begin();
		PerfLevel mark = new PerfLevel();
		mark.level = "deep-start";
		Recording r = find(DEEP_RECORDING);
		Instant start = r == null ? null : r.getStartTime();
		Duration d = r == null ? null : r.getDuration();
		mark.until = start != null && d != null ? start.plus(d).toEpochMilli() : 0;
		mark.commit();
	}

	private static void deepClosed() {
		PerfLevel e = deepEvent;
		deepEvent = null;
		if (e == null) return;
		e.end();
		e.level = "deep";
		e.until = System.currentTimeMillis();
		e.deepCostPct = deepCostPct();
		e.commit();
	}

	/** Deep timer pairs times the cost of two nanoTime calls, over the server tick time of the window. */
	public static double deepCostPct() {
		return deepTickNanos <= 0 ? 0 : 100.0 * deepTimers * TIMER_PAIR_NANOS / deepTickNanos;
	}

	private static double calibrate(int n) {
		long t0 = System.nanoTime(), x = 0;
		for (int i = 0; i < n; i++) x += System.nanoTime();
		long dt = System.nanoTime() - t0;
		return x == 42 ? 0 : 2.0 * dt / n;
	}

	// ── the deep recording ──

	public static Recording find(String name) {
		try {
			if (!FlightRecorder.isAvailable() || !FlightRecorder.isInitialized()) return null;
			for (Recording r : FlightRecorder.getFlightRecorder().getRecordings()) {
				if (r.getState() == RecordingState.RUNNING && name.equals(r.getName())) return r;
			}
		} catch (Throwable t) {
			// no JFR
		}
		return null;
	}

	private static boolean otherRecording() {
		for (Recording r : FlightRecorder.getFlightRecorder().getRecordings()) {
			if (r.getState() == RecordingState.RUNNING && !DEEP_RECORDING.equals(r.getName())) return true;
		}
		return false;
	}

	/**
	 * Starts (or restarts) the deep window for {@code seconds}. With another recording running, the deep events land in
	 * its dumps; without one, the deep recording is written to {@code dir}/deep-<time>.jfr when it ends. Returns a
	 * message for the command.
	 */
	public static String startDeep(int seconds, Path dir) {
		if (!FlightRecorder.isAvailable()) return "JFR is not available in this JVM";
		stopDeep();
		Recording r = new Recording();
		r.setName(DEEP_RECORDING);
		for (String n : DEEP) {
			if (n.endsWith("ListenerSlow")) r.enable(n).withThreshold(Duration.ZERO).withStackTrace();
			else r.enable(n).withThreshold(Duration.ZERO);
		}
		r.setDuration(Duration.ofSeconds(Math.max(1, seconds)));
		r.setToDisk(true);
		String where;
		if (otherRecording()) {
			where = "the deep events go into the running recording's dumps";
		} else {
			try {
				Files.createDirectories(dir);
				Path out = dir.resolve("deep-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + ".jfr");
				r.setDestination(out);
				where = "no other recording runs: written to " + out.getFileName() + " when it ends (deep events only)";
			} catch (Exception e) {
				where = "no other recording runs and no destination could be set (" + e + ")";
			}
		}
		r.start();
		return "deep level on for " + seconds + " s; " + where;
	}

	public static boolean stopDeep() {
		Recording r = find(DEEP_RECORDING);
		if (r == null) return false;
		try {
			r.stop(); // writes the destination file, when one is set
		} catch (Exception e) {
			// already stopping, or the file could not be written
		}
		r.close();
		return true;
	}
}
