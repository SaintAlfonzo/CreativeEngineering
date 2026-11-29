// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Names the other mods' mixins on the methods the T4 client hooks use (perf.md 3.11). Called from CommonMixinPlugin's
 * postApply of each T4 mixin (priority 1500, so the default-priority mixins of Rubidium, Immersive Portals, Flywheel,
 * Distant Horizons and the rest are applied by then): an overwrite carries @MixinMerged on the method itself, an
 * injector, redirect or modify-arg handler is a @MixinMerged method of the class that the hooked method calls. Pure ASM:
 * runs while the target class is transformed and must not load game classes. The result goes into ClientHooks.
 */
public final class PerfMixinScan {
	private PerfMixinScan() {}

	private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";
	private static final String OWN = "com.SaintAlfonzo.creativecommon.";

	/** Mixin class name -> hooked methods (SRG name -> readable name). */
	private static final Map<String, Map<String, String>> HOOKED = new HashMap<>();
	static {
		HOOKED.put("com.SaintAlfonzo.creativecommon.mixin.MinecraftFramePerfMixin",
				Map.of("m_91383_", "Minecraft.runTick", "m_91398_", "Minecraft.tick"));
		HOOKED.put("com.SaintAlfonzo.creativecommon.mixin.GameRendererFramePerfMixin",
				Map.of("m_109093_", "GameRenderer.render", "m_109089_", "GameRenderer.renderLevel"));
		HOOKED.put("com.SaintAlfonzo.creativecommon.mixin.LevelRendererFramePerfMixin",
				Map.of("m_109599_", "LevelRenderer.renderLevel", "m_172993_", "LevelRenderer.renderChunkLayer",
						"m_194338_", "LevelRenderer.setupRender", "m_202423_", "LevelRenderer.renderSky",
						"m_172954_", "LevelRenderer.renderClouds"));
		HOOKED.put("com.SaintAlfonzo.creativecommon.mixin.EntityRenderFramePerfMixin",
				Map.of("m_114384_", "EntityRenderDispatcher.render"));
		HOOKED.put("com.SaintAlfonzo.creativecommon.mixin.BlockEntityRenderFramePerfMixin",
				Map.of("m_112267_", "BlockEntityRenderDispatcher.render"));
	}

	private static final Map<String, Set<String>> FOUND = new LinkedHashMap<>();

	public static boolean handles(String mixinClassName) {
		return HOOKED.containsKey(mixinClassName);
	}

	public static synchronized void postApply(ClassNode target, String mixinClassName) {
		Map<String, String> hooked = HOOKED.get(mixinClassName);
		if (hooked == null) return;
		Map<String, String> handlerMixin = new HashMap<>();
		for (MethodNode m : target.methods) {
			String mx = mergedFrom(m);
			if (mx != null) handlerMixin.put(m.name + m.desc, mx);
		}
		for (MethodNode m : target.methods) {
			String label = hooked.get(m.name);
			if (label == null) continue;
			Set<String> out = FOUND.computeIfAbsent(label, k -> new LinkedHashSet<>());
			String self = mergedFrom(m);
			if (self != null && !self.startsWith(OWN)) out.add(shortName(self) + " (overwrite)");
			for (AbstractInsnNode in = m.instructions.getFirst(); in != null; in = in.getNext()) {
				if (!(in instanceof MethodInsnNode call) || !call.owner.equals(target.name)) continue;
				String mx = handlerMixin.get(call.name + call.desc);
				if (mx != null && !mx.startsWith(OWN)) out.add(shortName(mx));
			}
		}
	}

	private static String mergedFrom(MethodNode m) {
		String a = mergedFrom(m.visibleAnnotations);
		return a != null ? a : mergedFrom(m.invisibleAnnotations);
	}

	private static String mergedFrom(List<AnnotationNode> annotations) {
		if (annotations == null) return null;
		for (AnnotationNode a : annotations) {
			if (!MERGED.equals(a.desc) || a.values == null) continue;
			for (int i = 0; i + 1 < a.values.size(); i += 2) {
				if ("mixin".equals(a.values.get(i))) return String.valueOf(a.values.get(i + 1));
			}
		}
		return null;
	}

	private static final Set<String> TLDS = Set.of("com", "net", "org", "me", "dev", "io", "de", "fr", "uk", "ca", "xyz");

	/**
	 * The mod's package root and the mixin: "me.jellysquid.mods.sodium.mixin.features.chunk_rendering.MixinWorldRenderer"
	 * -> "sodium...chunk_rendering.MixinWorldRenderer", "qouteall.imm_ptl.core.mixin..." -> "imm_ptl...".
	 */
	static String shortName(String cls) {
		String[] p = cls.split("\\.");
		if (p.length <= 4) return cls;
		int i = TLDS.contains(p[0]) ? 2 : 1;
		if (p[i].equals("mods") || p[i].equals("mixin") || p[i].equals("mixins")) i++;
		return p[i] + "..." + p[p.length - 2] + "." + p[p.length - 1];
	}

	/** "method: mixin, mixin; ..." for every hooked method seen; "none" when no other mixin hooks them. */
	public static synchronized String text() {
		if (FOUND.isEmpty()) return "hooks not applied yet";
		List<String> parts = new ArrayList<>();
		for (Map.Entry<String, Set<String>> e : FOUND.entrySet()) {
			parts.add(e.getKey() + ": " + (e.getValue().isEmpty() ? "none" : String.join(", ", e.getValue())));
		}
		return String.join("; ", parts);
	}
}
