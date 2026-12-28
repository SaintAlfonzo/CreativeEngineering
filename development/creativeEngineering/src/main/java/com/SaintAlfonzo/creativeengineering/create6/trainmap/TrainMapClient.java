// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import com.SaintAlfonzo.creativeengineering.create6.Create6ClientConfig;
import com.SaintAlfonzo.creativeengineering.create6.Create6Config;
import com.SaintAlfonzo.creativeengineering.donor.Create6Looks;
import com.simibubi.create.CreateClient;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;

/**
 * Create 6's train map (mod-integration #218, compat/trainmap) on Xaero's World Map and on FTB Chunks' large map. Both mods are
 * optional: {@link XaeroTrainMap} and {@link FtbTrainMap} load only with theirs.
 */
public final class TrainMapClient {
	private static final boolean XAERO = ModList.get().isLoaded("xaeroworldmap");
	private static final boolean FTB = ModList.get().isLoaded("ftbchunks");

	/** A map with the overlay was open on the last tick. */
	private static boolean open;

	private TrainMapClient() {
	}

	public static void register() {
		if (!XAERO && !FTB) return;
		MinecraftForge.EVENT_BUS.addListener(TrainMapClient::onTick);
		MinecraftForge.EVENT_BUS.addListener(TrainMapClient::onLogout);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, TrainMapClient::onClick);
		if (FTB) MinecraftForge.EVENT_BUS.addListener(FtbTrainMap::onRender);
	}

	/** The button is there: the part is on, there are tracks, and the donor jar gave the sprites (D22). */
	static boolean isAvailable() {
		return !CreateClient.RAILWAYS.trackNetworks.isEmpty() && Create6Config.TRAIN_MAP.get() && Create6Looks.hasTrainMap();
	}

	/** The overlay is on show. */
	static boolean isShown() {
		return isAvailable() && Create6ClientConfig.SHOW_TRAIN_MAP.get();
	}

	private static void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		Minecraft mc = Minecraft.getInstance();
		ResourceKey<Level> dimension = mc.screen == null || mc.level == null ? null : mapDimension(mc.screen);
		if (dimension != null && isShown()) {
			open = true;
			TrainMapTracks.update(dimension);
			TrainMapTrains.request();
		} else if (open) {
			open = false;
			TrainMapTrains.stop();
		}
	}

	/** The dimension an open map shows, null on any other screen. */
	@Nullable
	private static ResourceKey<Level> mapDimension(Screen screen) {
		ResourceKey<Level> dimension = XAERO ? XaeroTrainMap.dimension(screen) : null;
		return dimension == null && FTB ? FtbTrainMap.dimension(screen) : dimension;
	}

	private static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
		if (event.getButton() != 0 || !isAvailable()) return;
		TrainMapButton button = XAERO && XaeroTrainMap.dimension(event.getScreen()) != null ? XaeroTrainMap.BUTTON
				: FTB && FtbTrainMap.dimension(event.getScreen()) != null ? FtbTrainMap.BUTTON : null;
		if (button == null || !button.isHovered(event.getMouseX(), event.getMouseY())) return;
		button.press();
		event.setCanceled(true);
	}

	private static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
		open = false;
		TrainMapTrains.stop();
		TrainMapTracks.clear();
	}
}
