// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import com.SaintAlfonzo.creativecommon.perf.PerfFrames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.IdentityHashMap;

/**
 * Client side of the T4 frame hooks (perf.md 3.11): renderer class names, chunk layer names, whether a level is
 * loaded, and the client conditions written with ClientHooks. Registered from Creative Common's client setup.
 */
public final class PerfFramesClient {
	private PerfFramesClient() {}

	private static final IdentityHashMap<RenderType, String> LAYERS = new IdentityHashMap<>();

	/** From Creative Common's FMLClientSetupEvent listener. */
	public static void register() {
		PerfFrames.rendererNamer = PerfFramesClient::rendererName;
		PerfFrames.inLevel = () -> Minecraft.getInstance().level != null;
		PerfFrames.conditions = e -> {
			Minecraft mc = Minecraft.getInstance();
			e.renderDistance = mc.options.renderDistance().get();
			e.simulationDistance = mc.options.simulationDistance().get();
			e.fpsLimit = mc.options.framerateLimit().get();
			e.vsync = mc.options.enableVsync().get();
			e.graphics = String.valueOf(mc.options.graphicsMode().get());
			e.window = mc.getWindow().getWidth() + "x" + mc.getWindow().getHeight() + " gui " + mc.getWindow().getGuiScale();
		};
	}

	/** "layer solid", "layer translucent", ... (render thread; the render type's name from its toString). */
	public static String layerName(RenderType type) {
		if (type == null) return "layer ?";
		String n = LAYERS.get(type);
		if (n == null) {
			String s = type.toString();
			int a = s.indexOf('['), b = s.indexOf(':');
			n = "layer " + (a >= 0 && b > a ? s.substring(a + 1, b) : s);
			LAYERS.put(type, n);
		}
		return n;
	}

	static String rendererName(Object instance, Object dispatcher) {
		if (dispatcher instanceof EntityRenderDispatcher d && instance instanceof Entity e) {
			EntityRenderer<?> r = d.getRenderer(e);
			return r == null ? "none" : r.getClass().getName();
		}
		if (dispatcher instanceof BlockEntityRenderDispatcher d && instance instanceof BlockEntity be) {
			BlockEntityRenderer<BlockEntity> r = d.getRenderer(be);
			return r == null ? "none" : r.getClass().getName();
		}
		return "?";
	}
}
