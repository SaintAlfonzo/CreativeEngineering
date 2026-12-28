// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.SaintAlfonzo.creativeengineering.create6.Create6Net;
import com.simibubi.create.foundation.utility.AnimationTickHolder;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.util.Mth;

/** Client: where the trains are, asked from the server while a map is open (Create 6 TrainMapSyncClient). */
public final class TrainMapTrains {
	private static final int REQUEST_INTERVAL = 10;
	/** Ticks between two packets, over which a train glides from one place to the next. */
	private static final double GLIDE = 5;

	private static final Map<UUID, TrainMapEntry> ENTRIES = new HashMap<>();
	private static double lastPacket;
	/** Ticks the map is open, 0 while it is closed. */
	private static int ticks;

	private TrainMapTrains() {
	}

	/** Every tick with a map open. */
	static void request() {
		ClientPacketListener server = Minecraft.getInstance().getConnection();
		if (ticks++ % REQUEST_INTERVAL == 0 && server != null) Create6Net.requestTrains(server.getConnection());
	}

	static void stop() {
		ticks = 0;
		ENTRIES.clear();
	}

	public static void receive(List<TrainMapEntry> entries, boolean light) {
		if (ticks == 0) return;
		lastPacket = AnimationTickHolder.getRenderTime();
		Set<UUID> there = new HashSet<>();
		for (TrainMapEntry entry : entries) {
			there.add(entry.train);
			TrainMapEntry old = ENTRIES.putIfAbsent(entry.train, entry);
			if (old != null) old.update(entry, light);
		}
		ENTRIES.keySet().retainAll(there);
	}

	@Nullable
	static TrainMapEntry get(UUID train) {
		return ENTRIES.get(train);
	}

	/** How far the trains are from their place in the last packet but one (0) to that in the last (1). */
	static double time() {
		return Mth.clamp((AnimationTickHolder.getRenderTime() - lastPacket) / GLIDE, 0, 1);
	}
}
