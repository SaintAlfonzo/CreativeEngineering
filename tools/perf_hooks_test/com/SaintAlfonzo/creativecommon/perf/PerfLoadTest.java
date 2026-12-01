// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/**
 * Headless checks of the T5 loading hooks (feature_writeup/perf.md 3.9), run by tools/test_perf_hooks.sh on
 * creativeCommon's build/classes with a real JFR recording: stage marks (once-only stages, world numbers), reload
 * listener executors timed per listener and written when the reload is done, KubeJS script events, a saved-data read
 * with its data fixer time split into vanilla and hooks and the hooking mixin named, data fix totals per type, JEI
 * steps, plugins and filter parts (stride scaling), and that everything passes through untouched with recording off.
 * The mixins and their SRG targets need a live client or server (SQ-PF rows).
 */
public class PerfLoadTest {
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

	/**
	 * Stands in for NbtUtils: a class with merged handlers as Mixin leaves them (@MixinMerged can only be written by
	 * Mixin, so ASM builds it): one from a data fixer mixin (DataFixer parameter), one that is not, and our own.
	 */
	static Class<?> fakeNbtUtils() throws Exception {
		ClassWriter cw = new ClassWriter(0);
		cw.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, "FakeNbtUtils", null, "java/lang/Object", null);
		String[][] m = {{"handler$zza000$updateDataWithFixers", "(Lcom/mojang/datafixers/DataFixer;Ljava/lang/Object;)V",
				"com.railwayteam.railways.mixin.NbtUtilsMixin"},
				{"handler$zzb000$readState", "(Ljava/lang/Object;)V", "com.example.other.ReadStateMixin"},
				{"handler$zzc000$perf", "(Lcom/mojang/datafixers/DataFixer;)V", "com.SaintAlfonzo.creativecommon.mixin.DataFixVanillaPerfMixin"}};
		for (String[] x : m) {
			MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, x[0], x[1], null, null);
			AnnotationVisitor av = mv.visitAnnotation("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;", true);
			av.visit("mixin", x[2]);
			av.visit("priority", 1000);
			av.visitEnd();
			mv.visitCode();
			mv.visitInsn(Opcodes.RETURN);
			mv.visitMaxs(0, 2);
			mv.visitEnd();
		}
		cw.visitEnd();
		byte[] bytes = cw.toByteArray();
		ClassLoader cl = new ClassLoader(PerfLoadTest.class.getClassLoader()) {
			@Override
			protected Class<?> findClass(String name) throws ClassNotFoundException {
				if (name.equals("FakeNbtUtils")) return defineClass(name, bytes, 0, bytes.length);
				throw new ClassNotFoundException(name);
			}
		};
		return Class.forName("FakeNbtUtils", true, cl);
	}

	public static class Listener {
		public String getName() {
			return "test listener";
		}
	}

	enum FixType { SAVED_DATA, CHUNK }

	public static void main(String[] args) throws Exception {
		offPath();
		Recording r = new Recording();
		for (String n : new String[]{"LoadStage", "ReloadListener", "ScriptLoad", "SavedDataRead", "DataFixStats", "JeiStage", "JeiFilterPart"})
			r.enable("creativecommon." + n).withThreshold(Duration.ZERO);
		r.setToDisk(true);
		r.start();

		// stages
		PerfLoad.stageOnce("mods constructing", "client");
		PerfLoad.stageOnce("mods constructing", "client");
		PerfLoad.worldOpened("client");
		PerfLoad.stage("server started", "client");

		// a reload with two listeners: prepare tasks on a worker, apply tasks inline
		Executor worker = cmd -> {
			Thread t = new Thread(cmd);
			t.start();
			try {
				t.join();
			} catch (InterruptedException e) {
				throw new RuntimeException(e);
			}
		};
		Executor game = Runnable::run;
		Listener a = new Listener();
		Object b = new Object();
		Executor pa = PerfLoad.prepareExecutor(a, a.getName(), worker), aa = PerfLoad.applyExecutor(a, a.getName(), game);
		Executor pb = PerfLoad.prepareExecutor(b, null, worker), ab = PerfLoad.applyExecutor(b, null, game);
		CompletableFuture<Void> done = new CompletableFuture<>();
		PerfLoad.reloadCreated(done);
		pa.execute(() -> spin(4_000_000));
		pa.execute(() -> spin(1_000_000));
		aa.execute(() -> spin(2_000_000));
		pb.execute(() -> {});
		ab.execute(() -> {});
		done.complete(null);

		// a KubeJS script file
		PerfLoad.scriptLoaded("server", "kubejs", "server_scripts/recipes.js", 7_000_000L, false);

		// a saved-data read: 2 ms vanilla fixer, 20 ms in the hooks around it, 1 ms read
		PerfLoad.fixerHost = fakeNbtUtils();
		PerfLoad.savedStart("ip_reservoirs/r1");
		spin(1_000_000);
		PerfLoad.fixCall(FixType.SAVED_DATA, 1343, 3120);
		PerfLoad.vanillaStart();
		spin(2_000_000);
		PerfLoad.vanillaEnd();
		spin(20_000_000);
		PerfLoad.fixReturned();
		PerfLoad.savedEnd("ip_reservoirs/r1");
		// a chunk fix outside a saved-data read, already current
		PerfLoad.fixCall(FixType.CHUNK, 3120, 3120);
		PerfLoad.fixReturned();
		PerfLoad.flushFixes();

		// JEI: a filter build with parts, then plugins
		Object timer = new Object();
		PerfLoad.jeiTimerStart(timer, "Building ingredient filter");
		for (int i = 0; i < 64; i++) {
			boolean timed = PerfLoad.partStart('#');
			if (timed) spin(50_000);
			PerfLoad.partEnd('#', 3);
			PerfLoad.partStart('@');
			PerfLoad.partEnd('@', 1);
		}
		PerfLoad.jeiTimerStop(timer);
		check(!PerfLoad.partStart('#'), "filter parts: no timing after the filter step closed");
		List<String> called = new ArrayList<>();
		Consumer<String> plugins = PerfLoad.jeiPlugins("Registering recipes", p -> {
			called.add(p);
			spin(1_000_000);
		}, p -> "test:" + p);
		plugins.accept("one");
		plugins.accept("two");
		check(called.size() == 2, "plugins: the wrapped function runs once per plugin");

		Path out = Files.createTempFile("perfload", ".jfr");
		r.dump(out);
		r.close();
		List<RecordedEvent> ev = RecordingFile.readAllEvents(out);
		Files.deleteIfExists(out);

		List<RecordedEvent> stages = of(ev, "LoadStage");
		check(stages.size() == 3, "stages: a once-only stage is written once (" + stages.size() + " stages)");
		RecordedEvent open = stages.stream().filter(e -> e.getString("stage").equals("world open")).findFirst().orElse(null);
		check(open != null && open.getInt("world") == 1 && open.getDuration("sinceJvmStart").toMillis() > 0,
				"stages: world open numbered 1, time since JVM start");

		List<RecordedEvent> rl = of(ev, "ReloadListener");
		RecordedEvent la = rl.stream().filter(e -> e.getString("listener").equals("test listener")).findFirst().orElse(null);
		RecordedEvent lb = rl.stream().filter(e -> e.getString("listener").equals("java.lang.Object")).findFirst().orElse(null);
		check(rl.size() == 2 && la != null && lb != null, "reload: one event per listener, named (or the class)");
		check(la != null && la.getDuration("prepare").toNanos() >= 5_000_000 && la.getInt("prepareTasks") == 2
				&& la.getDuration("apply").toNanos() >= 2_000_000 && la.getInt("applyTasks") == 1 && la.getInt("listeners") == 2,
				"reload: prepare and apply time and tasks per listener");
		check(la != null && la.getString("kind").equals("data packs") && la.getInt("reload") == lb.getInt("reload"),
				"reload: kind and reload number");

		List<RecordedEvent> sc = of(ev, "ScriptLoad");
		check(sc.size() == 1 && sc.get(0).getString("file").equals("server_scripts/recipes.js")
				&& sc.get(0).getDuration("time").toMillis() == 7, "script: file and time");

		List<RecordedEvent> sd = of(ev, "SavedDataRead");
		RecordedEvent s = sd.isEmpty() ? null : sd.get(0);
		check(sd.size() == 1 && s.getString("id").equals("ip_reservoirs/r1"), "saved data: one event with the id");
		// lower bounds from the spins; the upper bound on read time only has to catch the 20 ms fix leaking into it (a busy
		// machine preempts the spins)
		check(s != null && s.getDuration("vanillaFixTime").toNanos() >= 2_000_000
				&& s.getDuration("fixTime").toNanos() - s.getDuration("vanillaFixTime").toNanos() >= 20_000_000
				&& s.getDuration("readTime").toNanos() >= 1_000_000 && s.getDuration("readTime").toNanos() < 15_000_000,
				"saved data: fix time with the vanilla part apart, read time without the fix");
		check(s != null && s.getInt("fromVersion") == 1343 && s.getInt("toVersion") == 3120, "saved data: versions");
		check(s != null && s.getString("fixers").equals("com.railwayteam.railways.mixin.NbtUtilsMixin"),
				"saved data: the data fixer mixin named, other and own mixins left out (" + (s == null ? "" : s.getString("fixers")) + ")");

		List<RecordedEvent> df = of(ev, "DataFixStats");
		RecordedEvent dsd = df.stream().filter(e -> e.getString("fixType").equals("SAVED_DATA")).findFirst().orElse(null);
		RecordedEvent dch = df.stream().filter(e -> e.getString("fixType").equals("CHUNK")).findFirst().orElse(null);
		check(dsd != null && dsd.getLong("calls") == 1 && dsd.getLong("upgraded") == 1 && dch != null && dch.getLong("upgraded") == 0,
				"data fixes: totals per type, upgraded counted");

		List<RecordedEvent> js = of(ev, "JeiStage");
		check(js.stream().anyMatch(e -> e.getString("stage").equals("Building ingredient filter") && e.getString("plugin").isEmpty()),
				"JEI: a LoggedTimer step");
		check(js.stream().filter(e -> e.getString("stage").equals("Registering recipes") && e.getString("plugin").startsWith("test:")
				&& e.getDuration("time").toNanos() >= 1_000_000).count() == 2, "JEI: one event per plugin with its uid");
		List<RecordedEvent> fp = of(ev, "JeiFilterPart");
		RecordedEvent tip = fp.stream().filter(e -> e.getString("prefix").equals("#")).findFirst().orElse(null);
		check(tip != null && tip.getString("part").equals("tooltip") && tip.getLong("calls") == 64 && tip.getLong("strings") == 192,
				"JEI filter: tooltip part counted (calls, strings)");
		long timed = tip == null ? 0 : tip.getLong("timed");
		check(tip != null && timed > 0 && timed <= 64 && tip.getDuration("time").toNanos() >= 64L * 50_000 * 9 / 10,
				"JEI filter: timed " + timed + " of 64 (stride per prefix on a slow clock), time scaled to all calls");
		check(fp.stream().anyMatch(e -> e.getString("part").equals("mod name")), "JEI filter: mod name part");

		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static List<RecordedEvent> of(List<RecordedEvent> ev, String name) {
		List<RecordedEvent> out = new ArrayList<>();
		for (RecordedEvent e : ev) if (e.getEventType().getName().equals("creativecommon." + name)) out.add(e);
		return out;
	}

	/** With no recording, every hook passes its input through and the JEI parts stay off. */
	static void offPath() {
		Executor ex = Runnable::run;
		Object l = new Object();
		check(PerfLoad.prepareExecutor(l, "x", ex) == ex && PerfLoad.applyExecutor(l, "x", ex) == ex,
				"recording off: reload executors passed through");
		Consumer<String> c = s -> {};
		check(PerfLoad.jeiPlugins("t", c, s -> s) == c, "recording off: JEI plugin function passed through");
		PerfLoad.jeiTimerStart(new Object(), "Building ingredient filter");
		check(!PerfLoad.partStart('#'), "recording off: no filter part timing");
		long t0 = System.nanoTime();
		for (int i = 0; i < 1_000_000; i++) {
			PerfLoad.fixCall(FixType.CHUNK, 1, 2);
			PerfLoad.fixReturned();
		}
		double ns = (System.nanoTime() - t0) / 1e6;
		System.out.println("info data fix hook pair with recording off: " + String.format("%.1f", ns) + " ns");
		check(ns < 200, "recording off: a data fix hook pair is cheap");
	}
}
