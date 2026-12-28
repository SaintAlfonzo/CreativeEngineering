// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature.client;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Client side of temperature phase 3 (plan_cold_sweat.md 2.6; rows temperature #6, #7, #33): the HUD icon and its
 * inventory hover ({@link TempHud}), breath and sweat ({@link TempClientFx}), body cues on everyone in view ({@link BodyCues}), frost on players ({@link FrostLayer}).
 * Called from CreativeAtmosphere on the client only.
 */
public final class TempClient {

	private TempClient() {}

	public static void init(IEventBus modBus) {
		modBus.addListener(TempHud::registerOverlay);
		modBus.addListener(TempGauge::registerOverlay); // the Thermometer widget (row temperature #69)
		modBus.addListener(SoulFireOverlay::onStitch); // the lowered soul fire overlay sprite (row temperature #73, CS-183)
		modBus.addListener(FrostLayer::registerLayers);
		// Sticky drips and sticky fluid fog (CS-164, row temperature #74)
		modBus.addListener(StickyClient::registerOverlay);
		// LOWEST as Cold Sweat's own listener, and registered in client setup, so it runs after that one
		modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() ->
				MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, SproutTooltip::gather)));
		MinecraftForge.EVENT_BUS.addListener(StickyClient::onClientTick);
		MinecraftForge.EVENT_BUS.addListener(StickyClient::onFog);
		MinecraftForge.EVENT_BUS.addListener(StickyClient::onFogColor);
		modBus.addListener(FrostLayer::addLayers);
		MinecraftForge.EVENT_BUS.addListener(TempHud::onScreenRender);
		MinecraftForge.EVENT_BUS.addListener(com.SaintAlfonzo.creativeatmosphere.surface.SnowOverlay::onOverlay); // row temperature #137
		MinecraftForge.EVENT_BUS.addListener(MobTempInfo::onScreenRender); // villager interact screen (row temperature #123)
		modBus.addListener(BreathPuff::onProviders); // breath (row temperature #145)
		MinecraftForge.EVENT_BUS.addListener(TempClientFx::onClientTick);
		MinecraftForge.EVENT_BUS.addListener(TempClientFx::onRenderHand); // shaking hands (row temperature #144)
		MinecraftForge.EVENT_BUS.addListener(TempClientFx::onLoggingOut);
		MinecraftForge.EVENT_BUS.addListener(BodyCues::onClientTick); // body cues others see (row temperature #96)
		// a capture client claims test immunity on login (row temperature #112)
		MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn e) -> {
			if (com.SaintAlfonzo.creativeatmosphere.temperature.TestImmunity.captureClient()
					&& com.SaintAlfonzo.creativeatmosphere.temperature.TempSync.CHANNEL.isRemotePresent(e.getConnection())) {
				com.SaintAlfonzo.creativeatmosphere.temperature.TempSync.CHANNEL.sendToServer(
						new com.SaintAlfonzo.creativeatmosphere.temperature.TestImmunity.Claim());
			}
		});
		// the sewing table (row temperature #56)
		modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> e.enqueueWork(() ->
				net.minecraft.client.gui.screens.MenuScreens.register(
						com.SaintAlfonzo.creativeatmosphere.temperature.sewing.Sewing.MENU.get(), SewingScreen::new)));
	}
}
