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
 * Client frame events of row T4 (feature_writeup/perf.md 3.11, plan_load_tick_perf.md 3b). Normal level: one
 * {@link ClientFrame} per frame and per-second totals; deep level ({@code @Enabled(false)}, the "ce-deep" recording):
 * every renderer call timed and the slow ones as {@link RendererSlow}. GPU time is not measured: {@code swap} is the
 * CPU waiting in the buffer swap (vsync, or the driver waiting for the GPU), {@code fpsWait} the frame limiter's sleep,
 * and {@code cpu} the rest of the frame. Times are nanosecond Timespans (the parser writes milliseconds).
 */
public final class PerfFrameEvents {
	private PerfFrameEvents() {}

	@Name("creativecommon.ClientFrame")
	@Label("Client Frame")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("One per frame (Minecraft.runTick): the frame's own time split into client ticks, scheduled tasks, "
			+ "render stages, GUI, buffer swap and frame limiter. Stage times are self times (a stage nested in another "
			+ "is not counted twice).")
	@StackTrace(false)
	public static class ClientFrame extends Event {
		@Label("Interval")
		@Description("Start of the previous frame to the start of this one (what the frame rate counts); 0 for the first.")
		@Timespan
		public long interval;
		@Label("Frame")
		@Description("runTick start to end (the event duration in nanoseconds of the pack's clock).")
		@Timespan
		public long frame;
		@Label("CPU")
		@Description("Frame time minus buffer swap and frame limiter.")
		@Timespan
		public long cpu;
		@Label("Client Ticks")
		public int ticks;
		@Label("Tick Time")
		@Timespan
		public long tickTime;
		@Label("Tasks")
		@Description("Scheduled tasks on the render thread (packets handled, block updates from the server).")
		@Timespan
		public long tasks;
		@Label("Level Renders")
		@Description("LevelRenderer.renderLevel calls (more than 1: Immersive Portals views).")
		public int levelRenders;
		@Label("Level")
		@Description("Level rendering (GameRenderer.renderLevel) in all, stages included.")
		@Timespan
		public long level;
		@Label("Chunk Layers")
		@Timespan
		public long chunkLayers;
		@Label("Chunk Setup")
		@Description("Culling, terrain setup and chunk rebuild scheduling and uploads on the render thread.")
		@Timespan
		public long chunkSetup;
		@Label("Entities")
		@Timespan
		public long entities;
		@Label("Block Entities")
		@Timespan
		public long blockEntities;
		@Label("Particles")
		@Timespan
		public long particles;
		@Label("Sky And Weather")
		@Timespan
		public long skyWeather;
		@Label("Client Lighting")
		@Timespan
		public long lighting;
		@Label("GUI")
		@Description("HUD, screens, toasts and the loading overlay.")
		@Timespan
		public long gui;
		@Label("Swap")
		@Description("Window.updateDisplay: buffer swap (waits for vsync or the GPU) and input polling.")
		@Timespan
		public long swap;
		@Label("Frame Limiter")
		@Timespan
		public long fpsWait;
		@Label("Other")
		@Description("Frame time in none of the parts above.")
		@Timespan
		public long other;
		@Label("Top Sections")
		@Description("Only on frames over 50 ms: the biggest profiler sections by self time, 'context/section ms; ...'.")
		public String sections;
	}

	@Name("creativecommon.RenderStageStats")
	@Label("Render Stage Totals")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("Per second, context (frame, client tick, game render, world render, level render) and profiler "
			+ "section or measured part: calls, self time, longest.")
	@StackTrace(false)
	public static class RenderStageStats extends Event {
		@Label("Context")
		public String context;
		@Label("Stage")
		public String stage;
		@Label("Group")
		@Description("Report group: chunk layers, chunk setup, entities, block entities, particles, sky and weather, "
				+ "lighting, GUI, swap, frame limiter, client tick, tasks, other.")
		public String group;
		@Label("Calls")
		public long calls;
		@Label("Time")
		@Timespan
		public long time;
		@Label("Longest")
		@Timespan
		public long longest;
		@Label("Frames")
		public long frames;
	}

