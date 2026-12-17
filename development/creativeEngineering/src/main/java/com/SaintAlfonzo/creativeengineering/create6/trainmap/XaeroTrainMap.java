// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.lang.ref.WeakReference;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.vertex.PoseStack;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import xaero.map.gui.GuiMap;

/** The train map on Xaero's World Map (Create 6 XaeroTrainMap), called from GuiMapMixin. */
public final class XaeroTrainMap {
	/** Under the settings button. */
	static final TrainMapButton BUTTON = new TrainMapButton(3, 30);

	/** The map screen drawn last and the dimension it showed. */
	private static WeakReference<Screen> drawnScreen = new WeakReference<>(null);
	@Nullable private static ResourceKey<Level> drawnDimension;

	private XaeroTrainMap() {
	}

	/** The dimension {@code screen} shows; null when it is not the world map or that has not been drawn yet. */
	@Nullable
	static ResourceKey<Level> dimension(Screen screen) {
		return screen == drawnScreen.get() ? drawnDimension : null;
	}

	/** In singleplayer an open screen stops the game, and with it the trains and the server's answers. */
	public static boolean keepsGameRunning() {
		return TrainMapClient.isShown();
	}

	/** @param mapScale screen pixels per block */
	public static void render(PoseStack pose, GuiMap screen, double cameraX, double cameraZ, double mapScale, int mouseX, int mouseY) {
		if (drawnScreen.get() != screen) drawnScreen = new WeakReference<>(screen);
		drawnDimension = screen.getMapProcessor().getMapWorld().getCurrentDimensionId();
		if (drawnDimension == null || !TrainMapClient.isAvailable()) return;
		Window window = Minecraft.getInstance().getWindow();
		double scale = mapScale * window.getGuiScaledWidth() / window.getWidth();
		MapView view = new MapView(cameraX - screen.width / 2.0 / scale, cameraZ - screen.height / 2.0 / scale, scale,
				screen.width, screen.height, mouseX, mouseY);
		TrainMapOverlay.render(pose, view, drawnDimension, BUTTON, false, true);
	}
}
