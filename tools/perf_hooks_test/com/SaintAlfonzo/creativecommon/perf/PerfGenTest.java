// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseRouter;
import net.minecraft.world.level.levelgen.RandomState;

import java.lang.reflect.RecordComponent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Headless checks of the T3 world generation and lighting hooks (feature_writeup/perf.md 3.10), run by
 * tools/test_perf_gen.sh on creativeCommon's build/classes with a real JFR recording: the thread-safe tables (several
 * threads on one id), per-id strides and scaling, flags following the recording, biome lookups counted at the
 * outermost call only, light batches with the block and sky passes apart, nested noise parts with self times, the
 * density function spike (the names exist in the noise settings and are gone from the router RandomState builds, so
 * wrapping must happen while it is built) and the timed wrapper returning the same values, and the cost with
 * recording off. The mixins and their SRG targets need a live server (SQ-PF rows).
 */
public class PerfGenTest {
	static int fails, checks;

	static void check(boolean ok, String what) {
		System.out.println((ok ? "ok   " : "FAIL ") + what);
		checks++;
		if (!ok) fails++;
	}

	static void spin(long nanos) {
		long end = System.nanoTime() + nanos;
		while (System.nanoTime() < end) Thread.onSpinWait();
	}

	static final String[] NORMAL = {"ChunkStatusStats", "ChunkQueueStats", "FeatureStats", "CarverStats", "StructureStats",
			"SurfaceStats", "BiomeLookupStats", "LightStats"};
	static final String[] DEEP = {"NoiseRouterStats", "DensityFunctionStats", "LightCause"};

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		Path tmp = Files.createTempDirectory("perfgen");

		// ── off: flags false, a hook pair is one flag read each ──
		PerfGen.refresh();
		check(!PerfGen.biomes && !PerfGen.light && !PerfGen.deepNoise, "no recording: every T3 flag off");
		Object src = new Object();
		// the fastest of 20 short batches: other programs slow some of them, a slow hook slows all of them
		double offNs = Double.MAX_VALUE;
		for (int batch = 0; batch < 20; batch++) {
			long t0 = System.nanoTime();
			for (int i = 0; i < 100_000; i++) {
				PerfGen.biomeStart(src);
				PerfGen.biomeEnd(src);
			}
			offNs = Math.min(offNs, (System.nanoTime() - t0) / 100_000.0);
		}
		System.out.println(String.format("info biome hook pair with recording off: %.1f ns", offNs));
		check(offNs < 50, "recording off: a hook pair costs a flag read (under 50 ns)");

