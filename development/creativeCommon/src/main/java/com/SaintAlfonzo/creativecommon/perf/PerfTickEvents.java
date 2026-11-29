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
import jdk.jfr.Timestamp;

/**
 * Server tick hooks of row T2 (feature_writeup/perf.md 3.8, plan_load_tick_perf.md 3b). Two levels:
 *  - normal: per-second totals (the *Stats events), on by default and in server/perf/ce-server.jfc;
 *  - deep: off by default ({@code @Enabled(false)}), switched on for a window by a second recording "ce-deep"
 *    (server/perf/ce-deep.jfc via tools/perf/sp.sh deep, or /cdevperf deep). JFR records the union of the running
 *    recordings' settings, so a dump of the main recording holds the deep events of that window too.
 * Times are nanosecond Timespans (the parser writes milliseconds). "time" is the total, "self" leaves out nested
 * timed hooks (a neighbor update inside a scheduled tick), so self times add up without double counting.
 */
public final class PerfTickEvents {
	private PerfTickEvents() {}

	// ── level and run conditions ──

	@Name("creativecommon.PerfLevel")
	@Label("Perf Level")
	@Category({"Creative Engineering", "Performance"})
	@Description("Recording level: 'normal' when a recording is first seen, 'deep-start' when a deep window opens "
			+ "(until = planned end), 'deep' when it closes (start time = window start, until = end, with the estimated cost).")
	@StackTrace(false)
	public static class PerfLevel extends Event {
		@Label("Level")
		public String level;
		@Label("Until")
		@Timestamp(Timestamp.MILLISECONDS_SINCE_EPOCH)
		public long until;
		@Label("Deep Cost Percent")
		@Description("Estimated share of server tick time spent in the deep hooks' own timers.")
		public double deepCostPct;
	}

	@Name("creativecommon.RunConditions")
	@Label("Run Conditions")
	@Category({"Creative Engineering", "Performance"})
	@Description("Server view and simulation distance, players; written when a recording starts and once a minute.")
	@StackTrace(false)
	public static class RunConditions extends Event {
		@Label("Render Distance")
		public int renderDistance;
		@Label("Simulation Distance")
		public int simulationDistance;
		@Label("Players")
		public int players;
		@Label("Dedicated")
		public boolean dedicated;
		@Label("Timer Pair Nanos")
		@Description("Cost of two System.nanoTime() calls on this machine (HPET clock source: about 2400 ns).")
		public double timerPairNanos;
		@Label("Strides")
		@Description("Per high-frequency hook kind, one call in how many is timed this second (1/1 = every call).")
		public String strides;
	}

	// ── random ticks and weather ──

	@Name("creativecommon.RandomTickStats")
	@Label("Random Ticks")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second, dimension and block or fluid: random ticks that ran (after the idle random tick rules), time.")
	@StackTrace(false)
	public static class RandomTickStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Kind")
		public String kind;
		@Label("Id")
		public String id;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		@Description("Calls that were timed; time, self and longest come from them (time and self scaled to every call).")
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

