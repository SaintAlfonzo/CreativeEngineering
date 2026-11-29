// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.BusBuilder;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Headless checks of the T4 client frame hooks (feature_writeup/perf.md 3.11), run by tools/test_perf_hooks.sh on
 * creativeCommon's build/classes with a real JFR recording: the section stack (self times that add up to the frame,
 * contexts that pop sections left open, popPush at a context base, parts that only close themselves), the ClientFrame
 * groups (swap and frame limiter apart from CPU time), a long frame's top sections, per-type renderer totals with ids and
 * the timing stride, client ticks, render-thread listener totals on a wrapped Forge bus, the other-mixin scan from
 * @MixinMerged, and the cost of a hook with recording off. Mixin application on the real classes needs a client run
 * (CQ-PF rows).
 */
public class PerfFramesTest {
	static int fails, checks;

	static void check(boolean ok, String what) {
		System.out.println((ok ? "ok   " : "FAIL ") + what);
		checks++;
		if (!ok) fails++;
	}

	public static class TestEvent extends Event {
		public TestEvent() {}
	}

	static void spin(long nanos) {
		long end = System.nanoTime() + nanos;
		while (System.nanoTime() < end) Thread.onSpinWait();
	}

	static final String[] NAMES = {"creativecommon.ClientFrame", "creativecommon.RenderStageStats", "creativecommon.RendererStats",
			"creativecommon.ClientTickStats", "creativecommon.ClientListenerStats", "creativecommon.ClientHooks",
			"creativecommon.ChunkBuildStats"};

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		mixinScan();
		Path tmp = Files.createTempDirectory("perfframes");
		Path out = tmp.resolve("frames.jfr");
		offCost();
		Recording r = new Recording();
		for (String n : NAMES) r.enable(n).withThreshold(Duration.ZERO);
		r.setDestination(out);
		r.start();
		PerfFrames.refresh();
		check(PerfFrames.on && PerfFrames.listeners, "recording switches the client hooks on");
		IEventBus bus = BusBuilder.builder().build();
		int[] heard = new int[1];
		bus.addListener((TestEvent e) -> {
			heard[0]++;
			spin(300_000);
		});
		PerfListeners.scan(bus);
		frame(bus);
		Map<String, long[]> tot = PerfFrames.sectionTotals();
		check(tot.containsKey("level render/layer solid") && tot.containsKey("frame/" + PerfFrames.SWAP),
				"sections keyed by context: " + tot.keySet().size() + " sections");
		long[] layer = tot.get("level render/layer solid");
		check(layer != null && layer[1] >= 1_900_000L && layer[1] < 6_000_000L, "chunk layer part timed (" + (layer == null ? -1 : layer[1]) + " ns)");
		long[] terrain = tot.get("level render/terrain");
		check(terrain != null && terrain[1] < 1_500_000L, "the layer's time is not in its enclosing section (self times)");
		long[] orphan = tot.get("level render/sky");
		check(orphan != null && orphan[1] >= 900_000L && orphan[1] < 4_000_000L,
				"a section left open by a canceled call ends with its context");
		long[] lt = tot.get("level render/light_updates");
		check(lt != null && lt[0] == 1, "popPush at a context base opens a section");
		longFrame();
		renderers();
		onCost();
		PerfFrames.second(System.nanoTime());
		check(heard[0] >= 1, "listener still called through the wrapper");
		r.stop();
		r.close();
		List<RecordedEvent> ev = RecordingFile.readAllEvents(out);
		List<RecordedEvent> frames = of(ev, "ClientFrame");
		check(frames.size() == 4, "one ClientFrame per frame (" + frames.size() + ")");
		if (!frames.isEmpty()) {
			RecordedEvent f = frames.get(0);
			long frame = ns(f, "frame"), swap = ns(f, "swap"), fps = ns(f, "fpsWait"), cpu = ns(f, "cpu");
			check(swap >= 2_900_000L && swap < 8_000_000L, "swap measured apart (" + swap + " ns)");
			check(fps >= 1_900_000L && fps < 6_000_000L, "frame limiter measured apart (" + fps + " ns)");
			check(cpu == frame - swap - fps, "cpu = frame - swap - frame limiter");
			long sum = 0;
			for (String g : new String[] {"tickTime", "tasks", "chunkLayers", "chunkSetup", "entities", "blockEntities", "particles",
					"skyWeather", "lighting", "gui", "swap", "fpsWait", "other"}) sum += ns(f, g);
			check(Math.abs(sum - frame) < 100_000L, "the parts add up to the frame (" + sum + " of " + frame + " ns)");
			check(f.getInt("ticks") == 1 && ns(f, "tickTime") >= 1_400_000L, "client tick inside the frame");
			check(f.getInt("levelRenders") == 2 && ns(f, "level") >= ns(f, "chunkLayers") + ns(f, "skyWeather"), "level render total");
			check(ns(f, "gui") >= 1_400_000L, "GUI: the gui section plus the screen");
			check(ns(f, "tasks") >= 900_000L, "scheduled tasks");
			check(f.getString("sections") == null, "a short frame has no section list");
			RecordedEvent g = frames.get(1);
			check(g.getString("sections") != null && g.getString("sections").contains("level render/entities"),
					"a long frame lists its top sections: " + g.getString("sections"));
			check(ns(g, "interval") > 0, "interval from the previous frame start");
		}
		List<RecordedEvent> st = of(ev, "RenderStageStats");
		check(st.stream().anyMatch(e -> "chunk layers".equals(e.getString("group")) && "layer solid".equals(e.getString("stage"))),
				"RenderStageStats with group (" + st.size() + " rows)");
		List<RecordedEvent> rs = of(ev, "RendererStats");
		RecordedEvent pig = rs.stream().filter(e -> "minecraft:pig".equals(e.getString("id"))).findFirst().orElse(null);
		check(pig != null && pig.getLong("calls") == 40 && "test renderer".equals(pig.getString("renderer"))
				&& "minecraft".equals(pig.getString("mod")), "RendererStats per entity type with id, mod and renderer");
		check(pig != null && pig.getLong("timed") > 0 && pig.getLong("timed") < 40 && ns(pig, "time") > 0,
				"renderer stride: " + (pig == null ? "-" : pig.getLong("timed") + " of 40 timed, time scaled"));
		check(rs.stream().anyMatch(e -> "block entity".equals(e.getString("kind")) && "minecraft:chest".equals(e.getString("id"))),
				"RendererStats per block entity type");
		List<RecordedEvent> tk = of(ev, "ClientTickStats");
		check(!tk.isEmpty() && tk.get(0).getLong("ticks") == 1, "ClientTickStats");
		List<RecordedEvent> ls = of(ev, "ClientListenerStats");
		check(ls.size() == 1 && ls.get(0).getLong("calls") == 3 && ns(ls.get(0), "time") >= 800_000L,
				"ClientListenerStats on the render thread (" + (ls.isEmpty() ? "none" : ls.get(0).getLong("calls") + " calls") + ")");
		List<RecordedEvent> hk = of(ev, "ClientHooks");
		check(hk.size() == 1 && hk.get(0).getString("notRun").contains("chunk builds") && hk.get(0).getString("others").contains("(overwrite)"),
				"ClientHooks: hooks not run and other mixins");
		System.out.println(fails == 0 ? "ALL " + checks + " OK" : fails + " FAILED");
		System.exit(fails == 0 ? 0 : 1);
	}

	static List<RecordedEvent> of(List<RecordedEvent> ev, String name) {
		List<RecordedEvent> out = new ArrayList<>();
		for (RecordedEvent e : ev) if (e.getEventType().getName().equals("creativecommon." + name)) out.add(e);
		return out;
	}

	static long ns(RecordedEvent e, String f) {
		return e.getDuration(f).toNanos();
	}

	/** One frame shaped like Minecraft.runTick with Rubidium: tasks, a client tick, a level render, GUI, swap. */
	static void frame(IEventBus bus) {
		PerfFrames.frameStart();
		PerfFrames.push("scheduledExecutables", PerfFrames.H_FRAME_SECTIONS);
		spin(1_000_000);
		bus.post(new TestEvent());
		PerfFrames.pop(PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.push("tick", PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.contextStart(PerfFrames.C_TICK, PerfFrames.H_TICK);
		PerfFrames.push("gui", PerfFrames.H_TICK_SECTIONS);
		spin(500_000);
		PerfFrames.popPush("level", PerfFrames.H_TICK_SECTIONS);
		spin(1_000_000);
		PerfFrames.pop(PerfFrames.H_TICK_SECTIONS);
		PerfFrames.contextEnd(PerfFrames.C_TICK);
		PerfFrames.pop(PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.push("render", PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.popPush("gameRenderer", PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.contextStart(PerfFrames.C_GAME, PerfFrames.H_GAME);
		PerfFrames.push("level", PerfFrames.H_GAME_SECTIONS);
		PerfFrames.contextStart(PerfFrames.C_WORLD, PerfFrames.H_WORLD);
		PerfFrames.popPush("center", PerfFrames.H_WORLD_SECTIONS);
		PerfFrames.contextStart(PerfFrames.C_LEVEL, PerfFrames.H_LEVEL);
		PerfFrames.popPush("light_updates", PerfFrames.H_LEVEL_SECTIONS);
		spin(200_000);
		PerfFrames.popPush("terrain_setup", PerfFrames.H_LEVEL_SECTIONS);
		spin(200_000);
		PerfFrames.popPush("terrain", PerfFrames.H_LEVEL_SECTIONS);
		PerfFrames.partStart("layer solid", PerfFrames.H_LAYERS);
		spin(2_000_000);
		bus.post(new TestEvent()); // a Flywheel RenderLayerEvent inside the layer
		PerfFrames.layerEnd();
		PerfFrames.popPush("entities", PerfFrames.H_LEVEL_SECTIONS);
		spin(300_000);
		PerfFrames.contextEnd(PerfFrames.C_LEVEL);
		// a second level render (a portal view) whose sky section is left open by a canceled call
		PerfFrames.contextStart(PerfFrames.C_LEVEL, PerfFrames.H_LEVEL);
		PerfFrames.popPush("sky", PerfFrames.H_LEVEL_SECTIONS);
		spin(1_000_000);
		PerfFrames.partEnd(PerfFrames.SWAP); // a part end whose start never ran: ignored
		PerfFrames.contextEnd(PerfFrames.C_WORLD); // the level render's RETURN never ran: the world render pops it
		PerfFrames.popPush("gui", PerfFrames.H_GAME_SECTIONS);
		spin(1_000_000);
		bus.post(new TestEvent());
		PerfFrames.pop(PerfFrames.H_GAME_SECTIONS);
		PerfFrames.partStart(PerfFrames.SCREEN, PerfFrames.H_SCREEN);
		spin(500_000);
		PerfFrames.partEnd(PerfFrames.SCREEN);
		PerfFrames.contextEnd(PerfFrames.C_GAME);
		PerfFrames.popPush("updateDisplay", PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.partStart(PerfFrames.SWAP, PerfFrames.H_SWAP);
		spin(3_000_000);
		PerfFrames.partEnd(PerfFrames.SWAP);
		PerfFrames.partStart(PerfFrames.FPS_LIMIT, PerfFrames.H_FPS_LIMIT);
		spin(2_000_000);
		PerfFrames.partEnd(PerfFrames.FPS_LIMIT);
		PerfFrames.popPush("yield", PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.pop(PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.frameEnd();
	}

	static void longFrame() {
		PerfFrames.frameStart();
		PerfFrames.push("gameRenderer", PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.contextStart(PerfFrames.C_GAME, PerfFrames.H_GAME);
		PerfFrames.contextStart(PerfFrames.C_WORLD, PerfFrames.H_WORLD);
		PerfFrames.contextStart(PerfFrames.C_LEVEL, PerfFrames.H_LEVEL);
		PerfFrames.popPush("entities", PerfFrames.H_LEVEL_SECTIONS);
		spin(55_000_000);
		PerfFrames.contextEnd(PerfFrames.C_LEVEL);
		PerfFrames.contextEnd(PerfFrames.C_WORLD);
		PerfFrames.contextEnd(PerfFrames.C_GAME);
		PerfFrames.pop(PerfFrames.H_FRAME_SECTIONS);
		PerfFrames.frameEnd();
	}

	/** 40 pig renders and 5 chest renders inside one frame, with a stride of 1 in 4 for entities. */
	static void renderers() {
		PerfFrames.rendererNamer = (i, d) -> "test renderer";
		PerfFrames.MASKS[PerfFrames.K_ENTITY] = 3;
		PerfFrames.frameStart();
		PerfFrames.contextStart(PerfFrames.C_LEVEL, PerfFrames.H_LEVEL);
		PerfFrames.popPush("entities", PerfFrames.H_LEVEL_SECTIONS);
		for (int i = 0; i < 40; i++) {
			Object pig = new Object();
			PerfFrames.rendererStart(PerfFrames.K_ENTITY, pig);
			spin(20_000);
			PerfFrames.rendererEnd(PerfFrames.K_ENTITY, EntityType.PIG, pig, null);
		}
		Object canceled = new Object();
		PerfFrames.rendererStart(PerfFrames.K_ENTITY, canceled); // its RETURN never runs: not counted
		PerfFrames.popPush("blockentities", PerfFrames.H_LEVEL_SECTIONS);
		for (int i = 0; i < 5; i++) {
			Object chest = new Object();
			PerfFrames.rendererStart(PerfFrames.K_BLOCK_ENTITY, chest);
			PerfFrames.rendererEnd(PerfFrames.K_BLOCK_ENTITY, BlockEntityType.CHEST, chest, null);
		}
		PerfFrames.contextEnd(PerfFrames.C_LEVEL);
		PerfFrames.frameEnd();
		// a frame whose start events were off still ends cleanly; the stride follows the calls per frame
		PerfFrames.strides(1);
	}

	/** The other mods' mixins named from @MixinMerged: an overwrite on the method, a handler it calls. */
	static void mixinScan() {
		ClassNode cn = new ClassNode();
		cn.name = "net/minecraft/client/renderer/LevelRenderer";
		MethodNode handler = new MethodNode(Opcodes.ACC_PRIVATE, "handler$zza000$onBeforeRenderingLayer", "()V", null, null);
		handler.visibleAnnotations = new ArrayList<>(List.of(merged("qouteall.imm_ptl.core.mixin.client.render.MixinLevelRenderer")));
		handler.instructions.add(new InsnNode(Opcodes.RETURN));
		MethodNode own = new MethodNode(Opcodes.ACC_PRIVATE, "handler$zzb000$creativecommon$perfLevelStart", "()V", null, null);
		own.visibleAnnotations = new ArrayList<>(List.of(merged("com.SaintAlfonzo.creativecommon.mixin.LevelRendererFramePerfMixin")));
		own.instructions.add(new InsnNode(Opcodes.RETURN));
		MethodNode level = new MethodNode(Opcodes.ACC_PUBLIC, "m_109599_", "()V", null, null);
		level.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
		level.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, cn.name, handler.name, "()V", false));
		level.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
		level.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, cn.name, own.name, "()V", false));
		level.instructions.add(new InsnNode(Opcodes.RETURN));
		MethodNode layer = new MethodNode(Opcodes.ACC_PUBLIC, "m_172993_", "()V", null, null);
		layer.visibleAnnotations = new ArrayList<>(List.of(merged("me.jellysquid.mods.sodium.mixin.features.chunk_rendering.MixinWorldRenderer")));
		layer.instructions.add(new InsnNode(Opcodes.RETURN));
		cn.methods.add(handler);
		cn.methods.add(own);
		cn.methods.add(level);
		cn.methods.add(layer);
		PerfMixinScan.postApply(cn, "com.SaintAlfonzo.creativecommon.mixin.LevelRendererFramePerfMixin");
		String t = PerfMixinScan.text();
		check(t.contains("LevelRenderer.renderLevel: imm_ptl...render.MixinLevelRenderer;") && !t.contains("FramePerfMixin"),
				"other mixins on renderLevel, ours left out: " + t);
		check(t.contains("LevelRenderer.renderChunkLayer: sodium...chunk_rendering.MixinWorldRenderer (overwrite)"), "overwrite named");
	}

	static AnnotationNode merged(String mixin) {
		AnnotationNode a = new AnnotationNode("Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;");
		a.values = new ArrayList<>(List.of("mixin", mixin, "priority", 1000));
		return a;
	}

	/** Recording on: one section transition is one clock read plus the stack work. */
	static void onCost() {
		PerfFrames.frameStart();
		int n = 20_000;
		long t0 = System.nanoTime();
		for (int i = 0; i < n; i++) {
			PerfFrames.push("terrain", PerfFrames.H_FRAME_SECTIONS);
			PerfFrames.pop(PerfFrames.H_FRAME_SECTIONS);
		}
		double per = (System.nanoTime() - t0) / (2.0 * n);
		PerfFrames.frameEnd();
		System.out.println(String.format("info recording on: %.0f ns per section transition (timer pair %.0f ns)", per, PerfT2.TIMER_PAIR_NANOS));
	}

	/** With no recording, a section hook reads one boolean. */
	static void offCost() {
		PerfFrames.refresh();
		check(!PerfFrames.on, "no recording: hooks off");
		int n = 20_000_000;
		long t0 = System.nanoTime();
		for (int i = 0; i < n; i++) {
			PerfFrames.push("terrain", PerfFrames.H_LEVEL_SECTIONS);
			PerfFrames.pop(PerfFrames.H_LEVEL_SECTIONS);
		}
		double per = (System.nanoTime() - t0) / (double) n;
		check(per < 20, String.format("push and pop with recording off: %.1f ns per pair", per));
	}
}
