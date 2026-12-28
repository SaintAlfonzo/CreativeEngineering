// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.ftb.mods.ftbchunks.client.LargeMapScreen;
import dev.ftb.mods.ftbchunks.client.RegionMapPanel;
import dev.ftb.mods.ftblibrary.ui.ScreenWrapper;
import dev.ftb.mods.ftblibrary.ui.Widget;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.ScreenEvent;

/** The train map on FTB Chunks' large map (Create 6 FTBChunksTrainMap). */
public final class FtbTrainMap {
	/** Beside the claim button. */
	static final TrainMapButton BUTTON = new TrainMapButton(20, 2);

	private static final double BLOCKS_PER_REGION = 512;
	/** The map screen's buttons, drawn again over the overlay. */
	private static final int BUTTON_LAYER = 300;

	private static boolean tooltipShown;

	private FtbTrainMap() {
	}

	/** Our tooltip was drawn on the last frame: the map's own one (claim, waypoint) makes way for it. */
	public static boolean isTooltipShown() {
		return tooltipShown;
	}

	@Nullable
	private static LargeMapScreen map(Screen screen) {
		return screen instanceof ScreenWrapper wrapper && wrapper.getGui() instanceof LargeMapScreen map && map.dimension != null ? map : null;
	}

	/** The dimension {@code screen} shows, null when it is not the large map. */
	@Nullable
	static ResourceKey<Level> dimension(Screen screen) {
		LargeMapScreen map = map(screen);
		return map == null ? null : map.dimension.dimension;
	}

	static void onRender(ScreenEvent.Render.Post event) {
		LargeMapScreen map = map(event.getScreen());
		if (map == null) return;
		tooltipShown = false;
		if (!TrainMapClient.isAvailable()) return;
		RegionMapPanel panel = map.regionPanel;
		double scale = map.getRegionButtonSize() / BLOCKS_PER_REGION;
		MapView view = new MapView(Math.floor(panel.getScrollX()) / scale + panel.regionMinX * BLOCKS_PER_REGION,
				Math.floor(panel.getScrollY()) / scale + panel.regionMinZ * BLOCKS_PER_REGION, scale, map.width, map.height,
				event.getMouseX(), event.getMouseY());
		boolean smooth = scale * Minecraft.getInstance().getWindow().getGuiScale() < 1;
		PoseStack pose = event.getPoseStack();
		tooltipShown = TrainMapOverlay.render(pose, view, map.dimension.dimension, BUTTON, smooth, map.contextMenu == null);
		if (!TrainMapClient.isShown()) return;

		pose.pushPose();
		pose.translate(0, 0, BUTTON_LAYER);
		for (Widget widget : map.widgets) {
			if (widget != panel && widget.shouldDraw()) {
				widget.draw(pose, map.getTheme(), widget.getX(), widget.getY(), widget.width, widget.height);
			}
		}
		pose.popPose();
	}
}
