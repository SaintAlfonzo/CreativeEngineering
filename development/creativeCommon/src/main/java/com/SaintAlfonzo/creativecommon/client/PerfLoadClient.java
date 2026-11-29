// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * T5 client stage marks (feature_writeup/perf.md 3.9): client setup, the first title screen, join (the client logged
 * in to a server, integrated or remote) and ready (the first client tick after a join with a player and no screen:
 * the level loading screen and JEI's start, which blocks the render thread, are over).
 */
public final class PerfLoadClient {
	private PerfLoadClient() {}

	private static volatile boolean waitingReady;

	/** From Creative Common's FMLClientSetupEvent listener. */
	public static void register() {
		PerfLoad.stageOnce("client setup", "client");
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.Init.Post e) -> {
			if (e.getScreen() instanceof TitleScreen) PerfLoad.stageOnce("title screen", "client");
		});
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ClientPlayerNetworkEvent.LoggingIn e) -> {
			PerfLoad.stage("join", "client");
			waitingReady = true;
		});
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (TickEvent.ClientTickEvent e) -> {
			if (!waitingReady || e.phase != TickEvent.Phase.END) return;
			Minecraft mc = Minecraft.getInstance();
			if (mc.player != null && mc.level != null && mc.screen == null) {
				waitingReady = false;
				PerfLoad.stage("ready", "client");
			}
		});
	}
}
