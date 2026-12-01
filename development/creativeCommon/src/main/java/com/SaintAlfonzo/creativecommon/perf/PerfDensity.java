// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.DensityFunctionStats;
import com.SaintAlfonzo.creativecommon.perf.PerfGenEvents.NoiseRouterStats;
import jdk.jfr.EventType;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Deep noise detail of row T3 (perf.md 3.10).
 *
 * Router parts (any time a deep window is open): method hooks on NoiseChunk.fillSlice (the cell corners: every
 * interpolated density function), NoiseChunk.getInterpolatedState (one block: final density with the aquifer and ore
 * veins inside), the noise aquifer, the ore vein filler and the Beardifier (structure terrain shaping). They nest, so
 * they share the per-thread noise stack of {@link PerfGenTimer} and report self times; a call inside a timed one is
 * always timed.
 *
 * Named density functions (the spike, done first): a named function is a registry reference
 * ({@code DensityFunctions.HolderHolder} over a {@code Holder.Reference}) in the noise settings. {@code RandomState}
 * wires the router once per level when the level loads ({@code NoiseRouter.mapAll} in its constructor), and
 * {@code HolderHolder.mapAll} replaces every reference with a direct holder there, so the names are gone from every
 * router a chunk sees afterwards. Timing them therefore means wrapping them while RandomState is built: a launch switch,
 * {@code -Dcreativecommon.perf.densityFunctions=true} (or a running recording that already enables
 * DensityFunctionStats when the world loads). The wrapper {@link Timed} sits outside each named function; with the deep
 * level off it costs one flag read per call. Without the switch no function is wrapped and the report says so.
 */
public final class PerfDensity {
	private PerfDensity() {}

	public static final int PART_SLICE = 0, PART_STATE = 1, PART_AQUIFER = 2, PART_ORE = 3, PART_BEARD = 4;
	private static final String[] PART_NAMES = {"cell corners (NoiseChunk.fillSlice: interpolated density functions)",
			"block states (final density per block, aquifer and ore veins inside)", "aquifer (NoiseBasedAquifer)",
			"ore veins (OreVeinifier)", "structure terrain shaping (Beardifier)"};
	private static final int[] PART_HOOKS = {PerfGen.HOOK_NOISE_SLICE, PerfGen.HOOK_NOISE_STATE, PerfGen.HOOK_AQUIFER,
			PerfGen.HOOK_ORE, PerfGen.HOOK_BEARD};
	private static final PerfGenStat[] PARTS = new PerfGenStat[PART_NAMES.length];
	static {
		for (int i = 0; i < PARTS.length; i++) PARTS[i] = new PerfGenStat(PART_NAMES[i], "", "");
	}

	/** Named functions by name: compute and fillArray stats, shared by every NoiseChunk copy of the wrapper. */
	private static final ConcurrentHashMap<String, PerfGenStat[]> FUNCTIONS = new ConcurrentHashMap<>();
	/** Named functions wrapped since start (0 = the launch switch was off when the levels loaded). */
	public static volatile int wrapped;

	// ── router parts ──

	public static void partStart(int part) {
		PerfGen.seen(PART_HOOKS[part]);
		if (!PerfGen.deepNoise) return;
		PerfGenStat s = PARTS[part];
		s.count();
		PerfGenTimer t = PerfGenTimer.noise();
		if (t.depth() != 0 || PerfGen.timeThis(s, PerfGen.K_NOISE)) t.push(s);
	}

	public static void partEnd(int part) {
		if (!PerfGen.deepNoise) return;
		PerfGenTimer t = PerfGenTimer.noise();
		PerfGenStat s = PARTS[part];
		long dt = t.pop(s);
		if (dt >= 0) s.time(dt, t.lastSelf);
	}

	/** Writes NoiseRouterStats; returns this second's calls (strides). */
	static long flushParts() {
		long calls = 0;
		for (PerfGenStat s : PARTS) {
			PerfGenStat.Taken t = s.take();
			calls += t.calls;
			if (t.calls == 0) continue;
			NoiseRouterStats e = new NoiseRouterStats();
			if (!e.isEnabled()) continue;
			e.part = s.a;
			e.calls = t.calls;
			e.timed = t.timed;
			e.time = t.scaled(t.nanos);
			e.self = t.scaled(t.self);
			e.longest = t.longest;
			e.commit();
		}
		return calls;
	}

	static long flushFunctions() {
		long calls = 0;
		for (PerfGenStat[] pair : FUNCTIONS.values()) {
			for (int i = 0; i < 2; i++) {
				PerfGenStat s = pair[i];
				PerfGenStat.Taken t = s.take();
				calls += t.calls;
				if (t.calls == 0) continue;
				DensityFunctionStats e = new DensityFunctionStats();
				if (!e.isEnabled()) continue;
				e.function = s.a;
				e.kind = s.b;
				e.calls = t.calls;
				e.timed = t.timed;
				e.time = t.scaled(t.nanos);
				e.self = t.scaled(t.self);
				e.longest = t.longest;
				e.values = t.x1;
				e.commit();
			}
		}
		return calls;
	}

	static void clear() {
		// the wrappers of a new world look their stats up again; old ones keep theirs until they are dropped
		for (PerfGenStat s : PARTS) s.take();
	}

