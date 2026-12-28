// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWImage;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

import com.SaintAlfonzo.creativecommon.CommonClientConfig;
import com.mojang.blaze3d.platform.MacosUtil;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;

import net.minecraft.client.Minecraft;

/**
 * The pack's window and taskbar icon (ui/misc #1), set once in client setup, on the render thread, in place of the vanilla
 * one. The PNGs lie in {@code assets/creativecommon/textures/window/}; anything missing leaves the vanilla icon.
 * <ul>
 * <li>Windows and Linux on X11 (also XWayland): the window hands over every size and the system picks one. Linux docks that
 * match the window to a launcher's .desktop entry show that entry's icon.</li>
 * <li>Linux on native Wayland: programs cannot set an icon there; GLFW only reports an error, which is kept out of the log.</li>
 * <li>macOS: windows have no icon; the Dock icon is set as vanilla does it.</li>
 * </ul>
 */
public final class WindowIcon {

	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int[] SIZES = {256, 128, 64, 32};

	private WindowIcon() {}

	public static void apply() {
		if (!CommonClientConfig.WINDOW.icon.get()) return;
		try {
			if (Minecraft.ON_OSX) dock();
			else window();
		} catch (Exception | LinkageError e) {
			LOGGER.warn("Window icon not set: {}", e.toString());
		}
	}

	private static InputStream open(int size) {
		return WindowIcon.class.getResourceAsStream("/assets/creativecommon/textures/window/icon_" + size + ".png");
	}

	private static void dock() throws Exception {
		try (InputStream in = open(SIZES[0])) {
			if (in != null) MacosUtil.loadIcon(in);
		}
	}

	private static void window() throws Exception {
		long window = Minecraft.getInstance().getWindow() == null ? 0 : Minecraft.getInstance().getWindow().getWindow();
		if (window == 0) return;
		List<ByteBuffer> pixels = new ArrayList<>();
		try (GLFWImage.Buffer images = GLFWImage.malloc(SIZES.length)) {
			for (int size : SIZES) {
				try (InputStream in = open(size)) {
					if (in == null) continue;
					try (NativeImage image = NativeImage.read(in)) {
						ByteBuffer rgba = MemoryUtil.memAlloc(image.getWidth() * image.getHeight() * 4);
						pixels.add(rgba);
						for (int y = 0; y < image.getHeight(); y++) {
							for (int x = 0; x < image.getWidth(); x++) {
								int abgr = image.getPixelRGBA(x, y);
								rgba.put((byte) abgr).put((byte) (abgr >> 8)).put((byte) (abgr >> 16)).put((byte) (abgr >>> 24));
							}
						}
						rgba.flip();
						images.get(pixels.size() - 1).set(image.getWidth(), image.getHeight(), rgba);
					}
				}
			}
			if (pixels.isEmpty()) return;
			images.limit(pixels.size());
			GLFWErrorCallback callback = GLFW.glfwSetErrorCallback(null);
			try {
				GLFW.glfwSetWindowIcon(window, images);
			} finally {
				GLFW.glfwSetErrorCallback(callback);
			}
		} finally {
			pixels.forEach(MemoryUtil::memFree);
		}
	}
}
