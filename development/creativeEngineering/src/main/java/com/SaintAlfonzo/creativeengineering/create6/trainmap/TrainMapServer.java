// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.SaintAlfonzo.creativeengineering.create6.Create6Config;
import com.SaintAlfonzo.creativeengineering.create6.Create6Net;
import com.SaintAlfonzo.creativeengineering.mixin.trainmap.TrainStatusAccessor;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.schedule.ScheduleRuntime;
import com.simibubi.create.content.trains.signal.SignalBlock.SignalType;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;
import com.simibubi.create.content.trains.station.GlobalStation;

import org.jetbrains.annotations.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Server side of the train map (Create 6 TrainMapSync): while a player has a map open, where the trains are, every 5 ticks, and
 * every 10 ticks with the names. Nothing runs while nobody asks.
 */
public final class TrainMapServer {
	private static final int INTERVAL = 5;
	private static final int FULL_INTERVAL = 10;

	private static final TrainMapRequests REQUESTS = new TrainMapRequests();

	private TrainMapServer() {
	}

	/** A client with a map open asks, again and again for as long as it is open. */
	public static void onRequest(ServerPlayer player) {
		if (!Create6Config.TRAIN_MAP.get()) return;
		if (REQUESTS.request(player.getUUID(), player.server.getTickCount())) {
			Create6Net.sendTrains(List.of(player), false, entries(player.server));
		}
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || REQUESTS.isEmpty()) return;
		MinecraftServer server = event.getServer();
		int tick = server.getTickCount();
		if (tick % INTERVAL != 0) return;
		REQUESTS.expire(tick);
		if (REQUESTS.isEmpty() || !Create6Config.TRAIN_MAP.get()) return;
		List<ServerPlayer> players = REQUESTS.players().stream().map(server.getPlayerList()::getPlayer).filter(Objects::nonNull).toList();
		if (!players.isEmpty()) Create6Net.sendTrains(players, tick % FULL_INTERVAL != 0, entries(server));
	}

	@SubscribeEvent
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		REQUESTS.remove(event.getEntity().getUUID());
	}

	@SubscribeEvent
	public static void onStopped(ServerStoppedEvent event) {
		REQUESTS.clear();
	}

	private static List<TrainMapEntry> entries(MinecraftServer server) {
		List<TrainMapEntry> out = new ArrayList<>();
		for (Train train : Create.RAILWAYS.trains.values()) out.add(entry(server, train));
		return out;
	}

	private static TrainMapEntry entry(MinecraftServer server, Train train) {
		TrainMapEntry entry = new TrainMapEntry(train.id, train.carriages.size());
		for (Carriage carriage : train.carriages) {
			if (train.graph == null) addOffTrack(entry, carriage);
			else addOnTrack(entry, train, carriage);
		}
		entry.backwards = train.currentlyBackwards;
		ServerPlayer owner = train.owner == null ? null : server.getPlayerList().getPlayer(train.owner);
		if (owner != null) entry.owner = owner.getGameProfile().getName();
		addState(entry, train);
		return entry;
	}

	/** A derailed train has no graph: its place is that of a loaded carriage. */
	private static void addOffTrack(TrainMapEntry entry, Carriage carriage) {
		CarriageContraptionEntity entity = carriage.presentInMultipleDimensions() ? null : carriage.anyAvailableEntity();
		ResourceKey<Level> dimension = entity == null ? null : entity.level.dimension();
		Carriage.DimensionalCarriageEntity there = dimension == null ? null : carriage.getDimensionalIfPresent(dimension);
		Vec3 front = there == null ? null : there.rotationAnchors.getFirst();
		Vec3 rear = there == null ? null : there.rotationAnchors.getSecond();
		if (front == null || rear == null) entry.addNowhere();
		else entry.add(dimension, front, rear);
	}

	private static void addOnTrack(TrainMapEntry entry, Train train, Carriage carriage) {
		TravellingPoint front = carriage.getLeadingPoint();
		TravellingPoint rear = carriage.getTrailingPoint();
		ResourceKey<Level> dimension = dimension(front);
		if (dimension == null || dimension != dimension(rear)) entry.addNowhere();
		else entry.add(dimension, front.getPosition(train.graph), rear.getPosition(train.graph));
	}

	/** Null in a portal. */
	@Nullable
	private static ResourceKey<Level> dimension(@Nullable TravellingPoint point) {
		return point == null || point.node1 == null || point.edge == null || point.edge.isInterDimensional() ? null
				: point.node1.getLocation().getDimension();
	}

	private static void addState(TrainMapEntry entry, Train train) {
		if (train.derailed) {
			entry.state = TrainMapEntry.State.DERAILED;
			return;
		}
		boolean stopped = Math.abs(train.speed) < 0.05;
		ScheduleRuntime runtime = train.runtime;
		if (runtime.getSchedule() != null && stopped) {
			if (runtime.paused) {
				entry.state = TrainMapEntry.State.SCHEDULE_INTERRUPTED;
			} else if ((Object) train.status instanceof TrainStatusAccessor status) {
				if (status.creativeengineering$conductorMissing()) entry.state = TrainMapEntry.State.CONDUCTOR_MISSING;
				else if (status.creativeengineering$navigationFailed()) entry.state = TrainMapEntry.State.NAVIGATION_FAILED;
			}
			if (entry.state != TrainMapEntry.State.RUNNING) return;
		}
		if ((runtime.getSchedule() == null || runtime.paused) && train.speed != 0) entry.state = TrainMapEntry.State.RUNNING_MANUALLY;

		GlobalStation here = train.getCurrentStation();
		GlobalStation next = train.navigation.destination;
		if (here != null) {
			entry.station = here.name;
		} else if (next != null && !runtime.paused) {
			entry.station = next.name;
			// 0 means at the station
			entry.stationDistance = Math.max(1, Mth.floor(train.navigation.distanceToDestination));
		}
		if (stopped) addSignal(entry, train);
		else entry.fueled = train.fuelTicks > 0;
	}

	private static void addSignal(TrainMapEntry entry, Train train) {
		var waiting = train.navigation.waitingForSignal;
		if (waiting == null || train.graph == null) return;
		boolean side = waiting.getSecond();
		SignalBoundary signal = train.graph.getPoint(EdgePointType.SIGNAL, waiting.getFirst());
		if (signal == null) return;
		if (signal.isForcedRed(side)) {
			entry.signal = TrainMapEntry.Signal.WAITING_FOR_REDSTONE;
			return;
		}
		entry.signal = signal.types.get(side) == SignalType.CROSS_SIGNAL ? TrainMapEntry.Signal.CHAIN_SIGNAL : TrainMapEntry.Signal.BLOCK_SIGNAL;
		UUID groupId = signal.groups.get(side);
		SignalEdgeGroup group = groupId == null ? null : Create.RAILWAYS.signalEdgeGroups.get(groupId);
		if (group == null) return;
		for (Train other : group.trains) {
			if (other == train) continue;
			entry.waitingFor = other.id;
			return;
		}
	}
}
