// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.BiomeLookupStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.CarverStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.ChunkQueueStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.ChunkStatusStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.FeatureStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.StructureStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.SurfaceStats;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

/**
 * World generation hooks of row T3 (feature_writeup/perf.md 3.10) and the switching, strides and flush of every T3
 * event ({@link PerfLight} and {@link PerfDensity} report through here). Worldgen runs on the worker pool and the
 * server thread at once, so the totals are {@link PerfGenStat}s; the flush runs once a second from
 * {@link PerfT2#second} (server thread) or, while no server tick runs (world creation, a stalled tick), from a chunk
 * status hook. Every flag is a static boolean the hooks read first; with no recording a hook costs that read.
 *
 * Strides: features, carvers, structures, biome lookups, the deep noise parts and density functions are counted on
 * every call and timed on one call in 2^k of each id (a per-id counter: features run in a fixed order per chunk), with
 * k set once a second so a kind spends at most {@link #NORMAL_BUDGET_NANOS} (deep: {@link #DEEP_BUDGET_NANOS}) of clock
 * reads per second across all threads. Chunk statuses, surface building and light batches are rare and always timed.
 */
public final class PerfGen {
	public static final String DENSITY_PROPERTY = "creativecommon.perf.densityFunctions";
	public static final long NORMAL_BUDGET_NANOS = 5_000_000L, DEEP_BUDGET_NANOS = 50_000_000L;

	public static volatile boolean status, queues, features, carvers, structures, surface, biomes, light, deepNoise,
			deepDensity, deepLight;
	/** Bumped when the flags change: per-thread nesting state from before is dropped. */
	static volatile int epoch;

	public static final int K_FEATURE = 0, K_CARVER = 1, K_STRUCTURE = 2, K_BIOME = 3, K_NOISE = 4, K_DENSITY = 5;
	static final int[] MASKS = new int[6];
	private static final String[] KIND_NAMES = {"features", "carvers", "structures", "biome lookups", "noise parts",
			"density functions"};

	public static final int HOOK_STATUS = 1, HOOK_FEATURE = 2, HOOK_CARVER = 4, HOOK_START = 8, HOOK_PLACE = 16,
			HOOK_SURFACE = 32, HOOK_BIOME = 64, HOOK_LIGHT_BATCH = 128, HOOK_LIGHT_LAYER = 256, HOOK_LIGHT_TASK = 512,
			HOOK_NOISE_SLICE = 1024, HOOK_NOISE_STATE = 2048, HOOK_AQUIFER = 4096, HOOK_ORE = 8192, HOOK_BEARD = 16384,
			HOOK_LIGHT_CAUSE = 32768, HOOK_DENSITY = 65536;
	private static final String[] HOOK_NAMES = {"worldgen: chunk statuses", "worldgen: placed features", "worldgen: carvers",
			"worldgen: structure starts", "worldgen: structure placement", "worldgen: surface", "worldgen: biome lookups",
			"lighting: light batches", "lighting: block and sky engines", "lighting: light tasks", "deep: noise cell corners",
			"deep: noise block states", "deep: aquifer", "deep: ore veins", "deep: structure terrain shaping",
			"deep: light update causes", "deep: named density functions (launch switch -D" + DENSITY_PROPERTY + "=true)"};
	private static volatile int hooksSeen;

	private static final Map<String, Class<? extends Event>> LABELS = new LinkedHashMap<>();
	private static final EventType[] TYPES;
	static {
		PerfGenEvents.labels(LABELS);
		TYPES = new EventType[LABELS.size()];
		int i = 0;
		for (Class<? extends Event> c : LABELS.values()) {
			try {
				TYPES[i] = EventType.getEventType(c);
			} catch (Throwable t) {
				// no JFR: every flag stays false
			}
			i++;
		}
	}

	private PerfGen() {}

	public static void seen(int hook) {
		if ((hooksSeen & hook) == 0) hooksSeen |= hook;
	}

	public static List<String> hooksNotRun() {
		List<String> out = new ArrayList<>();
		for (int i = 0; i < HOOK_NAMES.length; i++) if ((hooksSeen & (1 << i)) == 0) out.add(HOOK_NAMES[i]);
		return out;
	}

	private static boolean on(int i) {
		return TYPES[i] != null && TYPES[i].isEnabled();
	}