	@Name("creativecommon.RendererStats")
	@Label("Renderer Totals")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("Per second and entity or block entity type: render calls (EntityRenderDispatcher.render, "
			+ "BlockEntityRenderDispatcher.render) that completed, time (scaled up from the timed ones), longest.")
	@StackTrace(false)
	public static class RendererStats extends Event {
		@Label("Kind")
		public String kind;
		@Label("Type Id")
		@Description("Entity or block entity type registry id.")
		public String id;
		@Label("Mod")
		public String mod;
		@Label("Renderer")
		public String renderer;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan
		public long time;
		@Label("Longest")
		@Timespan
		public long longest;
	}

	@Name("creativecommon.ClientTickStats")
	@Label("Client Tick Totals")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("Per second: client ticks (Minecraft.tick), time, longest, frames, most ticks in one frame.")
	@StackTrace(false)
	public static class ClientTickStats extends Event {
		@Label("Ticks")
		public long ticks;
		@Label("Time")
		@Timespan
		public long time;
		@Label("Longest")
		@Timespan
		public long longest;
		@Label("Frames")
		public long frames;
		@Label("Most Per Frame")
		public int mostPerFrame;
	}

	@Name("creativecommon.ClientListenerStats")
	@Label("Client Listener Totals")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("Per second, event class and listener: Forge event bus calls on the render thread, time (scaled up "
			+ "from the timed ones), longest.")
	@StackTrace(false)
	public static class ClientListenerStats extends Event {
		@Label("Event")
		public String event;
		@Label("Listener")
		public String listener;
		@Label("Module")
		public String mod;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		public long timed;
		@Label("Time")
		@Timespan
		public long time;
		@Label("Longest")
		@Timespan
		public long longest;
	}

	@Name("creativecommon.ChunkBuildStats")
	@Label("Chunk Build Totals")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("Per second: chunk section meshes built on the builder threads (Rubidium ChunkRenderRebuildTask."
			+ "performBuild), time summed over the threads, longest.")
	@StackTrace(false)
	public static class ChunkBuildStats extends Event {
		@Label("Builder")
		public String builder;
		@Label("Builds")
		public long builds;
		@Label("Time")
		@Timespan
		public long time;
		@Label("Longest")
		@Timespan
		public long longest;
		@Label("Threads")
		public int threads;
	}

	@Name("creativecommon.ClientHooks")
	@Label("Client Hooks")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("When a recording is first seen and once a minute: client conditions, the T4 hooks that never ran, and "
			+ "the other mods' mixins on the methods the hooks use.")
	@StackTrace(false)
	public static class ClientHooks extends Event {
		@Label("Frames")
		public long frames;
		@Label("Frames In A Level")
		public long levelFrames;
		@Label("Not Run")
		public String notRun;
		@Label("Others On Hooked Methods")
		@Description("'method: mixin, mixin; ...' (overwrite marked); read from @MixinMerged when the hooks applied.")
		public String others;
		@Label("Render Distance")
		public int renderDistance;
		@Label("Simulation Distance")
		public int simulationDistance;
		@Label("Frame Rate Limit")
		public int fpsLimit;
		@Label("Vsync")
		public boolean vsync;
		@Label("Graphics")
		public String graphics;
		@Label("Window")
		public String window;
		@Label("Integrated Server")
		public boolean integratedServer;
		@Label("Timer Pair Nanos")
		public double timerPairNanos;
		@Label("Strides")
		public String strides;
	}

	@Name("creativecommon.RendererSlow")
	@Label("Slow Render Call")
	@Category({"Creative Engineering", "Performance", "Client"})
	@Description("Deep level: one entity or block entity render call over 1 ms, with the position.")
	@StackTrace(false)
	@Enabled(false)
	public static class RendererSlow extends Event {
		@Label("Kind")
		public String kind;
		@Label("Type Id")
		@Description("Entity or block entity type registry id.")
		public String id;
		@Label("Renderer")
		public String renderer;
		@Label("X")
		public int x;
		@Label("Y")
		public int y;
		@Label("Z")
		public int z;
		@Label("Call Time")
		@Timespan
		public long callTime;
	}
}
