// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.CommandBlockStats;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.FunctionLine;
import com.SaintAlfonzo.creativecommon.perf.PerfTickEvents.FunctionStats;
import net.minecraft.commands.CommandFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Datapack functions and command blocks (T2, perf.md 3.8). Normal: per outermost function (ServerFunctionManager.execute
 * with no function already running) calls, commands run and time; nested function calls run inside the outer one's
 * queue, so they are part of its time. Command blocks per position. Deep: per queued command line (time of that line
 * alone; a "function" line only queues the called function's lines). Server thread only.
 */
public final class PerfFunctions {
	private PerfFunctions() {}

	private static final Object FUNCTIONS_SCOPE = new Object(), LINES_SCOPE = new Object();

	static final PerfStat.Table FUNCTION = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			return new PerfStat(((CommandFunction) key).getId().toString(), null, null, 0);
		}
	};
	static final PerfStat.Table BLOCK = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			BaseCommandBlock cb = (BaseCommandBlock) key;
			Vec3 p = cb.getPosition();
			String cmd = cb.getCommand();
			if (cmd != null && cmd.length() > 200) cmd = cmd.substring(0, 200);
			return new PerfStat(PerfTicks.dim(scope), (int) Math.floor(p.x) + " " + (int) Math.floor(p.y) + " " + (int) Math.floor(p.z), cmd, 0);
		}
	};
	/** Deep. key = a CommandFunction.Entry of a loaded function, or the entry class for calls queued at run time. */
	static final PerfStat.Table LINE = new PerfStat.Table() {
		@Override
		protected PerfStat create(Object scope, Object key) {
			Line l = index.get(key);
			if (l == null) return new PerfStat("(queued call)", "-1", key instanceof Class<?> c ? c.getSimpleName() : "?", -1);
			String text = String.valueOf(key);
			if (text.length() > 200) text = text.substring(0, 200);
			return new PerfStat(l.function, null, text, l.entry);
		}
	};

	private record Line(String function, int entry) {}

	private static Map<Object, Line> index = new IdentityHashMap<>();
	private static Object indexedLibrary, seenLibrary;
	private static int depth;

	private static boolean server() {
		return Thread.currentThread() == PerfEvents.serverThread();
	}

	// ── functions ──

	public static void functionStart(CommandFunction f) {
		PerfT2.seen(PerfT2.HOOK_FUNCTION);
		if (!PerfT2.functions || !server()) return;
		if (depth++ == 0) PerfTimer.push(f);
	}

	public static void functionEnd(CommandFunction f, int commands) {
		if (!PerfT2.functions || !server() || depth == 0) return;
		if (--depth != 0) return;
		long dt = PerfTimer.pop(f);
		if (dt < 0) return;
		PerfStat s = FUNCTION.get(FUNCTIONS_SCOPE, f);
		s.add(FUNCTION, dt, PerfTimer.lastSelf);
		s.x1 += Math.max(0, commands);
	}

	/** Deep: one queued command (ServerFunctionManager.QueuedCommand.execute). */
	public static void lineStart(Object queued) {
		PerfT2.seen(PerfT2.HOOK_FUNCTION_LINE);
		if (!PerfT2.deepFunctionLines || !server()) return;
		PerfTimer.push(queued);
	}

	public static void lineEnd(Object queued, CommandFunction.Entry entry) {
		if (!PerfT2.deepFunctionLines || !server()) return;
		long dt = PerfTimer.pop(queued);
		if (dt < 0 || entry == null) return;
		PerfT2.deepTimers++;
		if (indexedLibrary == null) reindex();
		Object key = index.containsKey(entry) ? entry : entry.getClass();
		LINE.get(LINES_SCOPE, key).add(LINE, dt, PerfTimer.lastSelf);
	}

	/** Entry -> function and entry number, from the loaded function library; rebuilt when /reload replaces it. */
	private static void reindex() {
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) return;
		ServerFunctionManager fm = server.getFunctions();
		Iterable<ResourceLocation> names = fm.getFunctionNames();
		if (names == indexedLibrary) return;
		Map<Object, Line> m = new IdentityHashMap<>();
		for (ResourceLocation id : names) {
			Optional<CommandFunction> f = fm.get(id);
			if (f.isEmpty()) continue;
			CommandFunction.Entry[] entries = f.get().getEntries();
			for (int i = 0; i < entries.length; i++) m.put(entries[i], new Line(id.toString(), i + 1));
		}
		index = m;
		indexedLibrary = names;
		LINE.clear();
	}

	// ── command blocks ──

	public static void commandBlockStart(BaseCommandBlock cb) {
		PerfT2.seen(PerfT2.HOOK_COMMAND_BLOCK);
		if (!PerfT2.commandBlocks || !server()) return;
		PerfTimer.push(cb);
	}

	public static void commandBlockEnd(BaseCommandBlock cb) {
		if (!PerfT2.commandBlocks || !server()) return;
		long dt = PerfTimer.pop(cb);
		if (dt < 0) return;
		Object dim = cb.getLevel() == null ? "?" : cb.getLevel().dimension();
		BLOCK.get(dim, cb).add(BLOCK, dt, PerfTimer.lastSelf);
	}

	// ── per second ──

	static void flush() {
		FUNCTION.flush(s -> {
			FunctionStats e = new FunctionStats();
			e.function = s.a;
			e.calls = s.calls;
			e.commands = s.x1;
			e.time = s.nanos;
			e.longest = s.longest;
			e.commit();
		});
		BLOCK.flush(s -> {
			CommandBlockStats e = new CommandBlockStats();
			e.dimension = s.a;
			e.position = s.b;
			e.command = s.c;
			e.calls = s.calls;
			e.time = s.nanos;
			e.longest = s.longest;
			e.commit();
		});
		LINE.flush(s -> {
			FunctionLine e = new FunctionLine();
			e.function = s.a;
			e.entry = s.n;
			e.command = s.c;
			e.calls = s.calls;
			e.time = s.nanos;
			e.longest = s.longest;
			e.commit();
		});
		// a /reload swaps the library: drop the old functions' keys, index again on the next deep line
		if (PerfT2.functions) {
			MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
			Object lib = server == null ? null : server.getFunctions().getFunctionNames();
			if (lib != seenLibrary) {
				if (seenLibrary != null) FUNCTION.clear();
				seenLibrary = lib;
			}
			if (lib != indexedLibrary) indexedLibrary = null;
		}
	}

	/** End of a server tick: an exception inside a function never ran the end hook. */
	static void tickEnded() {
		depth = 0;
	}

	static void clear() {
		FUNCTION.clear();
		BLOCK.clear();
		LINE.clear();
		index = new IdentityHashMap<>();
		indexedLibrary = null;
		seenLibrary = null;
		depth = 0;
	}
}