	@Name("creativecommon.WeatherStats")
	@Label("Chunk Ticks and Weather")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second and dimension: chunks ticked (ServerLevel.tickChunk), time in thunder and ice/snow/precipitation, "
			+ "time in the random tick loop.")
	@StackTrace(false)
	public static class WeatherStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Chunks")
		public long chunks;
		@Label("Timed")
		@Description("Chunks that were timed; times are scaled to every chunk.")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Random Tick Loop")
		@Timespan(Timespan.NANOSECONDS)
		public long randomTickLoop;
	}

	@Name("creativecommon.RandomTickSlow")
	@Label("Slow Random Tick (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level: one random tick over the fixed threshold, with its position.")
	@StackTrace(false)
	@Enabled(false)
	public static class RandomTickSlow extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Kind")
		public String kind;
		@Label("Id")
		public String id;
		@Label("X")
		public int x;
		@Label("Y")
		public int y;
		@Label("Z")
		public int z;
		@Label("Tick Time")
		@Timespan(Timespan.NANOSECONDS)
		public long tickTime;
	}

	// ── spawning ──

	@Name("creativecommon.SpawnStats")
	@Label("Spawning")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second, dimension and mob category: chunks tried, position attempts (a player in range), spawns, time. "
			+ "Custom spawners (patrols, phantoms, mods' own) show as category 'custom: <class>'.")
	@StackTrace(false)
	public static class SpawnStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Category")
		public String category;
		@Label("Chunks")
		public long chunks;
		@Label("Attempts")
		public long attempts;
		@Label("Spawns")
		public long spawns;
		@Label("Timed")
		@Description("Calls that were timed; time, self and longest come from them (time and self scaled to every call).")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.SpawnAttempt")
	@Label("Spawn Attempts (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level, per second: natural spawn attempts by category, entity type and result.")
	@StackTrace(false)
	@Enabled(false)
	public static class SpawnAttempt extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Category")
		public String category;
		@Label("Entity Type")
		public String entityType;
		@Label("Result")
		public String result;
		@Label("Count")
		public long count;
	}

	// ── datapack functions and command blocks ──

	@Name("creativecommon.FunctionStats")
	@Label("Datapack Functions")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second and outermost function: calls, commands run (nested functions included), time.")
	@StackTrace(false)
	public static class FunctionStats extends Event {
		@Label("Function")
		public String function;
		@Label("Calls")
		public long calls;
		@Label("Commands")
		public long commands;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.CommandBlockStats")
	@Label("Command Blocks")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second and command block (or command block minecart) position: runs and time.")
	@StackTrace(false)
	public static class CommandBlockStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Position")
		public String position;
		@Label("Command")
		public String command;
		@Label("Calls")
		public long calls;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.FunctionLine")
	@Label("Function Lines (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level, per second: one command line of a function (its entry number, comments left out), calls and time.")
	@StackTrace(false)
	@Enabled(false)
	public static class FunctionLine extends Event {
		@Label("Function")
		public String function;
		@Label("Entry")
		public int entry;
		@Label("Command")
		public String command;
		@Label("Calls")
		public long calls;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	// ── scheduled ticks and neighbor updates ──

	@Name("creativecommon.ScheduledTickStats")
	@Label("Scheduled Ticks")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second, dimension and block or fluid: scheduled ticks run (ServerLevel.tickBlock / tickFluid), time.")
	@StackTrace(false)
	public static class ScheduledTickStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Kind")
		public String kind;
		@Label("Id")
		public String id;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		@Description("Calls that were timed; time, self and longest come from them (time and self scaled to every call).")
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

	@Name("creativecommon.NeighborUpdateStats")
	@Label("Neighbor Updates")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second, dimension and receiving block: neighbor updates (BlockState.neighborChanged), time.")
	@StackTrace(false)
	public static class NeighborUpdateStats extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Id")
		public String id;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		@Description("Calls that were timed; time, self and longest come from them (time and self scaled to every call).")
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

	@Name("creativecommon.ScheduledTickSlow")
	@Label("Slow Scheduled Tick or Neighbor Update (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level: one scheduled block or fluid tick or neighbor update over the fixed threshold, with its position.")
	@StackTrace(false)
	@Enabled(false)
	public static class ScheduledTickSlow extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Kind")
		public String kind;
		@Label("Id")
		public String id;
		@Label("X")
		public int x;
		@Label("Y")
		public int y;
		@Label("Z")
		public int z;
		@Label("Tick Time")
		@Timespan(Timespan.NANOSECONDS)
		public long tickTime;
	}

	// ── event listeners ──

	@Name("creativecommon.ListenerStats")
	@Label("Forge Event Listeners")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second, event and listener on the Forge event bus: calls and time on the server thread.")
	@StackTrace(false)
	public static class ListenerStats extends Event {
		@Label("Event")
		public String event;
		@Label("Listener")
		public String listener;
		@Label("Module")
		public String mod;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		@Description("Calls that were timed; time, self and longest come from them (time and self scaled to every call).")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.ListenerSlow")
	@Label("Slow Forge Event Listener (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level: one listener call over the fixed threshold, any thread; the stack shows who posted the event.")
	@Enabled(false)
	public static class ListenerSlow extends Event {
		@Label("Event")
		public String event;
		@Label("Listener")
		public String listener;
		@Label("Module")
		public String mod;
		@Label("Call Time")
		@Timespan(Timespan.NANOSECONDS)
		public long callTime;
	}

	// ── entity AI and pathfinding ──

	@Name("creativecommon.PathfindStats")
	@Label("Pathfinding")
	@Category({"Creative Engineering", "Performance"})
	@Description("Per second and entity type: path searches (PathFinder.findPath), searches without a path, time.")
	@StackTrace(false)
	public static class PathfindStats extends Event {
		@Label("Entity Type")
		public String entityType;
		@Label("Calls")
		public long calls;
		@Label("No Path")
		public long noPath;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.GoalStats")
	@Label("AI Goals (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level, per second, entity type and goal class: canUse checks and goal ticks, time.")
	@StackTrace(false)
	@Enabled(false)
	public static class GoalStats extends Event {
		@Label("Entity Type")
		public String entityType;
		@Label("Goal")
		public String goal;
		@Label("Phase")
		public String phase;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		@Description("Calls that were timed; time, self and longest come from them (time and self scaled to every call).")
		public long timed;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}

	@Name("creativecommon.PathSlow")
	@Label("Slow Path Search (deep)")
	@Category({"Creative Engineering", "Performance"})
	@Description("Deep level: one path search over the fixed threshold, with the mob's position and whether it found a path.")
	@StackTrace(false)
	@Enabled(false)
	public static class PathSlow extends Event {
		@Label("Dimension")
		public String dimension;
		@Label("Entity Type")
		public String entityType;
		@Label("X")
		public int x;
		@Label("Y")
		public int y;
		@Label("Z")
		public int z;
		@Label("Found")
		public boolean found;
		@Label("Search Time")
		@Timespan(Timespan.NANOSECONDS)
		public long searchTime;
	}
}