	static void refresh() {
		boolean was = status || features || carvers || structures || surface || biomes || light || deepNoise || deepDensity
				|| deepLight;
		status = on(0);
		queues = on(1);
		features = on(2);
		carvers = on(3);
		structures = on(4);
		surface = on(5);
		biomes = on(6);
		light = on(7) || on(10);
		deepNoise = on(8);
		deepDensity = on(9);
		deepLight = on(10);
		boolean now = status || features || carvers || structures || surface || biomes || light || deepNoise || deepDensity
				|| deepLight;
		if (now != was) epoch++;
	}

	/** Strides for the next second from this second's calls per kind. */
	static void strides(long[] callsPerKind, double pairNanos) {
		for (int k = 0; k < MASKS.length; k++) {
			long budget = k >= K_NOISE ? DEEP_BUDGET_NANOS : NORMAL_BUDGET_NANOS;
			double allowed = Math.max(1, budget / Math.max(1.0, pairNanos));
			int stride = 1;
			while (stride < (1 << 16) && callsPerKind[k] / (double) stride > allowed) stride <<= 1;
			MASKS[k] = stride - 1;
		}
	}

	public static String strideText() {
		StringBuilder sb = new StringBuilder();
		for (int k = 0; k < MASKS.length; k++) {
			if (sb.length() > 0) sb.append(", ");
			sb.append(KIND_NAMES[k]).append(" 1/").append(MASKS[k] + 1);
		}
		return sb.toString();
	}

	/** True for the call to time: one in the kind's stride of this id's calls. */
	static boolean timeThis(PerfGenStat s, int kind) {
		return (++s.seq & MASKS[kind]) == 0;
	}

	// ── names ──

	static String dim(Object level) {
		if (level instanceof Level l) return l.dimension().location().toString();
		if (level instanceof ResourceKey<?> k) return k.location().toString();
		return level == null ? "?" : String.valueOf(level);
	}

	static String key(Registry<?> reg, Object value) {
		ResourceLocation rl = null;
		try {
			@SuppressWarnings("unchecked")
			Registry<Object> r = (Registry<Object>) reg;
			rl = r.getKey(value);
		} catch (Throwable t) {
			// not in this registry
		}
		return rl == null ? "(inline " + value.getClass().getSimpleName() + ")" : rl.toString();
	}

	static String holderKey(Holder<?> h) {
		return h.unwrapKey().map(k -> k.location().toString()).orElse("(inline)");
	}

	/** "Worker-Main-12" -> "Worker-Main", as the report groups threads. */
	static String threadGroup(String name) {
		if (name.equals("Server thread")) return name;
		String prev = null;
		while (!name.equals(prev)) {
			prev = name;
			name = name.replaceAll("[\\s#\\-]*(\\[\\d+\\]|\\d+)$", "");
		}
		return name.isEmpty() ? prev : name;
	}

