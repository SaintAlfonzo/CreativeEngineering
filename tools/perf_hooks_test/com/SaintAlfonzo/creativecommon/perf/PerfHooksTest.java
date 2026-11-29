// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Headless checks of the T2 server tick hooks (feature_writeup/perf.md 3.8), run by tools/test_perf_hooks.sh on
 * creativeCommon's build/classes: nested timers and self time, the per-second tables, flags following a real JFR
 * recording, normal events written with ids, the deep level from a second recording (union with the main one, the
 * PerfLevel marks and cost), the Forge event bus wrapping (calls timed, unregister still works, late listeners
 * wrapped), and the cost of a hook with recording off. Mixin application and the SRG targets need the scratch server.
 */
public class PerfHooksTest {
	static int fails, checks;

	static void check(boolean ok, String what) {
		System.out.println((ok ? "ok   " : "FAIL ") + what);
		checks++;
		if (!ok) fails++;
	}

	public static class TestEvent extends Event {
		public TestEvent() {}
	}

	static ServerLevel level;
	static BlockState grass, observer;

	public static void main(String[] args) throws Exception {
		timers();
		tables();
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Field uf = Unsafe.class.getDeclaredField("theUnsafe");
		uf.setAccessible(true);
		level = (ServerLevel) ((Unsafe) uf.get(null)).allocateInstance(ServerLevel.class);
		Field dim = Level.class.getDeclaredField("dimension");
		dim.setAccessible(true);
		dim.set(level, Level.OVERWORLD);
		grass = Blocks.GRASS_BLOCK.defaultBlockState();
		observer = Blocks.OBSERVER.defaultBlockState();
		offCost();
		Path tmp = Files.createTempDirectory("perfhooks");
		recordings(tmp);
		listeners();
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static void spin(long nanos) {
		long end = System.nanoTime() + nanos;
		while (System.nanoTime() < end) Thread.onSpinWait();
	}

	static void timers() {
		Object a = new Object(), b = new Object(), orphan = new Object();
		PerfTimer.push(a);
		spin(200_000);
		PerfTimer.push(b);
		spin(300_000);
		long tb = PerfTimer.pop(b);
		check(tb >= 300_000 && PerfTimer.lastSelf == tb, "timer: inner total = self");
		PerfTimer.push(orphan); // its end never runs (canceled after our HEAD inject)
		long ta = PerfTimer.pop(a);
		check(ta >= 500_000 && PerfTimer.lastSelf <= ta - tb && PerfTimer.lastSelf >= 150_000, "timer: outer self leaves out the nested time");
		check(PerfTimer.depth() == 0, "timer: an orphan start is dropped when the outer key pops");
		check(PerfTimer.pop(orphan) == -1, "timer: an end without a start is ignored");
		PerfTimer.push(a);
		PerfTimer.reset();
		check(PerfTimer.depth() == 0, "timer: reset at the end of a tick");
	}

	static void tables() {
		PerfStat.Table t = new PerfStat.Table() {
			@Override
			protected PerfStat create(Object scope, Object key) {
				return new PerfStat(String.valueOf(scope), String.valueOf(key), null, 0);
			}
		};
		Object s1 = "dimA", k1 = "id1", k2 = "id2";
		t.get(s1, k1).add(t, 100, 80);
		t.get(s1, k1).add(t, 300, 300);
		t.get(s1, k2);
		t.get(s1, k1).count(t);
		List<long[]> out = new ArrayList<>();
		t.flush(st -> out.add(new long[]{st.calls, st.timed, st.nanos, st.self, st.longest, st.scaled(st.nanos)}));
		check(out.size() == 1 && out.get(0)[0] == 3 && out.get(0)[1] == 2 && out.get(0)[2] == 400 && out.get(0)[3] == 380
				&& out.get(0)[4] == 300 && out.get(0)[5] == 600, "table: totals per key, untimed calls scale the time, unused keys not written");
		out.clear();
		t.flush(st -> out.add(new long[]{st.calls}));
		check(out.isEmpty() && t.size() == 2, "table: reset after a flush, keys kept");
	}

	/** One server tick end with a second past since the last flush (PerfEvents refreshes once a second). */
	static void second() throws InterruptedException {
		Thread.sleep(1020);
		PerfEvents.endServerTick(null, null);
	}

	static void randomTick(BlockState s, BlockPos pos, long nanos) {
		PerfTicks.randomTickStart(pos, false);
		spin(nanos);
		PerfTicks.randomTickEnd(level, s, pos);
	}

	static void offCost() {
		PerfEvents.endServerTick(null, null); // sets the server thread
		check(!PerfT2.randomTicks && !PerfT2.deep, "flags off with no recording");
		BlockPos pos = new BlockPos(1, 2, 3);
		for (int i = 0; i < 2_000_000; i++) {
			PerfTicks.randomTickStart(pos, false);
			PerfTicks.randomTickEnd(level, grass, pos);
		}
		long t0 = System.nanoTime();
		int n = 20_000_000;
		for (int i = 0; i < n; i++) {
			PerfTicks.randomTickStart(pos, false);
			PerfTicks.randomTickEnd(level, grass, pos);
		}
		double ns = (System.nanoTime() - t0) / (double) n;
		System.out.printf("info recording off: %.2f ns per random tick (start + end hook)%n", ns);
		check(ns < 5, "recording off: a hook pair costs under 5 ns");
	}

	static void recordings(Path tmp) throws Exception {
		Recording main = new Recording();
		main.setName("ce");
		for (String n : new String[]{"RandomTickStats", "NeighborUpdateStats", "ScheduledTickStats", "PerfLevel", "RunConditions",
				"ListenerStats", "SpawnStats", "FunctionStats", "PathfindStats", "WeatherStats", "CommandBlockStats"}) {
			main.enable("creativecommon." + n).withThreshold(Duration.ZERO);
		}
		for (String n : PerfT2.deepEventNames()) main.disable(n);
		main.setToDisk(true);
		main.start();
		second();
		check(PerfT2.randomTicks && PerfT2.neighbors && PerfT2.listeners && !PerfT2.deep, "flags follow the recording: normal on, deep off");
		System.out.printf("info timer pair %.0f ns; budget %d ns of clock reads per hook kind and tick%n", PerfT2.TIMER_PAIR_NANOS, PerfT2.BUDGET_NANOS);
		// strides follow the calls per tick: 100000 listener-kind calls in one tick
		for (int i = 0; i < 100_000; i++) PerfT2.timeThis(PerfT2.K_LISTENER, false);
		second();
		double allowed = Math.max(1, PerfT2.BUDGET_NANOS / PerfT2.TIMER_PAIR_NANOS);
		int want = 1;
		while (want < 1024 && 100_000 / want > allowed) want <<= 1;
		check(PerfT2.MASKS[PerfT2.K_LISTENER] + 1 == want && PerfT2.MASKS[PerfT2.K_GOAL] == 0,
				"stride from the last second's calls: listeners 1/" + (PerfT2.MASKS[PerfT2.K_LISTENER] + 1) + " (" + PerfT2.strideText() + ")");
		PerfT2.MASKS[PerfT2.K_RANDOM] = 15; // as after a second of many random ticks
		PerfT2.COUNTERS[PerfT2.K_RANDOM] = 15; // the next random tick is a timed one
		// normal: a random tick with a neighbor update nested inside, a fast random tick
		BlockPos p1 = new BlockPos(10, 64, -3), p2 = new BlockPos(11, 64, -3), p3 = new BlockPos(0, 70, 0);
		PerfTicks.randomTickStart(p1, false);
		spin(200_000);
		PerfTicks.neighborStart(level, p2);
		spin(400_000);
		PerfTicks.neighborEnd(level, observer, p2);
		PerfTicks.randomTickEnd(level, grass, p1);
		randomTick(grass, p3, 10_000);
		long nanoPair = 0;
		{
			BlockPos p = new BlockPos(5, 5, 5);
			int n = 1_000_000;
			long t0 = System.nanoTime();
			for (int i = 0; i < n; i++) {
				PerfTicks.randomTickStart(p, false);
				PerfTicks.randomTickEnd(level, grass, p);
			}
			nanoPair = (System.nanoTime() - t0) / n;
			System.out.printf("info normal level: about %d ns per random tick hook pair (stride timing, table lookup)%n", nanoPair);
			check(nanoPair < Math.max(300, 3 * PerfT2.TIMER_PAIR_NANOS / 16 + 100), "normal level at stride 1/16: hook cost follows the stride");
		}
		// deep: a second recording; JFR records the union, so the main recording gets the deep events
		String msg = PerfT2.startDeep(30, tmp);
		check(msg.contains("running recording"), "deep: started next to the main recording (" + msg + ")");
		second();
		check(PerfT2.deep && PerfT2.deepRandomTicks && PerfT2.goals, "deep flags on within a second");
		randomTick(grass, new BlockPos(7, 65, 8), 800_000);
		PerfT2.deepTimers += 1000;
		PerfT2.tickStarted();
		spin(2_000_000);
		PerfT2.tickEnded();
		check(PerfT2.stopDeep(), "deep: stopped");
		second();
		check(!PerfT2.deep, "deep flags off after the deep recording stops");
		second();
		Path out = tmp.resolve("main.jfr");
		main.dump(out);
		main.close();
		List<RecordedEvent> ev = RecordingFile.readAllEvents(out);
		RecordedEvent grassRow = null, obs = null, slow = null, deepEnd = null, deepStart = null, normal = null;
		long grassCalls = 0;
		for (RecordedEvent e : ev) {
			String t = e.getEventType().getName();
			if (t.equals("creativecommon.RandomTickStats") && "minecraft:grass_block".equals(e.getString("id"))) {
				grassCalls += e.getLong("calls");
				if (grassRow == null) grassRow = e;
			}
			if (t.equals("creativecommon.NeighborUpdateStats")) obs = e;
			if (t.equals("creativecommon.RandomTickSlow")) slow = e;
			if (t.equals("creativecommon.PerfLevel")) {
				String lv = e.getString("level");
				if ("deep".equals(lv)) deepEnd = e;
				if ("deep-start".equals(lv)) deepStart = e;
				if ("normal".equals(lv)) normal = e;
			}
		}
		check(grassRow != null && "minecraft:overworld".equals(grassRow.getString("dimension")) && "block".equals(grassRow.getString("kind")),
				"RandomTickStats: id, dimension and kind");
		check(grassCalls == 1_000_003, "RandomTickStats: every call counted (" + grassCalls + ")");
		check(grassRow != null && grassRow.getDuration("self").toNanos() < grassRow.getDuration("time").toNanos()
				&& grassRow.getDuration("longest").toNanos() >= 600_000, "RandomTickStats: self leaves out the nested neighbor update");
		check(obs != null && "minecraft:observer".equals(obs.getString("id")) && obs.getDuration("time").toNanos() >= 400_000,
				"NeighborUpdateStats: receiving block and time");
		check(slow != null && slow.getInt("x") == 7 && slow.getInt("y") == 65 && slow.getDuration("tickTime").toNanos() >= 800_000,
				"deep: slow random tick with its position, in the main recording (union of settings)");
		check(normal != null, "PerfLevel normal mark when the recording is first seen");
		check(deepStart != null && deepStart.getLong("until") > 0, "PerfLevel deep-start with the planned end");
		check(deepEnd != null && deepEnd.getDuration().toMillis() >= 900 && deepEnd.getDouble("deepCostPct") > 0,
				"PerfLevel deep window: start, duration and a cost estimate (" + (deepEnd == null ? "-" : deepEnd.getDouble("deepCostPct")) + "%)");
		// no recording -> flags off again
		second();
		check(!PerfT2.randomTicks && !PerfT2.listeners, "flags off after the recording closes");
	}

	static void listeners() throws Exception {
		// names of ASM handlers (@SubscribeEvent methods): static ones print the Class, instance ones the object
		net.minecraftforge.eventbus.api.IEventListener asmStatic = new net.minecraftforge.eventbus.api.IEventListener() {
			public void invoke(Event e) {}
			public String toString() { return "ASM: class com.example.modx.Handler onTick(Lnet/minecraftforge/event/TickEvent$ServerTickEvent;)V"; }
		};
		net.minecraftforge.eventbus.api.IEventListener asmObj = new net.minecraftforge.eventbus.api.IEventListener() {
			public void invoke(Event e) {}
			public String toString() { return "ASM: com.example.modx.Handler@1a2b3c onJoin(Lnet/minecraftforge/event/Foo;)V"; }
		};
		check(PerfListeners.name(String.class, asmStatic).equals("java.lang.String#onTick")
				&& PerfListeners.name("x", asmObj).equals("java.lang.String#onJoin"), "listener names: target class and method of ASM handlers");
		IEventBus bus = BusBuilder.builder().build();
		int[] a = {0}, b = {0};
		Consumer<TestEvent> la = e -> {
			a[0]++;
			spin(3_000_000);
		};
		Consumer<TestEvent> lb = e -> b[0]++;
		bus.addListener(EventPriority.NORMAL, false, TestEvent.class, la);
		Recording r = new Recording();
		r.enable("creativecommon.ListenerStats").withThreshold(Duration.ZERO);
		r.enable("creativecommon.ListenerSlow").withThreshold(Duration.ZERO).withStackTrace();
		r.setToDisk(true);
		r.start();
		second();
		check(PerfT2.listeners && PerfT2.deepListeners, "listener flags on");
		PerfListeners.forceRescan();
		PerfListeners.scan(bus);
		check(PerfListeners.wrappedCount() == 1, "bus: one listener wrapped (" + PerfListeners.status() + ")");
		bus.post(new TestEvent());
		bus.post(new TestEvent());
		check(a[0] == 2, "bus: a wrapped listener runs once per post");
		bus.addListener(EventPriority.HIGH, false, TestEvent.class, lb);
		PerfListeners.scan(bus);
		check(PerfListeners.wrappedCount() == 2, "bus: a listener added later is wrapped by the next scan");
		bus.post(new TestEvent());
		check(a[0] == 3 && b[0] == 1, "bus: both run after the rescan");
		bus.unregister(la);
		bus.post(new TestEvent());
		check(a[0] == 3 && b[0] == 2, "bus: unregistering a wrapped listener still removes it");
		PerfListeners.flush();
		Path out = Files.createTempFile("perfbus", ".jfr");
		r.dump(out);
		r.close();
		long calls = 0;
		RecordedEvent slow = null;
		for (RecordedEvent e : RecordingFile.readAllEvents(out)) {
			if (e.getEventType().getName().equals("creativecommon.ListenerStats") && e.getString("event").endsWith("TestEvent")) {
				calls += e.getLong("calls");
				check(e.getString("listener").contains("PerfHooksTest (lambda)"), "ListenerStats names the listener's class: " + e.getString("listener"));
			}
			if (e.getEventType().getName().equals("creativecommon.ListenerSlow")) slow = e;
		}
		check(calls == 5, "ListenerStats: every timed call (" + calls + ")");
		check(slow != null && slow.getStackTrace() != null && slow.getDuration("callTime").toNanos() >= 3_000_000,
				"ListenerSlow: a slow call with its stack");
		Files.deleteIfExists(out);
	}
}
