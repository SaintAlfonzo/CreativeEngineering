// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import jdk.jfr.Category;
import jdk.jfr.Description;
import jdk.jfr.Event;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;
import jdk.jfr.Timespan;

/**
 * Loading events of row T5 (feature_writeup/perf.md 3.9, plan_load_tick_perf.md 3b). On by default and in
 * server/perf/ce-server.jfc; a recording from launch ({@code tools/perf/sp.sh launch-args}) sees all of them, one
 * attached later only the stages after the attach. Loading is rare work, so every call is timed (no stride).
 * Times are nanosecond Timespans (the parser writes milliseconds).
 */
public final class PerfLoadEvents {
	private PerfLoadEvents() {}

	@Name("creativecommon.LoadStage")
	@Label("Load Stage")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("A loading stage boundary: mods constructing, common and client setup, mods loaded, title screen, "
			+ "world open, server starting and started, join, ready, world closed. The report's timeline runs from one to the next.")
	@StackTrace(false)
	public static class LoadStage extends Event {
		@Label("Stage")
		public String stage;
		@Label("Since JVM Start")
		@Timespan(Timespan.NANOSECONDS)
		public long sinceJvmStart;
		@Label("World")
		@Description("0 before the first world; then the number of the world opened in this JVM.")
		public int world;
		@Label("Side")
		public String side;
	}

	@Name("creativecommon.ReloadListener")
	@Label("Reload Listener")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("One listener of a resource or data pack reload: CPU time of its prepare tasks (background workers, "
			+ "may overlap other listeners) and of its apply tasks (the game thread). Duration = the whole reload.")
	@StackTrace(false)
	public static class ReloadListener extends Event {
		@Label("Reload")
		@Description("Number of the reload in this JVM.")
		public int reload;
		@Label("Kind")
		@Description("'resource packs' (client assets) or 'data packs' (server data), guessed from the listener classes.")
		public String kind;
		@Label("Listener")
		public String listener;
		@Label("Listener Class")
		public String listenerClass;
		@Label("Prepare Time")
		@Timespan(Timespan.NANOSECONDS)
		public long prepare;
		@Label("Prepare Tasks")
		public int prepareTasks;
		@Label("Apply Time")
		@Timespan(Timespan.NANOSECONDS)
		public long apply;
		@Label("Apply Tasks")
		public int applyTasks;
		@Label("Listeners")
		@Description("Listeners in this reload.")
		public int listeners;
	}

	@Name("creativecommon.ScriptLoad")
	@Label("KubeJS Script Load")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("One KubeJS script file evaluated (ScriptFile.load): startup, server or client, its pack and file.")
	@StackTrace(false)
	public static class ScriptLoad extends Event {
		@Label("Script Type")
		public String scriptType;
		@Label("Pack")
		public String pack;
		@Label("File")
		public String file;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Failed")
		public boolean failed;
	}

	@Name("creativecommon.SavedDataRead")
	@Label("Saved Data Read")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("One saved-data file read (DimensionDataStorage.readTagFromDisk): read and parse time, data fixer time "
			+ "with the vanilla DataFixerUpper part apart, versions, and the mixins that hook the data fixer (NbtUtils.update).")
	@StackTrace(false)
	public static class SavedDataRead extends Event {
		@Label("Id")
		@Description("Saved-data name, e.g. 'raids' or 'ip_reservoirs/...'.")
		public String id;
		@Label("Read Time")
		@Description("Opening, decompressing and parsing the file.")
		@Timespan(Timespan.NANOSECONDS)
		public long readTime;
		@Label("Fix Time")
		@Description("Whole NbtUtils.update call, every mod's hook included.")
		@Timespan(Timespan.NANOSECONDS)
		public long fixTime;
		@Label("Vanilla Fix Time")
		@Description("DataFixer.update inside it (vanilla DataFixerUpper); fixTime - vanillaFixTime = the hooks.")
		@Timespan(Timespan.NANOSECONDS)
		public long vanillaFixTime;
		@Label("From Version")
		public int fromVersion;
		@Label("To Version")
		public int toVersion;
		@Label("Fixers")
		@Description("Mixin classes merged into NbtUtils (the data fixer hooks), or 'vanilla'.")
		public String fixers;
	}

	@Name("creativecommon.DataFixStats")
	@Label("Data Fixes")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("NbtUtils.update calls per data fix type (chunks, players, saved data, structures ...), any thread; "
			+ "written at every load stage and once a second while the server ticks.")
	@StackTrace(false)
	public static class DataFixStats extends Event {
		@Label("Type")
		public String fixType;
		@Label("Calls")
		public long calls;
		@Label("Upgraded")
		@Description("Calls whose data version was older than the game's.")
		public long upgraded;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Vanilla Time")
		@Timespan(Timespan.NANOSECONDS)
		public long vanillaTime;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
		@Label("Fixers")
		public String fixers;
	}

	@Name("creativecommon.JeiStage")
	@Label("JEI Stage")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("A JEI start step (LoggedTimer: 'Starting JEI', 'Building ingredient filter' ...), or one plugin's part of "
			+ "a plugin step (PluginCaller: 'Registering recipes' and the plugin uid).")
	@StackTrace(false)
	public static class JeiStage extends Event {
		@Label("Stage")
		public String stage;
		@Label("Plugin")
		@Description("Plugin uid, empty for a whole step.")
		public String plugin;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
	}

	@Name("creativecommon.JeiFilterPart")
	@Label("JEI Ingredient Filter Part")
	@Category({"Creative Engineering", "Performance", "Loading"})
	@Description("Per search prefix while JEI builds its ingredient filter: the time making each element's strings "
			+ "(names, mod names, tooltips, tags, colors, ids) and how many; the rest of the filter step is the search tree.")
	@StackTrace(false)
	public static class JeiFilterPart extends Event {
		@Label("Prefix")
		public String prefix;
		@Label("Part")
		public String part;
		@Label("Calls")
		public long calls;
		@Label("Timed")
		@Description("Calls timed (one in N when the clock is slow); time is scaled up to all calls.")
		public long timed;
		@Label("Strings")
		public long strings;
		@Label("Time")
		@Timespan(Timespan.NANOSECONDS)
		public long time;
		@Label("Longest")
		@Timespan(Timespan.NANOSECONDS)
		public long longest;
	}
}
