// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.perf;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * T5 stage marks on both sides (feature_writeup/perf.md 3.9): mods constructing (Creative Common's constructor; mods
 * construct in parallel, so this is a point inside that stage), common setup, mods loaded, then per world: world open
 * (server about to start), server starting, server started, the first player joined (ready on a dedicated server),
 * world closed. The client marks (client setup, title screen, join, ready) are in {@code client.PerfLoadClient}.
 */
public final class PerfLoadStages {
	private PerfLoadStages() {}

	private static boolean joined;

	public static String side() {
		return FMLEnvironment.dist.isClient() ? "client" : "dedicated server";
	}

	/** From Creative Common's constructor. */
	public static void init(IEventBus modBus) {
		PerfLoad.stageOnce("mods constructing", side());
		modBus.addListener(EventPriority.HIGHEST, (FMLCommonSetupEvent e) -> PerfLoad.stageOnce("common setup", side()));
		modBus.addListener(EventPriority.LOWEST, (FMLLoadCompleteEvent e) -> PerfLoad.stageOnce("mods loaded", side()));
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ServerAboutToStartEvent e) -> {
			joined = false;
			PerfLoad.worldOpened(side());
		});
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ServerStartingEvent e) -> PerfLoad.stage("server starting", side()));
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerStartedEvent e) -> {
			PerfLoad.stage("server started", side());
			if (!FMLEnvironment.dist.isClient()) PerfLoad.stage("ready", side());
		});
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerEvent.PlayerLoggedInEvent e) -> {
			if (joined) return;
			joined = true;
			PerfLoad.stage("first player joined (server)", side());
		});
		MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ServerStoppedEvent e) -> PerfLoad.stage("world closed", side()));
	}
}