	static final PerfGenStat.Table STATUS = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			return new String[] {dim(scope), ((ChunkStatus) key).getName(), threadGroup(Thread.currentThread().getName())};
		}
	};
	static final PerfGenStat.Table FEATURES = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			return new String[] {dim(scope), key(((WorldGenLevel) ctx).registryAccess().registryOrThrow(Registry.PLACED_FEATURE_REGISTRY), key)};
		}
	};
	static final PerfGenStat.Table CARVERS = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			return new String[] {dim(scope), key(((CarvingContext) ctx).registryAccess().registryOrThrow(Registry.CONFIGURED_CARVER_REGISTRY), key)};
		}
	};
	static final PerfGenStat.Table STARTS = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			return new String[] {dim(scope), holderKey((Holder<?>) ctx), "start"};
		}
	};
	static final PerfGenStat.Table PLACES = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			return new String[] {dim(scope), key(((WorldGenLevel) ctx).registryAccess().registryOrThrow(Registry.STRUCTURE_REGISTRY), key), "place"};
		}
	};
	static final PerfGenStat.Table SURFACES = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			String settings = key instanceof NoiseBasedChunkGenerator g ? holderKey(g.generatorSettings()) : key.getClass().getSimpleName();
			return new String[] {dim(scope), settings};
		}
	};
	static final PerfGenStat.Table BIOMES = new PerfGenStat.Table() {
		@Override
		protected String[] names(Object scope, Object key, Object ctx) {
			Class<?> c = (Class<?>) key;
			String n = c.getName();
			String label = n.startsWith("net.minecraft.") ? c.getSimpleName() : n;
			return new String[] {label, ""};
		}
	};

	// ── chunk statuses ──

	private static final ConcurrentHashMap<Object, AtomicInteger> IN_FLIGHT = new ConcurrentHashMap<>();
	private static volatile long lastSecondMillis;

	private static AtomicInteger inFlight(Object level) {
		return IN_FLIGHT.computeIfAbsent(level, k -> new AtomicInteger());
	}

	private static boolean anyGen() {
		return status || features || carvers || structures || surface;
	}

	public static void statusStart(ServerLevel level, ChunkStatus st, Object chunks) {
		seen(HOOK_STATUS);
		maybeSecond();
		if (!anyGen()) return;
		PerfGenTimer t = PerfGenTimer.outer();
		t.genLevel = level;
		if (!status) return;
		STATUS.get(level, st, null).count();
		inFlight(level).incrementAndGet();
		t.push(chunks);
	}

	public static void statusEnd(ServerLevel level, ChunkStatus st, Object chunks, CompletableFuture<?> f) {
		if (!anyGen()) return;
		PerfGenTimer t = PerfGenTimer.outer();
		if (status) {
			long dt = t.pop(chunks);
			if (dt >= 0) {
				long start = t.lastStart;
				PerfGenStat s = STATUS.get(level, st, null);
				s.time(dt, dt);
				AtomicInteger fl = inFlight(level);
				if (f == null || f.isDone()) {
					s.x1.add(dt);
					s.max2(dt);
					fl.decrementAndGet();
				} else {
					f.whenComplete((r, e) -> {
						long w = System.nanoTime() - start;
						s.x1.add(w);
						s.max2(w);
						fl.decrementAndGet();
					});
				}
			}
		}
		if (t.depth() == 0) t.genLevel = null;
	}

	// ── placed features (top level of the features status) ──

	public static void featureStart(PlacedFeature feature, WorldGenLevel level) {
		seen(HOOK_FEATURE);
		if (!features) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = FEATURES.get(level.getLevel(), feature, level);
		s.count();
		t.curFeature = s;
		if (timeThis(s, K_FEATURE)) t.push(feature);
	}

	public static void featureEnd(PlacedFeature feature, boolean placed) {
		if (!features) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = t.curFeature;
		if (s == null) return;
		t.curFeature = null;
		if (placed) s.x1.increment();
		long dt = t.pop(feature);
		if (dt >= 0) s.time(dt, dt);
	}

	// ── carvers ──

	public static void carverStart(ConfiguredWorldCarver<?> carver, CarvingContext ctx) {
		seen(HOOK_CARVER);
		if (!carvers) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = CARVERS.get(t.genLevel, carver, ctx);
		s.count();
		t.curCarver = s;
		if (timeThis(s, K_CARVER)) t.push(carver);
	}

	public static void carverEnd(ConfiguredWorldCarver<?> carver, boolean carved) {
		if (!carvers) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = t.curCarver;
		if (s == null) return;
		t.curCarver = null;
		if (carved) s.x1.increment();
		long dt = t.pop(carver);
		if (dt >= 0) s.time(dt, dt);
	}

	// ── structures: starts (tryGenerateStructure) and placement (StructureStart.placeInChunk) ──

	/** HEAD of tryGenerateStructure, before Creative Worldgen's cancelable HEAD (priority 900 against 1000). */
	public static void startStart(Holder<Structure> structure) {
		seen(HOOK_START);
		if (!structures) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = STARTS.get(t.genLevel, structure.value(), structure);
		s.count();
		t.curStart = s;
		if (timeThis(s, K_STRUCTURE)) t.push(structure);
	}

	/** RETURN of tryGenerateStructure; does not run when a HEAD hook after ours canceled the call. */
	public static void startEnd(Holder<Structure> structure, boolean made) {
		if (!structures) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = t.curStart;
		if (s == null) return;
		t.curStart = null;
		s.x2.increment(); // ran to the end (calls - x2 = canceled)
		if (made) s.x1.increment();
		long dt = t.pop(structure);
		if (dt >= 0) s.time(dt, dt);
	}

	public static void placeStart(Structure structure, WorldGenLevel level) {
		seen(HOOK_PLACE);
		if (!structures) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = PLACES.get(level.getLevel(), structure, level);
		s.count();
		t.curPlace = s;
		if (timeThis(s, K_STRUCTURE)) t.push(s);
	}

	public static void placeEnd() {
		if (!structures) return;
		PerfGenTimer t = PerfGenTimer.outer();
		PerfGenStat s = t.curPlace;
		if (s == null) return;
		t.curPlace = null;
		s.x2.increment();
		long dt = t.pop(s);
		if (dt >= 0) s.time(dt, dt);
	}

	// ── surface building ──

	public static void surfaceStart(Object generator, Object chunk) {
		seen(HOOK_SURFACE);
		if (!surface) return;
		PerfGenTimer.outer().push(chunk);
	}

	public static void surfaceEnd(Object generator, WorldGenLevel region, Object chunk) {
		if (!surface) return;
		long dt = PerfGenTimer.outer().pop(chunk);
		if (dt < 0) return;
		PerfGenStat s = SURFACES.get(region.getLevel(), generator, null);
		s.count();
		s.time(dt, dt);
	}

	// ── biome source lookups (outermost call only) ──

	public static void biomeStart(Object source) {
		seen(HOOK_BIOME);
		if (!biomes) return;
		PerfGenTimer t = PerfGenTimer.outer();
		if (t.biomeEpoch != epoch) {
			t.biomeEpoch = epoch;
			t.biomeDepth = 0;
		}
		if (t.biomeDepth++ != 0) return;
		Class<?> c = source.getClass();
		PerfGenStat s = t.biomeSource == c ? t.biomeStat : null;
		if (s == null) {
			s = BIOMES.get(BIOMES, c, null);
			t.biomeSource = c;
			t.biomeStat = s;
		}
		s.count();
		if (timeThis(s, K_BIOME)) t.push(source);
	}

	public static void biomeEnd(Object source) {
		if (!biomes) return;
		PerfGenTimer t = PerfGenTimer.outer();
		if (t.biomeEpoch != epoch || t.biomeDepth <= 0 || --t.biomeDepth != 0) return;
		long dt = t.pop(source);
		if (dt >= 0 && t.biomeStat != null) t.biomeStat.time(dt, dt);
	}

	// ── queues, sampled once per server tick ──

	private static volatile MinecraftServer server;
	/** (dimension, queue) -> {samples, sum, max}; server thread only. */
	private static final Map<String, long[]> QUEUES = new LinkedHashMap<>();
	private static final String WORKERS = "(worldgen worker pool)";

	/** From PerfT2.tickEnded (server thread). */
	public static void tick() {
		if (!queues) return;
		MinecraftServer s = server;
		if (s == null) return;
		for (ServerLevel level : s.getAllLevels()) {
			String d = dim(level);
			AtomicInteger fl = IN_FLIGHT.get(level);
			sample(d, "chunk statuses in flight", fl == null ? 0 : Math.max(0, fl.get()));
			sample(d, "main-thread chunk tasks", level.getChunkSource().getPendingTasksCount());
			sample(d, "light tasks", PerfLight.queued(level.getChunkSource().getLightEngine()));
		}
		ExecutorService ex = Util.backgroundExecutor();
		if (ex instanceof ForkJoinPool p) sample(WORKERS, "queued worker tasks", p.getQueuedSubmissionCount() + p.getQueuedTaskCount());
	}

	private static void sample(String dim, String queue, long v) {
		long[] a = QUEUES.computeIfAbsent(dim + '\u0001' + queue, k -> new long[3]);
		a[0]++;
		a[1] += v;
		if (v > a[2]) a[2] = v;
	}

	// ── once a second ──

	private static final ReentrantLock FLUSH = new ReentrantLock();
	private static MinecraftServer lastServer;

	/** From PerfT2.second on the server thread. */
	public static void second(MinecraftServer s) {
		if (s != lastServer) {
			lastServer = s;
			clear();
		}
		server = s;
		if (s != null) PerfLight.levels(s);
		flushQueues();
		flush();
	}

	/** While no server tick flushes (world creation, a stalled tick): from a chunk status hook, at most every 2 s. */
	private static void maybeSecond() {
		long now = System.currentTimeMillis();
		if (now - lastSecondMillis < 2000L) return;
		if (!FLUSH.tryLock()) return;
		try {
			if (now - lastSecondMillis < 2000L) return;
			flush();
		} finally {
			FLUSH.unlock();
		}
	}

	private static void clear() {
		STATUS.clear();
		FEATURES.clear();
		CARVERS.clear();
		STARTS.clear();
		PLACES.clear();
		SURFACES.clear();
		BIOMES.clear();
		IN_FLIGHT.clear();
		QUEUES.clear();
		PerfLight.clear();
		PerfDensity.clear();
		epoch++;
	}

	private static void flushQueues() {
		if (QUEUES.isEmpty()) return;
		for (Map.Entry<String, long[]> en : QUEUES.entrySet()) {
			long[] a = en.getValue();
			if (a[0] == 0) continue;
			ChunkQueueStats e = new ChunkQueueStats();
			if (e.isEnabled()) {
				String[] k = en.getKey().split("\u0001", 2);
				e.dimension = k[0];
				e.queue = k[1];
				e.samples = a[0];
				e.sum = a[1];
				e.max = a[2];
				e.commit();
			}
			a[0] = a[1] = a[2] = 0;
		}
	}

	/** Writes every table and sets the strides; any thread, one at a time. */
	static void flush() {
		FLUSH.lock();
		try {
			lastSecondMillis = System.currentTimeMillis();
			refresh();
			long[] calls = new long[MASKS.length];
			STATUS.flush((s, t) -> {
				ChunkStatusStats e = new ChunkStatusStats();
				if (!e.isEnabled()) return;
				e.dimension = s.a;
				e.status = s.b;
				e.thread = s.c;
				e.chunks = t.calls;
				e.time = t.nanos;
				e.wall = t.x1;
				e.longest = t.longest;
				e.longestWall = t.longest2;
				e.commit();
			});
			FEATURES.flush((s, t) -> {
				calls[K_FEATURE] += t.calls;
				FeatureStats e = new FeatureStats();
				if (!e.isEnabled()) return;
				e.dimension = s.a;
				e.feature = s.b;
				e.calls = t.calls;
				e.timed = t.timed;
				e.time = t.scaled(t.nanos);
				e.longest = t.longest;
				e.placed = t.x1;
				e.commit();
			});
			CARVERS.flush((s, t) -> {
				calls[K_CARVER] += t.calls;
				CarverStats e = new CarverStats();
				if (!e.isEnabled()) return;
				e.dimension = s.a;
				e.carver = s.b;
				e.calls = t.calls;
				e.timed = t.timed;
				e.time = t.scaled(t.nanos);
				e.longest = t.longest;
				e.carved = t.x1;
				e.commit();
			});
			PerfGenStat.Table.Sink structure = (s, t) -> {
				calls[K_STRUCTURE] += t.calls;
				StructureStats e = new StructureStats();
				if (!e.isEnabled()) return;
				e.dimension = s.a;
				e.structure = s.b;
				e.phase = s.c;
				e.calls = t.calls;
				e.timed = t.timed;
				// scaled to the calls that ran to the end: a canceled start took no time of its own
				e.time = PerfGenStat.scale(t.nanos, t.x2, t.timed);
				e.longest = t.longest;
				e.made = "start".equals(s.c) ? t.x1 : 0;
				e.canceled = Math.max(0, t.calls - t.x2);
				e.commit();
			};
			STARTS.flush(structure);
			PLACES.flush(structure);
			SURFACES.flush((s, t) -> {
				SurfaceStats e = new SurfaceStats();
				if (!e.isEnabled()) return;
				e.dimension = s.a;
				e.settings = s.b;
				e.chunks = t.calls;
				e.time = t.nanos;
				e.longest = t.longest;
				e.commit();
			});
			BIOMES.flush((s, t) -> {
				calls[K_BIOME] += t.calls;
				BiomeLookupStats e = new BiomeLookupStats();
				if (!e.isEnabled()) return;
				e.source = s.a;
				e.calls = t.calls;
				e.timed = t.timed;
				e.time = t.scaled(t.nanos);
				e.longest = t.longest;
				e.commit();
			});
			PerfLight.flush();
			calls[K_NOISE] = PerfDensity.flushParts();
			calls[K_DENSITY] = PerfDensity.flushFunctions();
			strides(calls, PerfT2.TIMER_PAIR_NANOS);
		} finally {
			FLUSH.unlock();
		}
	}
}
