// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.ChunkBuildStats;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.ClientFrame;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.ClientHooks;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.ClientListenerStats;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.ClientTickStats;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.RenderStageStats;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.RendererSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfFrameEvents.RendererStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.PerfLevel;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import jdk.jfr.Recording;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * Client frame timing of row T4 (feature_writeup/perf.md 3.11). Render thread only, except the chunk build totals.
 *
 * Stages come from the vanilla profiler sections: the client mixins pass every ProfilerFiller push / popPush / pop
 * inside Minecraft.runTick, Minecraft.tick, GameRenderer.render, GameRenderer.renderLevel and LevelRenderer.renderLevel
 * here, plus a few measured parts around single calls (buffer swap, frame limiter, screen, loading overlay, each chunk
 * layer). One stack of sections: every clock read gives the time since the last one to the section on top, so each
 * section's time is its self time and the sections of a frame add up to the frame. A hooked method starts a context
 * (a base entry its sections cannot pop) and its end pops down to that base, so a section left open by a canceled or
 * thrown call ends with its method. Rendering mods that replace a method body (Rubidium's renderChunkLayer and
 * setupRender) keep the calls into it, so the sections around them still apply; the mixins run at priority 1500, after
 * the others, and {@link PerfMixinScan} names the other mixins on every hooked method.
 *
 * Renderers: per entity and block entity type, render calls that completed, with a timing stride (at most
 * {@link #BUDGET_NANOS} of clock reads per kind and frame, set once a second as in PerfT2), every call at the deep level.
 * With no recording every hook reads one static boolean.
 */
public final class PerfFrames {
	private PerfFrames() {}

	public static final long SLOW_FRAME_NANOS = 50_000_000L, SLOW_RENDER_NANOS = 1_000_000L;
	/** Clock reads per renderer kind and frame (render thread). */
	public static final long BUDGET_NANOS = 40_000L;

	// ── switches (render thread; listeners is read by the listener wrappers on any thread) ──
	static boolean on, frameEvents, stageStats, rendererStats, tickStats, buildStats, hookEvents, deepRenderers;
	public static volatile boolean listeners, deepListeners, builds;
	private static boolean framing;
	private static Thread renderThread;
	private static int offFrames;

	private static final EventType FRAME = type(ClientFrame.class), STAGES = type(RenderStageStats.class),
			RENDERERS = type(RendererStats.class), TICKS = type(ClientTickStats.class), LISTENERS = type(ClientListenerStats.class),
			BUILDS = type(ChunkBuildStats.class), HOOKS = type(ClientHooks.class), SLOW = type(RendererSlow.class),
			LISTENER_SLOW = type(PerfTickEvents.ListenerSlow.class);

	private static EventType type(Class<? extends Event> c) {
		try {
			return EventType.getEventType(c);
		} catch (Throwable t) {
			return null; // no JFR: every switch stays off
		}
	}

	private static boolean en(EventType t) {
		return t != null && t.isEnabled();
	}

	/** Reads which events a running recording enables (each frame while off, every 32 frames; once a second while on). */
	static void refresh() {
		frameEvents = en(FRAME);
		stageStats = en(STAGES);
		rendererStats = en(RENDERERS) || en(SLOW);
		tickStats = en(TICKS);
		hookEvents = en(HOOKS);
		deepRenderers = en(SLOW);
		buildStats = en(BUILDS);
		builds = buildStats;
		deepListeners = en(LISTENER_SLOW);
		listeners = en(LISTENERS) || deepListeners;
		on = frameEvents || stageStats || rendererStats || tickStats || hookEvents || listeners || buildStats;
	}

	public static Thread renderThread() {
		return renderThread;
	}

	// ── hooks seen ──

	public static final int H_FRAME = 1, H_FRAME_SECTIONS = 2, H_SWAP = 4, H_FPS_LIMIT = 8, H_TICK = 16, H_TICK_SECTIONS = 32,
			H_GAME = 64, H_GAME_SECTIONS = 128, H_SCREEN = 256, H_OVERLAY = 512, H_WORLD = 1024, H_WORLD_SECTIONS = 2048,
			H_LEVEL = 4096, H_LEVEL_SECTIONS = 8192, H_LAYERS = 16384, H_ENTITY = 32768, H_BLOCK_ENTITY = 65536,
			H_BUILDS = 131072, H_LISTENERS = 262144;
	private static final String[] HOOK_NAMES = {"client: frame (Minecraft.runTick)", "client: frame sections",
			"client: buffer swap", "client: frame limiter (only with a frame rate limit)", "client: client tick",
			"client: client tick sections", "client: game render", "client: game render sections",
			"client: screen (only with a screen open)", "client: loading overlay (only while one shows)",
			"client: world render (GameRenderer.renderLevel)", "client: world render sections",
			"client: level render (LevelRenderer.renderLevel)", "client: level render sections", "client: chunk layers",
			"client: entity renderers", "client: block entity renderers", "client: chunk builds (Rubidium only)",
			"client: event listeners on the render thread"};
	private static volatile int hooksSeen;

	public static void seen(int hook) {
		if ((hooksSeen & hook) == 0) hooksSeen |= hook;
	}

	public static List<String> hooksNotRun() {
		List<String> out = new ArrayList<>();
		for (int i = 0; i < HOOK_NAMES.length; i++) if ((hooksSeen & (1 << i)) == 0) out.add(HOOK_NAMES[i]);
		return out;
	}

	// ── sections ──

	public static final int C_FRAME = 0, C_TICK = 1, C_GAME = 2, C_WORLD = 3, C_LEVEL = 4;
	static final String[] CONTEXTS = {"frame", "client tick", "game render", "world render", "level render"};
	static final int G_TICK = 0, G_TASKS = 1, G_LAYERS = 2, G_SETUP = 3, G_ENTITIES = 4, G_BLOCK_ENTITIES = 5, G_PARTICLES = 6,
			G_SKY = 7, G_LIGHT = 8, G_GUI = 9, G_SWAP = 10, G_FPS = 11, G_OTHER = 12;
	static final String[] GROUPS = {"client tick", "tasks", "chunk layers", "chunk setup", "entities", "block entities",
			"particles", "sky and weather", "lighting", "GUI", "swap", "frame limiter", "other"};
	/** Measured parts around single calls (not profiler sections). */
	public static final String SWAP = "buffer swap", FPS_LIMIT = "frame limiter", SCREEN = "screen", OVERLAY = "loading overlay";
	static final String BASE = "(outside sections)";

	static final class Section {
		final int ctx, group;
		final String name;
		long calls, nanos, longest, frames;
		long frameNanos;
		boolean listed, inFrame;

		Section(int ctx, String name) {
			this.ctx = ctx;
			this.name = name;
			this.group = group(ctx, name);
		}
	}

	static int group(int ctx, String n) {
		switch (ctx) {
			case C_TICK:
				return G_TICK;
			case C_FRAME:
				if (n.equals("scheduledExecutables")) return G_TASKS;
				if (n.equals(SWAP)) return G_SWAP;
				if (n.equals(FPS_LIMIT)) return G_FPS;
				if (n.equals("toasts") || n.equals("fpsPie")) return G_GUI;
				return G_OTHER;
			case C_GAME:
				if (n.equals("gui") || n.equals(SCREEN) || n.equals(OVERLAY)) return G_GUI;
				return G_OTHER;
			case C_LEVEL:
				if (n.startsWith("layer ") || n.equals("terrain") || n.equals("translucent") || n.equals("string")) return G_LAYERS;
				if (n.equals("culling") || n.equals("captureFrustum") || n.equals("terrain_setup") || n.equals("compilechunks")) return G_SETUP;
				if (n.equals("entities")) return G_ENTITIES;
				if (n.equals("blockentities")) return G_BLOCK_ENTITIES;
				if (n.equals("particles")) return G_PARTICLES;
				if (n.equals("sky") || n.equals("fog") || n.equals("clouds") || n.equals("weather")) return G_SKY;
				if (n.startsWith("light_update")) return G_LIGHT;
				return G_OTHER;
			default:
				return G_OTHER;
		}
	}

	@SuppressWarnings("unchecked")
	private static final HashMap<String, Section>[] BY_CTX = new HashMap[CONTEXTS.length];
	static {
		for (int i = 0; i < BY_CTX.length; i++) BY_CTX[i] = new HashMap<>();
	}
	private static final List<Section> SECOND = new ArrayList<>();
	private static final List<Section> FRAME_TOUCHED = new ArrayList<>();

	private static Section[] stack = new Section[64];
	private static boolean[] base = new boolean[64];
	private static long[] entrySelf = new long[64];
	private static int depth;
	private static long last;

	static Section section(int ctx, String name) {
		HashMap<String, Section> m = BY_CTX[ctx];
		Section s = m.get(name);
		if (s == null) {
			s = new Section(ctx, name);
			m.put(name, s);
		}
		return s;
	}

	/** The time since the last clock read goes to the section on top. */
	private static long charge() {
		long now = System.nanoTime();
		if (depth > 0) {
			long dt = now - last;
			Section s = stack[depth - 1];
			s.frameNanos += dt;
			entrySelf[depth - 1] += dt;
			if (!s.inFrame) {
				s.inFrame = true;
				FRAME_TOUCHED.add(s);
			}
		}
		last = now;
		return now;
	}

	private static void enter(Section s, boolean isBase) {
		if (depth == stack.length) {
			if (depth >= 1024) return; // runaway: the frame end clears it
			stack = java.util.Arrays.copyOf(stack, depth * 2);
			base = java.util.Arrays.copyOf(base, depth * 2);
			entrySelf = java.util.Arrays.copyOf(entrySelf, depth * 2);
		}
		stack[depth] = s;
		base[depth] = isBase;
		entrySelf[depth++] = 0;
		s.calls++;
		if (!s.listed) {
			s.listed = true;
			SECOND.add(s);
		}
	}

	private static void leave() {
		int d = --depth;
		Section s = stack[d];
		if (entrySelf[d] > s.longest) s.longest = entrySelf[d];
		stack[d] = null;
	}

	private static boolean mine() {
		return framing && Thread.currentThread() == renderThread;
	}

	private static int ctxNow() {
		return depth == 0 ? C_FRAME : stack[depth - 1].ctx;
	}

	/** ProfilerFiller.push(name) inside a hooked method. */
	public static void push(String name, int hook) {
		seen(hook);
		if (!mine() || name == null) return;
		charge();
		enter(section(ctxNow(), name), false);
	}

	/** ProfilerFiller.popPush(name): replaces the open section; at a context's base it opens one. */
	public static void popPush(String name, int hook) {
		seen(hook);
		if (!mine() || name == null) return;
		charge();
		int ctx = ctxNow();
		if (depth > 0 && !base[depth - 1]) leave();
		enter(section(ctx, name), false);
	}

	/** ProfilerFiller.pop(): closes the open section (never a context's base). */
	public static void pop(int hook) {
		seen(hook);
		if (!mine()) return;
		charge();
		if (depth > 0 && !base[depth - 1]) leave();
	}

	/** A measured part around one call (swap, frame limiter, screen, overlay, a chunk layer). */
	public static void partStart(String name, int hook) {
		push(name, hook);
	}

	/** Its end: closes the part when it is on top, else leaves the stack alone (the call's start never ran). */
	public static void partEnd(String name) {
		if (!mine() || depth == 0) return;
		Section top = stack[depth - 1];
		if (base[depth - 1] || !top.name.equals(name)) return;
		charge();
		leave();
	}

	/** The end of a chunk layer part (its name is "layer " + the render type). */
	public static void layerEnd() {
		if (!mine() || depth == 0) return;
		if (base[depth - 1] || !stack[depth - 1].name.startsWith("layer ")) return;
		charge();
		leave();
	}

	private static int frameTicks, frameLevels, mostTicks;
	private static long tickStart, tickCount, tickNanos, tickLongest;

	public static void contextStart(int ctx, int hook) {
		seen(hook);
		if (!mine()) return;
		long now = charge();
		enter(section(ctx, BASE), true);
		if (ctx == C_TICK) {
			frameTicks++;
			tickStart = now;
		} else if (ctx == C_LEVEL) {
			frameLevels++;
		}
	}

	public static void contextEnd(int ctx) {
		if (!mine()) return;
		int d = depth - 1;
		while (d >= 0 && !(base[d] && stack[d].ctx == ctx)) d--;
		if (d < 0) return; // its start never ran
		long now = charge();
		while (depth > d) leave();
		if (ctx == C_TICK && tickStart != 0) {
			long dt = now - tickStart;
			tickStart = 0;
			tickCount++;
			tickNanos += dt;
			if (dt > tickLongest) tickLongest = dt;
		}
	}

	// ── frames ──

	private static long frameStart, lastFrameStart, frames, levelFrames, framesThisSecond, secondStart, lastHooks;
	private static ClientFrame frameEvent;
	/** Set by the client side: whether a level is loaded (frames in a level count for the not-run check). */
	public static volatile java.util.function.BooleanSupplier inLevel = () -> false;

	public static void frameStart() {
		seen(H_FRAME);
		if (renderThread == null) renderThread = Thread.currentThread();
		if (!on) {
			framing = false;
			if ((++offFrames & 31) == 0) refresh();
			if (!on) return;
		}
		if (Thread.currentThread() != renderThread) return;
		framing = true;
		depth = 0;
		long now = System.nanoTime();
		last = now;
		lastFrameStart = frameStart;
		frameStart = now;
		if (secondStart == 0) secondStart = now;
		frameTicks = frameLevels = 0;
		enter(section(C_FRAME, BASE), true);
		if (frameEvents) {
			frameEvent = new ClientFrame();
			frameEvent.begin();
		}
	}

	public static void frameEnd() {
		if (!mine()) return;
		long now = charge();
		while (depth > 0) leave();
		framing = false;
		frames++;
		framesThisSecond++;
		if (inLevel.getAsBoolean()) levelFrames++;
		if (frameTicks > mostTicks) mostTicks = frameTicks;
		long frame = now - frameStart;
		long[] g = new long[GROUPS.length];
		long level = 0, ticks = 0;
		for (Section s : FRAME_TOUCHED) {
			g[s.group] += s.frameNanos;
			if (s.ctx == C_WORLD || s.ctx == C_LEVEL) level += s.frameNanos;
			if (s.ctx == C_TICK) ticks += s.frameNanos;
			s.nanos += s.frameNanos;
			s.frames++;
		}
		ClientFrame e = frameEvent;
		frameEvent = null;
		if (e != null) {
			e.end();
			e.interval = lastFrameStart == 0 ? 0 : frameStart - lastFrameStart;
			e.frame = frame;
			e.swap = g[G_SWAP];
			e.fpsWait = g[G_FPS];
			e.cpu = frame - e.swap - e.fpsWait;
			e.ticks = frameTicks;
			e.tickTime = ticks;
			e.tasks = g[G_TASKS];
			e.levelRenders = frameLevels;
			e.level = level;
			e.chunkLayers = g[G_LAYERS];
			e.chunkSetup = g[G_SETUP];
			e.entities = g[G_ENTITIES];
			e.blockEntities = g[G_BLOCK_ENTITIES];
			e.particles = g[G_PARTICLES];
			e.skyWeather = g[G_SKY];
			e.lighting = g[G_LIGHT];
			e.gui = g[G_GUI];
			e.other = g[G_OTHER];
			if (frame >= SLOW_FRAME_NANOS) e.sections = topSections(8);
			e.commit();
		}
		for (Section s : FRAME_TOUCHED) {
			s.frameNanos = 0;
			s.inFrame = false;
		}
		FRAME_TOUCHED.clear();
		if (now - secondStart >= 1_000_000_000L) second(now);
	}

	static String topSections(int n) {
		List<Section> l = new ArrayList<>(FRAME_TOUCHED);
		l.sort((a, b) -> Long.compare(b.frameNanos, a.frameNanos));
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < Math.min(n, l.size()); i++) {
			Section s = l.get(i);
			if (s.frameNanos < 100_000L) break; // under 0.1 ms: not worth listing
			if (sb.length() > 0) sb.append("; ");
			sb.append(CONTEXTS[s.ctx]).append('/').append(s.name).append(' ').append(String.format("%.1f", s.frameNanos / 1e6));
		}
		return sb.toString();
	}

	// ── renderers ──

	public static final int K_ENTITY = 0, K_BLOCK_ENTITY = 1, K_LISTENER = 2;
	private static final String[] KINDS = {"entity", "block entity", "listener"};
	static final int[] MASKS = new int[3];
	private static final int[] COUNTERS = new int[3];
	private static final long[] CALLS = new long[3];
	private static final Object[] PENDING = new Object[2];
	private static final long[] PENDING_START = new long[2];
	/** Renderer class name for (instance, dispatcher); set by the client side. */
	public static volatile BiFunction<Object, Object, String> rendererNamer = (i, d) -> "?";
	public static long deepTimers;

	static final class RStat {
		final String kind, type, mod;
		String renderer;
		long calls, timed, nanos, longest;
		boolean listed;

		RStat(String kind, String type, String mod) {
			this.kind = kind;
			this.type = type;
			this.mod = mod;
		}
	}

	@SuppressWarnings("unchecked")
	private static final IdentityHashMap<Object, RStat>[] RSTATS = new IdentityHashMap[] {new IdentityHashMap<>(), new IdentityHashMap<>()};
	private static final List<RStat> RACTIVE = new ArrayList<>();

	/** True for the call that gets timed: the deep level, or one in the kind's stride. */
	static boolean timeThis(int kind, boolean all) {
		CALLS[kind]++;
		return all || (++COUNTERS[kind] & MASKS[kind]) == 0;
	}

	public static void rendererStart(int kind, Object instance) {
		seen(kind == K_ENTITY ? H_ENTITY : H_BLOCK_ENTITY);
		if (!rendererStats || !mine()) return;
		if (timeThis(kind, deepRenderers)) {
			PENDING[kind] = instance;
			PENDING_START[kind] = System.nanoTime();
		} else {
			PENDING[kind] = null;
		}
	}

	/** A render call that completed: counted; timed when its start was. */
	public static void rendererEnd(int kind, Object type, Object instance, Object dispatcher) {
		if (!rendererStats || !mine() || type == null) return;
		RStat s = RSTATS[kind].get(type);
		if (s == null) {
			ResourceLocation id = kind == K_ENTITY ? Registry.ENTITY_TYPE.getKey((EntityType<?>) type)
					: Registry.BLOCK_ENTITY_TYPE.getKey((BlockEntityType<?>) type);
			s = new RStat(KINDS[kind], id == null ? type.getClass().getName() : id.toString(), id == null ? "?" : id.getNamespace());
			s.renderer = name(instance, dispatcher);
			RSTATS[kind].put(type, s);
		}
		if (!s.listed) {
			s.listed = true;
			RACTIVE.add(s);
		}
		s.calls++;
		if (PENDING[kind] != instance || instance == null) return;
		PENDING[kind] = null;
		long dt = System.nanoTime() - PENDING_START[kind];
		s.timed++;
		s.nanos += dt;
		if (dt > s.longest) s.longest = dt;
		if (deepRenderers) {
			deepTimers++;
			if (dt >= SLOW_RENDER_NANOS) {
				RendererSlow e = new RendererSlow();
				if (e.isEnabled()) {
					e.kind = s.kind;
					e.id = s.type;
					e.renderer = s.renderer;
					BlockPos p = instance instanceof BlockEntity be ? be.getBlockPos() : instance instanceof Entity en ? en.blockPosition() : null;
					if (p != null) {
						e.x = p.getX();
						e.y = p.getY();
						e.z = p.getZ();
					}
					e.callTime = dt;
					e.commit();
				}
			}
		}
	}

	private static String name(Object instance, Object dispatcher) {
		try {
			String n = rendererNamer.apply(instance, dispatcher);
			return n == null ? "?" : n;
		} catch (Throwable t) {
			return "?";
		}
	}

	// ── client event listeners (PerfListeners.Timed, render thread) ──

	/** Whether this listener call on the render thread gets timed. */
	static boolean timeListener() {
		return timeThis(K_LISTENER, deepListeners);
	}

	// ── chunk builds (builder threads) ──

	private static final ThreadLocal<long[]> BUILD_START = ThreadLocal.withInitial(() -> new long[1]);
	private static final LongAdder BUILD_COUNT = new LongAdder(), BUILD_NANOS = new LongAdder();
	private static final AtomicLong BUILD_LONGEST = new AtomicLong();
	private static final Set<Thread> BUILD_THREADS = ConcurrentHashMap.newKeySet();

	public static void buildStart() {
		seen(H_BUILDS);
		if (!builds) return;
		BUILD_START.get()[0] = System.nanoTime();
	}

	public static void buildEnd() {
		if (!builds) return;
		long[] a = BUILD_START.get();
		if (a[0] == 0) return;
		long dt = System.nanoTime() - a[0];
		a[0] = 0;
		BUILD_COUNT.increment();
		BUILD_NANOS.add(dt);
		BUILD_LONGEST.accumulateAndGet(dt, Math::max);
		BUILD_THREADS.add(Thread.currentThread());
	}

	// ── once a second (render thread, at a frame end) ──

	/** Client conditions for ClientHooks (render distance, frame rate limit, ...); set by the client side. */
	public static volatile Consumer<ClientHooks> conditions = e -> {};
	private static boolean deepOpen, recordingSeen;
	private static long deepFrameNanos, deepStart;
	private static PerfLevel deepEvent;

	static void second(long now) {
		long secs = now - secondStart;
		secondStart = now;
		long nFrames = framesThisSecond;
		framesThisSecond = 0;
		if (stageStats) {
			for (Section s : SECOND) {
				if (s.calls == 0 && s.nanos == 0 && s.longest == 0) continue;
				RenderStageStats e = new RenderStageStats();
				e.context = CONTEXTS[s.ctx];
				e.stage = s.name;
				e.group = GROUPS[s.group];
				e.calls = s.calls;
				e.time = s.nanos;
				e.longest = s.longest;
				e.frames = s.frames;
				e.commit();
			}
		}
		for (Section s : SECOND) {
			s.calls = s.nanos = s.longest = s.frames = 0;
			s.listed = false;
		}
		SECOND.clear();
		if (rendererStats && en(RENDERERS)) {
			for (RStat s : RACTIVE) {
				RendererStats e = new RendererStats();
				e.kind = s.kind;
				e.id = s.type;
				e.mod = s.mod;
				e.renderer = s.renderer;
				e.calls = s.calls;
				e.timed = s.timed;
				e.time = s.timed == 0 ? 0 : s.timed == s.calls ? s.nanos : (long) ((double) s.nanos * s.calls / s.timed);
				e.longest = s.longest;
				e.commit();
			}
		}
		for (RStat s : RACTIVE) {
			s.calls = s.timed = s.nanos = s.longest = 0;
			s.listed = false;
		}
		RACTIVE.clear();
		if (tickStats && (tickCount > 0 || nFrames > 0)) {
			ClientTickStats e = new ClientTickStats();
			e.ticks = tickCount;
			e.time = tickNanos;
			e.longest = tickLongest;
			e.frames = nFrames;
			e.mostPerFrame = mostTicks;
			e.commit();
		}
		tickCount = tickNanos = tickLongest = 0;
		mostTicks = 0;
		PerfListeners.flushClient();
		long n = BUILD_COUNT.sumThenReset();
		long t = BUILD_NANOS.sumThenReset();
		long lg = BUILD_LONGEST.getAndSet(0);
		int threads = BUILD_THREADS.size();
		BUILD_THREADS.clear();
		if (buildStats && n > 0) {
			ChunkBuildStats e = new ChunkBuildStats();
			e.builder = "rubidium";
			e.builds = n;
			e.time = t;
			e.longest = lg;
			e.threads = threads;
			e.commit();
		}
		boolean wasOn = on;
		refresh();
		strides(nFrames);
		if (listeners) {
			seen(H_LISTENERS);
			PerfListeners.scan();
		}
		long wall = System.currentTimeMillis();
		if (on && hookEvents && (!recordingSeen || wall - lastHooks >= 60_000L)) {
			lastHooks = wall;
			writeHooks();
		}
		recordingSeen = wasOn && on;
		deepMarks(secs);
	}

	static void strides(long nFrames) {
		long f = Math.max(1, nFrames);
		double allowed = Math.max(1, BUDGET_NANOS / PerfT2.TIMER_PAIR_NANOS);
		for (int k = 0; k < MASKS.length; k++) {
			double perFrame = CALLS[k] / (double) f;
			CALLS[k] = 0;
			int stride = 1;
			while (stride < 1024 && perFrame / stride > allowed) stride <<= 1;
			MASKS[k] = stride - 1;
		}
	}

	static String strideText() {
		StringBuilder sb = new StringBuilder();
		for (int k = 0; k < MASKS.length; k++) {
			if (sb.length() > 0) sb.append(", ");
			sb.append(KINDS[k]).append(k == K_LISTENER ? "s" : " renderers").append(" 1/").append(MASKS[k] + 1);
		}
		return sb.toString();
	}

	private static void writeHooks() {
		ClientHooks e = new ClientHooks();
		if (!e.isEnabled()) return;
		e.frames = frames;
		e.levelFrames = levelFrames;
		e.notRun = String.join("; ", hooksNotRun());
		e.others = PerfMixinScan.text();
		e.timerPairNanos = PerfT2.TIMER_PAIR_NANOS;
		e.strides = strideText();
		Thread st = PerfEvents.serverThread();
		e.integratedServer = st != null && st.isAlive();
		try {
			conditions.accept(e);
		} catch (Throwable t) {
			// conditions are best effort
		}
		e.commit();
	}

	/**
	 * Deep window marks when no integrated server writes them (a client on a remote server): PerfLevel deep-start and
	 * deep, with the cost estimate over frame time.
	 */
	private static void deepMarks(long secs) {
		Thread st = PerfEvents.serverThread();
		boolean server = st != null && st.isAlive();
		boolean deep = deepRenderers || deepListeners;
		if (deepOpen) deepFrameNanos += secs;
		if (deep && !deepOpen) {
			deepOpen = true;
			deepTimers = 0;
			deepFrameNanos = 0;
			deepStart = System.currentTimeMillis();
			if (!server) {
				deepEvent = new PerfLevel();
				deepEvent.begin();
				PerfLevel mark = new PerfLevel();
				mark.level = "deep-start";
				Recording r = PerfT2.find(PerfT2.DEEP_RECORDING);
				Instant start = r == null ? null : r.getStartTime();
				Duration d = r == null ? null : r.getDuration();
				mark.until = start != null && d != null ? start.plus(d).toEpochMilli() : 0;
				mark.commit();
			}
		} else if (!deep && deepOpen) {
			deepOpen = false;
			PerfLevel e = deepEvent;
			deepEvent = null;
			if (e != null) {
				e.end();
				e.level = "deep";
				e.until = System.currentTimeMillis();
				e.deepCostPct = deepCostPct();
				e.commit();
			}
		}
	}

	/** Client deep timer pairs times the clock pair cost, over the frame time of the window. */
	public static double deepCostPct() {
		return deepFrameNanos <= 0 ? 0 : 100.0 * deepTimers * PerfT2.TIMER_PAIR_NANOS / deepFrameNanos;
	}

	public static long frames() {
		return frames;
	}

	/** For the headless test. */
	static void resetForTest() {
		for (HashMap<String, Section> m : BY_CTX) m.clear();
		SECOND.clear();
		FRAME_TOUCHED.clear();
		depth = 0;
		frames = levelFrames = framesThisSecond = 0;
		secondStart = frameStart = lastFrameStart = 0;
		RSTATS[0].clear();
		RSTATS[1].clear();
		RACTIVE.clear();
		renderThread = null;
		framing = false;
		on = false;
		java.util.Arrays.fill(MASKS, 0);
	}

	/** Test access: the section totals of this second, "ctx/name" -> {calls, nanos}. */
	static Map<String, long[]> sectionTotals() {
		Map<String, long[]> out = new HashMap<>();
		for (Section s : SECOND) out.put(CONTEXTS[s.ctx] + "/" + s.name, new long[] {s.calls, s.nanos, s.frames});
		return out;
	}
}
