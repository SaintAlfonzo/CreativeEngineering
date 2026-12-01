// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.NeighborUpdateStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.RandomTickSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.RandomTickStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ScheduledTickSlow;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.ScheduledTickStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.WeatherStats;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Random ticks, chunk ticks (weather), scheduled block and fluid ticks and neighbor updates (T2, perf.md 3.8). The
 * random tick hooks sit on BlockState.randomTick / FluidState.randomTick, which ServerLevel.tickChunk only calls for
 * states Common's idle random tick rules let through (IdleRandomTickMixin answers isRandomlyTicking first), so they
 * measure what is left after those rules. Server thread only.
 */
public final class PerfTicks {
	private PerfTicks() {}

	static final PerfStat.Table RANDOM = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(dim(scope), key instanceof Fluid ? "fluid" : "block", id(key), 0);
		}
	};
	static final PerfStat.Table SCHEDULED = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(dim(scope), key instanceof Fluid ? "fluid" : "block", id(key), 0);
		}
	};
	static final PerfStat.Table NEIGHBOR = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(dim(scope), "neighbor", id(key), 0);
		}
	};
	/** Per dimension: [timed chunks, weather nanos, longest weather, random tick loop nanos, chunks not timed]. */
	private static final Map<ResourceKey<Level>, long[]> CHUNKS = new IdentityHashMap<>();
	private static final List<ResourceKey<Level>> CHUNK_ORDER = new ArrayList<>();

	private static long chunkStart, loopStart, randomInChunk;
	private static boolean inChunk;

	static String dim(Object scope) {
		return scope instanceof ResourceKey<?> k ? k.location().toString() : String.valueOf(scope);
	}

	static String id(Object key) {
		ResourceLocation rl = null;
		if (key instanceof Block b) rl = Registry.BLOCK.getKey(b);
		else if (key instanceof Fluid f) rl = Registry.FLUID.getKey(f);
		return rl == null ? key.getClass().getName() : rl.toString();
	}

	/** Block or fluid of a state (the hooks pass the state itself, resolved only once the flag is checked). */
	static Object key(Object state) {
		if (state instanceof BlockState b) return b.getBlock();
		if (state instanceof FluidState f) return f.getType();
		return state;
	}

	private static boolean server() {
		return Thread.currentThread() == PerfEvents.serverThread();
	}

	// ── random ticks ──

	public static void randomTickStart(BlockPos pos, boolean fluid) {
		PerfT2.seen(fluid ? PerfT2.HOOK_FLUID_TICK : PerfT2.HOOK_RANDOM_TICK);
		if (!PerfT2.randomTicks || !server() || !PerfT2.timeThis(PerfT2.K_RANDOM, PerfT2.deepRandomTicks)) return;
		if (PerfT2.deepRandomTicks) PerfT2.deepTimers++;
		PerfTimer.push(pos);
	}

	public static void randomTickEnd(Level level, Object state, BlockPos pos) {
		if (!PerfT2.randomTicks || !server()) return;
		long dt = PerfTimer.pop(pos);
		Object blockOrFluid = key(state);
		PerfStat st = RANDOM.get(level.dimension(), blockOrFluid);
		if (dt < 0) {
			st.count(RANDOM); // outside the timing stride
			return;
		}
		if (inChunk) randomInChunk += dt;
		st.add(RANDOM, dt, PerfTimer.lastSelf);
		if (PerfT2.deepRandomTicks && dt >= PerfT2.SLOW_RANDOM_TICK_NANOS) {
			RandomTickSlow e = new RandomTickSlow();
			if (e.isEnabled()) {
				e.dimension = level.dimension().location().toString();
				e.kind = blockOrFluid instanceof Fluid ? "fluid" : "block";
				e.id = id(blockOrFluid);
				e.x = pos.getX();
				e.y = pos.getY();
				e.z = pos.getZ();
				e.tickTime = dt;
				e.commit();
			}
		}
	}

	// ── chunk ticks: thunder, ice and snow, precipitation, then the random tick loop ──

	public static void chunkStart(ServerLevel level) {
		PerfT2.seen(PerfT2.HOOK_CHUNK_TICK);
		if (!PerfT2.weather || !server()) return;
		if (!PerfT2.timeThis(PerfT2.K_CHUNK, false)) {
			chunks(level)[4]++;
			return;
		}
		inChunk = true;
		randomInChunk = 0;
		loopStart = 0;
		chunkStart = System.nanoTime();
	}

	/** At the profiler's popPush("tickBlocks"): weather is done, the random tick loop starts. */
	public static void chunkLoop() {
		if (inChunk) loopStart = System.nanoTime();
	}

	public static void chunkEnd(ServerLevel level) {
		if (!inChunk) return;
		inChunk = false;
		long now = System.nanoTime();
		long total = now - chunkStart;
		// without the tickBlocks mark (another mod changed tickChunk) the random ticks measured inside are taken off
		long loop = loopStart != 0 ? now - loopStart : randomInChunk;
		long w = Math.max(0, total - loop);
		long[] a = chunks(level);
		a[0]++;
		a[1] += w;
		if (w > a[2]) a[2] = w;
		a[3] += loop;
	}

	private static long[] chunks(ServerLevel level) {
		long[] a = CHUNKS.get(level.dimension());
		if (a == null) {
			a = new long[5];
			CHUNKS.put(level.dimension(), a);
			CHUNK_ORDER.add(level.dimension());
		}
		return a;
	}

	// ── scheduled ticks and neighbor updates ──

	public static void scheduledStart(BlockPos pos) {
		PerfT2.seen(PerfT2.HOOK_SCHEDULED);
		if (!PerfT2.scheduled || !server() || !PerfT2.timeThis(PerfT2.K_SCHEDULED, PerfT2.deepScheduled)) return;
		if (PerfT2.deepScheduled) PerfT2.deepTimers++;
		PerfTimer.push(pos);
	}

	public static void scheduledEnd(ServerLevel level, Object blockOrFluid, BlockPos pos) {
		if (!PerfT2.scheduled || !server()) return;
		long dt = PerfTimer.pop(pos);
		PerfStat st = SCHEDULED.get(level.dimension(), blockOrFluid);
		if (dt < 0) {
			st.count(SCHEDULED);
			return;
		}
		st.add(SCHEDULED, dt, PerfTimer.lastSelf);
		if (PerfT2.deepScheduled && dt >= PerfT2.SLOW_SCHEDULED_NANOS) {
			slow(level, blockOrFluid instanceof Fluid ? "fluid tick" : "block tick", blockOrFluid, pos, dt);
		}
	}

	public static void neighborStart(Level level, BlockPos pos) {
		PerfT2.seen(PerfT2.HOOK_NEIGHBOR);
		if (!PerfT2.neighbors || !(level instanceof ServerLevel) || !server() || !PerfT2.timeThis(PerfT2.K_NEIGHBOR, PerfT2.deepScheduled)) return;
		if (PerfT2.deepScheduled) PerfT2.deepTimers++;
		PerfTimer.push(pos);
	}

	public static void neighborEnd(Level level, Object state, BlockPos pos) {
		if (!PerfT2.neighbors || !(level instanceof ServerLevel) || !server()) return;
		long dt = PerfTimer.pop(pos);
		Object block = key(state);
		PerfStat st = NEIGHBOR.get(level.dimension(), block);
		if (dt < 0) {
			st.count(NEIGHBOR);
			return;
		}
		st.add(NEIGHBOR, dt, PerfTimer.lastSelf);
		if (PerfT2.deepScheduled && dt >= PerfT2.SLOW_SCHEDULED_NANOS) slow(level, "neighbor update", block, pos, dt);
	}

	private static void slow(Level level, String kind, Object key, BlockPos pos, long dt) {
		ScheduledTickSlow e = new ScheduledTickSlow();
		if (!e.isEnabled()) return;
		e.dimension = level.dimension().location().toString();
		e.kind = kind;
		e.id = id(key);
		e.x = pos.getX();
		e.y = pos.getY();
		e.z = pos.getZ();
		e.tickTime = dt;
		e.commit();
	}

	// ── per second ──

	static void flush() {
		RANDOM.flush(s -> {
			RandomTickStats e = new RandomTickStats();
			e.dimension = s.a;
			e.kind = s.b;
			e.id = s.c;
			e.calls = s.calls;
			e.timed = s.timed;
			e.time = s.scaled(s.nanos);
			e.self = s.scaled(s.self);
			e.longest = s.longest;
			e.commit();
		});
		SCHEDULED.flush(s -> {
			ScheduledTickStats e = new ScheduledTickStats();
			e.dimension = s.a;
			e.kind = s.b;
			e.id = s.c;
			e.calls = s.calls;
			e.timed = s.timed;
			e.time = s.scaled(s.nanos);
			e.self = s.scaled(s.self);
			e.longest = s.longest;
			e.commit();
		});
		NEIGHBOR.flush(s -> {
			NeighborUpdateStats e = new NeighborUpdateStats();
			e.dimension = s.a;
			e.id = s.c;
			e.calls = s.calls;
			e.timed = s.timed;
			e.time = s.scaled(s.nanos);
			e.self = s.scaled(s.self);
			e.longest = s.longest;
			e.commit();
		});
		for (ResourceKey<Level> k : CHUNK_ORDER) {
			long[] a = CHUNKS.get(k);
			if (a[0] == 0) {
				a[4] = 0;
				continue;
			}
			double scale = (a[0] + a[4]) / (double) a[0];
			WeatherStats e = new WeatherStats();
			e.dimension = k.location().toString();
			e.chunks = a[0] + a[4];
			e.timed = a[0];
			e.time = (long) (a[1] * scale);
			e.longest = a[2];
			e.randomTickLoop = (long) (a[3] * scale);
			e.commit();
			a[0] = a[1] = a[2] = a[3] = a[4] = 0;
		}
	}

	static void clear() {
		RANDOM.clear();
		SCHEDULED.clear();
		NEIGHBOR.clear();
	}
}