	// ── named density functions ──

	/** The launch switch: read when a RandomState is built (level load). */
	public static boolean switchOn() {
		if (Boolean.getBoolean(PerfGen.DENSITY_PROPERTY)) return true;
		try {
			return EventType.getEventType(DensityFunctionStats.class).isEnabled();
		} catch (Throwable t) {
			return false;
		}
	}

	/** RandomState's router visitor, marked so the HolderHolder hook wraps named functions (switch on only). */
	public static DensityFunction.Visitor visitor(DensityFunction.Visitor v) {
		if (v instanceof NamedVisitor || !switchOn()) return v;
		return new NamedVisitor(v);
	}

	/**
	 * HolderHolder.mapAll under RandomState's marked visitor: what vanilla returns (the reference replaced by a direct
	 * holder, through the visitor), wrapped in a {@link Timed} named after the reference. Null = leave it to vanilla.
	 */
	public static DensityFunction mapHolder(Holder<DensityFunction> holder, DensityFunction.Visitor visitor) {
		if (!(visitor instanceof NamedVisitor)) return null;
		Optional<ResourceKey<DensityFunction>> key = holder.unwrapKey();
		if (key.isEmpty()) return null;
		DensityFunction mapped = visitor.apply(new DensityFunctions.HolderHolder(Holder.direct(holder.value().mapAll(visitor))));
		return wrap(key.get().location().toString(), mapped);
	}

	/** Spline coordinates hold the reference themselves: the same wrapping inside a direct holder (vanilla's result). */
	public static DensityFunctions.Spline.Coordinate mapCoordinate(Holder<DensityFunction> holder, DensityFunction.Visitor visitor) {
		if (!(visitor instanceof NamedVisitor)) return null;
		Optional<ResourceKey<DensityFunction>> key = holder.unwrapKey();
		if (key.isEmpty()) return null;
		return new DensityFunctions.Spline.Coordinate(Holder.direct(wrap(key.get().location().toString(), holder.value().mapAll(visitor))));
	}

	public static Timed wrap(String name, DensityFunction inner) {
		PerfGen.seen(PerfGen.HOOK_DENSITY);
		PerfGenStat[] stats = FUNCTIONS.computeIfAbsent(name, n -> {
			wrapped++;
			return new PerfGenStat[] {new PerfGenStat(n, "compute", ""), new PerfGenStat(n, "fillArray", "")};
		});
		return new Timed(name, inner, stats);
	}

	/** Delegates to RandomState's own visitor; only its type tells the HolderHolder hook to wrap. */
	public static final class NamedVisitor implements DensityFunction.Visitor {
		private final DensityFunction.Visitor inner;

		NamedVisitor(DensityFunction.Visitor inner) {
			this.inner = inner;
		}

		@Override
		public DensityFunction apply(DensityFunction f) {
			return inner.apply(f);
		}

		@Override
		public DensityFunction.NoiseHolder visitNoise(DensityFunction.NoiseHolder noise) {
			return inner.visitNoise(noise);
		}
	}

	/** A named density function, timed while the deep level is on; otherwise a plain delegate. */
	public static final class Timed implements DensityFunction {
		public final String name;
		public final DensityFunction inner;
		private final PerfGenStat[] stats;

		Timed(String name, DensityFunction inner, PerfGenStat[] stats) {
			this.name = name;
			this.inner = inner;
			this.stats = stats;
		}

		@Override
		public double compute(FunctionContext ctx) {
			if (!PerfGen.deepDensity) return inner.compute(ctx);
			PerfGenStat s = stats[0];
			s.count();
			s.x1.increment();
			PerfGenTimer t = PerfGenTimer.noise();
			if (t.depth() == 0 && !PerfGen.timeThis(s, PerfGen.K_DENSITY)) return inner.compute(ctx);
			t.push(this);
			try {
				return inner.compute(ctx);
			} finally {
				long dt = t.pop(this);
				if (dt >= 0) s.time(dt, t.lastSelf);
			}
		}

		@Override
		public void fillArray(double[] values, ContextProvider provider) {
			if (!PerfGen.deepDensity) {
				inner.fillArray(values, provider);
				return;
			}
			PerfGenStat s = stats[1];
			s.count();
			s.x1.add(values.length);
			PerfGenTimer t = PerfGenTimer.noise();
			if (t.depth() == 0 && !PerfGen.timeThis(s, PerfGen.K_DENSITY)) {
				inner.fillArray(values, provider);
				return;
			}
			t.push(this);
			try {
				inner.fillArray(values, provider);
			} finally {
				long dt = t.pop(this);
				if (dt >= 0) s.time(dt, t.lastSelf);
			}
		}

		@Override
		public DensityFunction mapAll(Visitor visitor) {
			return visitor.apply(new Timed(name, inner.mapAll(visitor), stats));
		}

		@Override
		public double minValue() {
			return inner.minValue();
		}

		@Override
		public double maxValue() {
			return inner.maxValue();
		}

		@Override
		public KeyDispatchDataCodec<? extends DensityFunction> codec() {
			// as vanilla's HolderHolder: a wired router is never encoded
			throw new UnsupportedOperationException("Calling .codec() on a timed density function (" + name + ")");
		}
	}
}