		// ── tables: several threads on one id ──
		PerfGenStat.Table table = new PerfGenStat.Table() {
			@Override
			protected String[] names(Object scope, Object key, Object ctx) {
				return new String[] {"dim", String.valueOf(key)};
			}
		};
		Object scope = new Object(), key = "minecraft:test";
		List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			Thread t = new Thread(() -> {
				for (int k = 0; k < 50_000; k++) table.get(scope, key, null).count();
			});
			threads.add(t);
			t.start();
		}
		for (Thread t : threads) t.join();
		long[] got = new long[2];
		table.flush((s, t) -> {
			got[0] += t.calls;
			got[1]++;
		});
		check(got[0] == 200_000 && got[1] == 1 && table.size() == 1, "4 threads x 50000 calls on one id: one entry, every call counted");
		got[0] = 0;
		table.flush((s, t) -> got[0] += t.calls);
		check(got[0] == 0, "a flush resets the entry");

		// ── strides: per-id counter, scaled times ──
		long[] calls = new long[6];
		calls[PerfGen.K_FEATURE] = 1_000_000;
		PerfGen.strides(calls, 2400);
		int stride = PerfGen.MASKS[PerfGen.K_FEATURE] + 1;
		check(stride > 1 && PerfGen.MASKS[PerfGen.K_BIOME] == 0, "1e6 feature calls/s with a 2.4 us clock: stride " + stride + ", idle kinds time every call");
		PerfGenStat a = new PerfGenStat("a", "", ""), b = new PerfGenStat("b", "", "");
		int ta = 0, tb = 0;
		for (int i = 0; i < stride * 8; i++) {
			if (PerfGen.timeThis(a, PerfGen.K_FEATURE)) ta++;
			if (i % 2 == 0 && PerfGen.timeThis(b, PerfGen.K_FEATURE)) tb++;
		}
		check(ta == 8 && tb == 4, "per-id counters: each id timed once per stride of its own calls (a " + ta + ", b " + tb + ")");
		check(PerfGenStat.scale(100, 64, 4) == 1600 && PerfGenStat.scale(100, 4, 4) == 100, "times scaled to every call");
		PerfGen.strides(new long[6], 2400);

		// ── a recording with every T3 event: flags on, events written ──
		Recording rec = new Recording();
		for (String n : NORMAL) rec.enable("creativecommon." + n).withThreshold(Duration.ZERO);
		for (String n : DEEP) rec.enable("creativecommon." + n).withThreshold(Duration.ZERO);
		rec.start();
		PerfGen.flush();
		check(PerfGen.status && PerfGen.features && PerfGen.biomes && PerfGen.light && PerfGen.deepNoise && PerfGen.deepDensity
				&& PerfGen.deepLight, "flags follow the recording (normal and deep)");

		// biome lookups: a wrapping source calling the vanilla one counts once
		Object outer = new StringBuilder(), inner = new Object();
		for (int i = 0; i < 10; i++) {
			PerfGen.biomeStart(outer);
			PerfGen.biomeStart(inner);
			spin(20_000);
			PerfGen.biomeEnd(inner);
			PerfGen.biomeEnd(outer);
		}

		// light: one batch with a block and a sky pass, three tasks
		Object engine = new Object(), blockLayer = new Object(), skyLayer = new Object();
		PerfLight.task(engine);
		PerfLight.task(engine);
		PerfLight.task(engine);
		PerfLight.batchStart(engine);
		spin(200_000);
		PerfLight.layerStart(blockLayer);
		spin(1_000_000);
		PerfLight.layerEnd(blockLayer, false);
		PerfLight.layerStart(skyLayer);
		spin(2_000_000);
		PerfLight.layerEnd(skyLayer, true);
		PerfLight.batchEnd(engine);
		PerfLight.layerStart(skyLayer); // outside a batch (a client light engine): not counted
		PerfLight.layerEnd(skyLayer, true);
		check(PerfLight.queued(engine) == 0, "queue length of an unknown engine reads 0");

		// noise parts: block state with the aquifer inside, self time without it
		for (int i = 0; i < 5; i++) {
			PerfDensity.partStart(PerfDensity.PART_STATE);
			spin(300_000);
			PerfDensity.partStart(PerfDensity.PART_AQUIFER);
			spin(700_000);
			PerfDensity.partEnd(PerfDensity.PART_AQUIFER);
			PerfDensity.partEnd(PerfDensity.PART_STATE);
		}

		// ── the density function spike ──
		NoiseGeneratorSettings settings = BuiltinRegistries.NOISE_GENERATOR_SETTINGS.getOrThrow(NoiseGeneratorSettings.OVERWORLD);
		List<String> before = new ArrayList<>();
		List<Holder<DensityFunction>> refs = new ArrayList<>();
		walk(settings.noiseRouter(), before, refs, Collections.newSetFromMap(new IdentityHashMap<>()), 0);
		RandomState rs = RandomState.create(settings, BuiltinRegistries.NOISE, 12345L);
		List<String> after = new ArrayList<>();
		walk(rs.router(), after, new ArrayList<>(), Collections.newSetFromMap(new IdentityHashMap<>()), 0);
		System.out.println("info named density functions in the overworld noise settings: " + before.size() + ", e.g. "
				+ before.subList(0, Math.min(4, before.size())));
		check(before.size() >= 10, "spike: the noise settings name their density functions (registry references)");
		check(after.isEmpty(), "spike: the router RandomState builds (once per level, at load) has no names left -> wrapping is a launch switch");

		System.clearProperty(PerfGen.DENSITY_PROPERTY);
		rec.disable("creativecommon.DensityFunctionStats");
		DensityFunction.Visitor id = f -> f;
		check(PerfDensity.visitor(id) == id, "switch off: RandomState's visitor is left alone");
		rec.enable("creativecommon.DensityFunctionStats").withThreshold(Duration.ZERO);
		System.setProperty(PerfGen.DENSITY_PROPERTY, "true");
		DensityFunction.Visitor named = PerfDensity.visitor(id);
		check(named instanceof PerfDensity.NamedVisitor, "switch on: the visitor is marked");
		Holder<DensityFunction> ref = refs.get(0);
		DensityFunction w = PerfDensity.mapHolder(ref, named);
		String refName = ref.unwrapKey().get().location().toString();
		check(w instanceof PerfDensity.Timed t && t.name.equals(refName), "HolderHolder under the marked visitor comes back timed as " + refName);
		long splineRefs = before.stream().filter(n -> n.startsWith("spline:")).count();
		Holder<DensityFunction> cref = refs.get(refs.size() - 1);
		DensityFunctions.Spline.Coordinate co = PerfDensity.mapCoordinate(cref, named);
		check(splineRefs > 0 && co != null && co.function().value() instanceof PerfDensity.Timed,
				"spline coordinates (" + splineRefs + " named) are wrapped the same way");
		check(PerfDensity.mapHolder(ref, id) == null && PerfDensity.mapHolder(Holder.direct(DensityFunctions.zero()), named) == null,
				"any other visitor, or a direct holder: vanilla runs");

		DensityFunction cont = rs.router().continents();
		PerfDensity.Timed timed = PerfDensity.wrap("test:continents", cont);
		boolean same = true;
		List<DensityFunction.FunctionContext> pts = new ArrayList<>();
		for (int i = 0; i < 64; i++) pts.add(new DensityFunction.SinglePointContext(i * 97 - 3000, (i % 7) * 16 - 32, i * 131 - 2000));
		for (DensityFunction.FunctionContext p : pts) same &= Double.compare(cont.compute(p), timed.compute(p)) == 0;
		check(same && timed.minValue() == cont.minValue() && timed.maxValue() == cont.maxValue(), "timed wrapper: same values, min and max");
		double[] x = new double[pts.size()], y = new double[pts.size()];
		DensityFunction.ContextProvider prov = new DensityFunction.ContextProvider() {
			@Override
			public DensityFunction.FunctionContext forIndex(int i) {
				return pts.get(i);
			}

			@Override
			public void fillAllDirectly(double[] values, DensityFunction f) {
				for (int i = 0; i < values.length; i++) values[i] = f.compute(pts.get(i));
			}
		};
		cont.fillArray(x, prov);
		timed.fillArray(y, prov);
		boolean fillSame = true;
		for (int i = 0; i < x.length; i++) fillSame &= Double.compare(x[i], y[i]) == 0;
		check(fillSame, "timed wrapper: fillArray delegates (same values)");
		AtomicInteger visited = new AtomicInteger();
		DensityFunction remapped = timed.mapAll(f -> {
			visited.incrementAndGet();
			return f;
		});
		check(remapped instanceof PerfDensity.Timed r2 && r2.name.equals("test:continents") && visited.get() > 1,
				"mapAll (NoiseChunk's wrap) keeps the wrapper and maps what is inside");

		PerfGen.flush();
		Path out = tmp.resolve("t3.jfr");
		rec.dump(out);
		rec.stop();
		rec.close();
		List<RecordedEvent> ev = RecordingFile.readAllEvents(out);

		long biomeCalls = 0;
		String biomeSource = "";
		for (RecordedEvent e : of(ev, "BiomeLookupStats")) {
			biomeCalls += e.getLong("calls");
			biomeSource = e.getString("source");
		}
		check(biomeCalls == 10 && biomeSource.equals("java.lang.StringBuilder"), "biome lookups: 10 outermost calls of the wrapping source only (" + biomeCalls + ", " + biomeSource + ")");
		List<RecordedEvent> le = of(ev, "LightStats");
		check(le.size() == 1, "one LightStats row for the engine");
		if (!le.isEmpty()) {
			RecordedEvent e = le.get(0);
			long block = e.getDuration("blockTime").toNanos(), sky = e.getDuration("skyTime").toNanos(), time = e.getDuration("time").toNanos();
			check(e.getLong("batches") == 1 && e.getLong("tasks") == 3, "light: 1 batch, 3 tasks");
			check(block >= 1_000_000 && sky >= 2_000_000 && time >= block + sky + 200_000,
					"light: block and sky passes apart, the batch includes both (" + block / 1000 + " / " + sky / 1000 + " / " + time / 1000 + " us)");
		}
		RecordedEvent state = null, aq = null;
		for (RecordedEvent e : of(ev, "NoiseRouterStats")) {
			if (e.getString("part").startsWith("block states")) state = e;
			if (e.getString("part").startsWith("aquifer")) aq = e;
		}
		check(state != null && aq != null && state.getLong("calls") == 5 && aq.getLong("calls") == 5, "noise parts: 5 block states, 5 aquifer calls");
		if (state != null && aq != null) {
			long st = state.getDuration("time").toNanos(), ss = state.getDuration("self").toNanos(), at = aq.getDuration("time").toNanos();
			// against each other, not a clock limit: a busy machine stretches any of the three
			check(st >= 5_000_000 && ss >= 1_500_000 && at >= 3_500_000 && Math.abs(st - at - ss) < 200_000,
					"noise parts: block state self time leaves out the aquifer inside (" + ss / 1000 + " of " + st / 1000 + " us)");
		}
		long dfCalls = 0, dfValues = 0;
		for (RecordedEvent e : of(ev, "DensityFunctionStats")) {
			if (!e.getString("function").equals("test:continents")) continue;
			if (e.getString("kind").equals("compute")) dfCalls += e.getLong("calls");
			else dfValues += e.getLong("values");
		}
		check(dfCalls == 64 && dfValues == 64, "named density function: 64 compute calls, one fill of 64 values");
		System.clearProperty(PerfGen.DENSITY_PROPERTY);

		PerfGen.refresh();
		check(!PerfGen.biomes && !PerfGen.deepNoise, "recording stopped: flags off again");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED of " + checks);
		System.exit(fails == 0 ? 0 : 1);
	}

	static List<RecordedEvent> of(List<RecordedEvent> ev, String name) {
		List<RecordedEvent> out = new ArrayList<>();
		for (RecordedEvent e : ev) if (e.getEventType().getName().equals("creativecommon." + name)) out.add(e);
		return out;
	}

	/** Every registry-referenced density function reachable from a router or function, by reflection over records. */
	@SuppressWarnings("unchecked")
	static void walk(Object o, List<String> names, List<Holder<DensityFunction>> refs, Set<Object> seen, int depth) throws Exception {
		if (o == null || depth > 200 || !seen.add(o)) return;
		if (o instanceof DensityFunctions.HolderHolder hh) {
			Holder<DensityFunction> h = hh.function();
			if (h instanceof Holder.Reference<?> r && r.unwrapKey().isPresent()) {
				names.add(r.unwrapKey().get().location().toString());
				refs.add(h);
			}
			walk(h.value(), names, refs, seen, depth + 1);
			return;
		}
		if (o instanceof DensityFunctions.Spline.Coordinate co) {
			Holder<DensityFunction> h = co.function();
			if (h instanceof Holder.Reference<?> r && r.unwrapKey().isPresent()) names.add("spline:" + r.unwrapKey().get().location());
			walk(h.value(), names, refs, seen, depth + 1);
			return;
		}
		if (o instanceof Holder<?> h) {
			if (h.isBound()) walk(h.value(), names, refs, seen, depth + 1);
			return;
		}
		if (o instanceof Optional<?> opt) {
			if (opt.isPresent()) walk(opt.get(), names, refs, seen, depth + 1);
			return;
		}
		if (o instanceof Iterable<?> it) {
			for (Object x : it) walk(x, names, refs, seen, depth + 1);
			return;
		}
		Class<?> c = o.getClass();
		if (!c.isRecord() && !(o instanceof NoiseRouter)) return;
		for (RecordComponent rc : c.getRecordComponents()) {
			if (rc.getType().isPrimitive() || rc.getType() == String.class) continue;
			var acc = rc.getAccessor();
			acc.setAccessible(true);
			walk(acc.invoke(o), names, refs, seen, depth + 1);
		}
	}
}
