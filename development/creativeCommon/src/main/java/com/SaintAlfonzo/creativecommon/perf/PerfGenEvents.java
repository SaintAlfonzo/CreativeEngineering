// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Enabled;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;
import jdk.jfr.Timespan;

/**
 * World generation and lighting hooks of row T3 (feature_writeup/perf.md 3.10, plan_load_tick_perf.md 3b). Same two
 * levels as T2 ({@link PerfTickEvents}): normal = per-second totals, on in server/perf/ce-server.jfc; deep =
 * {@code @Enabled(false)}, switched on by the "ce-deep" recording (server/perf/ce-deep.jfc, /cdevperf deep). These
 * hooks run on the worldgen workers and the light threads, so they are written by {@link PerfGen} from thread-safe
 * totals. "timed" says how many calls were timed (a per-id stride, as in T2); time and self are scaled to every call.
 */
public final class PerfGenEvents {
	private PerfGenEvents() {}

	/** Label -> event class for /cdevperf status; labels starting with "deep: " are deep events (PerfT2.startDeep). */
	public static void labels(java.util.Map<String, Class<? extends Event>> out) {
		out.put("worldgen: chunk statuses", ChunkStatusStats.class);
		out.put("worldgen: chunk task queues", ChunkQueueStats.class);
		out.put("worldgen: placed features", FeatureStats.class);
		out.put("worldgen: carvers", CarverStats.class);
		out.put("worldgen: structures", StructureStats.class);
		out.put("worldgen: surface", SurfaceStats.class);
		out.put("worldgen: biome lookups", BiomeLookupStats.class);
		out.put("lighting: light engine", LightStats.class);
		out.put("deep: noise router parts", NoiseRouterStats.class);
		out.put("deep: named density functions (launch switch)", DensityFunctionStats.class);
		out.put("deep: light update causes", LightCause.class);
	}

	@Name("creativecommon.ChunkStatusStats")
	@Label("Chunk Status")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second, dimension, chunk status and calling thread: chunks generated to that status, time on the "
			+ "calling thread, and wall time until the status was done (async parts such as the noise fill included).")
	@StackTrace(false)
	public static class ChunkStatusStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Status")
		public String status;
		@Label("Thread")
		public String thread;
		@Label("Chunks")
		public long chunks;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Wall")
		@Timespan(Timespan.NANOSECONDS)
		public long wall;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Longest Wall")
		@Timespan(Timespan.NANOSECONDS)
		public long longestWall;
	}

	@Name("creativecommon.ChunkQueueStats")
	@Label("Chunk Task Queues")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second and dimension, sampled once per server tick: chunk statuses in flight, main-thread chunk "
			+ "tasks, light tasks waiting; and the worldgen worker pool's queued tasks.")
	@StackTrace(false)
	public static class ChunkQueueStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Queue")
		public String queue;
		@Label("Samples")
		public long samples;
		@Label("Sum")
		public long sum;
		@Label("Max")
		public long max;
	}

	@Name("creativecommon.FeatureStats")
	@Label("Placed Features")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second, dimension and placed feature (the top-level placements of the features status): calls, "
			+ "time, calls that placed something.")
	@StackTrace(false)
	public static class FeatureStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Feature")
		public String feature;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Placed")
		public long placed;
	}

	@Name("creativecommon.CarverStats")
	@Label("Configured Carvers")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second, dimension and configured carver: carve calls (start chunks in range), time, calls that carved.")
	@StackTrace(false)
	public static class CarverStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Carver")
		public String carver;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Carved")
		public long carved;
	}

	@Name("creativecommon.StructureStats")
	@Label("Structures")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second, dimension, structure and phase: 'start' = ChunkGenerator.tryGenerateStructure (a start "
			+ "chunk of the structure set; made = starts created), 'place' = StructureStart.placeInChunk (pieces in one chunk).")
	@StackTrace(false)
	public static class StructureStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Structure")
		public String structure;
		@Label("Phase")
		public String phase;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Made")
		public long made;
		@Label("Canceled")
		@Description("Start attempts canceled by another hook before they ran (Creative Worldgen's structure rules).")
		public long canceled;
	}

	@Name("creativecommon.SurfaceStats")
	@Label("Surface Building")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second, dimension and noise settings: chunks surfaced (surface rules), time.")
	@StackTrace(false)
	public static class SurfaceStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Settings")
		public String settings;
		@Label("Chunks")
		public long chunks;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.BiomeLookupStats")
	@Label("Biome Source Lookups")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Per second and biome source class: getNoiseBiome calls (outermost only, so a wrapping source counts "
			+ "once), time. Every caller: biome fill, structure checks, locate, spawning.")
	@StackTrace(false)
	public static class BiomeLookupStats extends Event {
		@Label("Source")
		public String source;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.LightStats")
	@Label("Light Engine")
	@Category({"Creative Engineering", "Performance", "Lighting"})
	@Description("Per second and dimension: light batches (ThreadedLevelLightEngine.runUpdate), tasks queued,"
			+ " time in batches with the block and sky engines apart, and the longest queue.")
	@StackTrace(false)
	public static class LightStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Batches")
		public long batches;
		@Label("Tasks")
		@Description("Light tasks queued (chunk lighting, block checks, section updates).")
		public long tasks;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Block Time")
		@Timespan(Timespan.NANOSECONDS)
		public long blockTime;
		@Label("Sky Time")
		@Timespan(Timespan.NANOSECONDS)
		public long skyTime;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Queue Max")
		@Description("Most light tasks waiting at the start of a batch.")
		public long queueMax;
	}

	// ── deep level ──

	@Name("creativecommon.NoiseRouterStats")
	@Label("Noise Router Parts")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Deep level. Per second and part of the noise fill: cell corners (NoiseChunk.fillSlice), block states "
			+ "(final density per block with aquifer and ore veins inside), aquifer, ore veins, structure terrain shaping "
			+ "(Beardifier). Self leaves out the parts nested inside.")
	@StackTrace(false)
	@Enabled(false)
	public static class NoiseRouterStats extends Event {
		@Label("Part")
		public String part;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Self")
		@Timespan(Timespan.NANOSECONDS)
		public long self;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.DensityFunctionStats")
	@Label("Named Density Functions")
	@Category({"Creative Engineering", "Performance", "World Generation"})
	@Description("Deep level, launch switch: per second and named density function (a registry reference in the noise "
			+ "router), compute calls and array fills, time including the named functions inside it. Only present when the "
			+ "functions were wrapped at world load (-Dcreativecommon.perf.densityFunctions=true).")
	@StackTrace(false)
	@Enabled(false)
	public static class DensityFunctionStats extends Event {
		@Label("Function")
		public String function;
		@Label("Kind")
		public String kind;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Self")
		@Timespan(Timespan.NANOSECONDS)
		public long self;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Values")
		@Description("Values computed: 1 per compute call, the array length per fill.")
		public long values;
	}

	@Name("creativecommon.LightCause")
	@Label("Light Update Causes")
	@Category({"Creative Engineering", "Performance", "Lighting"})
	@Description("Deep level. Per second, dimension and block placed: block changes that queued a light check "
			+ "(Level.setBlock -> checkBlock).")
	@StackTrace(false)
	@Enabled(false)
	public static class LightCause extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Block")
		public String block;
		@Label("Calls")
		public long calls;
	}
}
