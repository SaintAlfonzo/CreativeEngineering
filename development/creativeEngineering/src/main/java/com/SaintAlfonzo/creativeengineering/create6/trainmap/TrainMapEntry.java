// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** One train as the map shows it (Create 6 TrainMapSync.TrainMapSyncEntry): where its carriages are and what it is doing. */
public final class TrainMapEntry {
	public enum State {
		RUNNING, RUNNING_MANUALLY, DERAILED, SCHEDULE_INTERRUPTED, CONDUCTOR_MISSING, NAVIGATION_FAILED
	}

	public enum Signal {
		NOT_WAITING, WAITING_FOR_REDSTONE, BLOCK_SIGNAL, CHAIN_SIGNAL
	}

	/** Coordinates per carriage: x, y, z of the front bogey, then of the rear one. */
	static final int COORDS = 6;

	final UUID train;
	float[] positions;
	/** Per carriage; null where a carriage has no place on a map (in a portal, or not loaded). */
	List<ResourceKey<Level>> dimensions;
	State state = State.RUNNING;
	Signal signal = Signal.NOT_WAITING;
	boolean fueled;
	boolean backwards;
	int stationDistance;
	// only in a full packet
	String owner = "";
	String station = "";
	@Nullable UUID waitingFor;

	@Nullable private float[] lastPositions;

	TrainMapEntry(UUID train, int carriages) {
		this.train = train;
		positions = new float[carriages * COORDS];
		dimensions = new ArrayList<>(carriages);
	}

	private TrainMapEntry(UUID train, float[] positions, List<ResourceKey<Level>> dimensions) {
		this.train = train;
		this.positions = positions;
		this.dimensions = dimensions;
	}

	/** Server: the next carriage has no place on a map. */
	void addNowhere() {
		dimensions.add(null);
	}

	/** Server: the next carriage. */
	void add(@Nullable ResourceKey<Level> dimension, Vec3 front, Vec3 rear) {
		int at = dimensions.size() * COORDS;
		for (Vec3 pos : new Vec3[] {front, rear}) {
			positions[at++] = (float) pos.x;
			positions[at++] = (float) pos.y;
			positions[at++] = (float) pos.z;
		}
		dimensions.add(dimension);
	}

	public void write(FriendlyByteBuf buf, boolean light) {
		buf.writeUUID(train);
		buf.writeVarInt(dimensions.size());
		for (int i = 0; i < dimensions.size(); i++) {
			ResourceKey<Level> dimension = dimensions.get(i);
			buf.writeBoolean(dimension != null);
			if (dimension == null) continue;
			buf.writeResourceKey(dimension);
			for (int c = 0; c < COORDS; c++) buf.writeFloat(positions[i * COORDS + c]);
		}
		buf.writeEnum(state);
		buf.writeEnum(signal);
		buf.writeBoolean(fueled);
		buf.writeBoolean(backwards);
		buf.writeVarInt(stationDistance);
		if (light) return;
		buf.writeUtf(owner);
		buf.writeUtf(station);
		buf.writeBoolean(waitingFor != null);
		if (waitingFor != null) buf.writeUUID(waitingFor);
	}

	public static TrainMapEntry read(FriendlyByteBuf buf, boolean light) {
		UUID train = buf.readUUID();
		int carriages = buf.readVarInt();
		List<ResourceKey<Level>> dimensions = new ArrayList<>();
		List<float[]> coords = new ArrayList<>();
		for (int i = 0; i < carriages; i++) {
			float[] at = new float[COORDS];
			boolean somewhere = buf.readBoolean();
			dimensions.add(somewhere ? buf.readResourceKey(Registry.DIMENSION_REGISTRY) : null);
			if (somewhere) for (int c = 0; c < COORDS; c++) at[c] = buf.readFloat();
			coords.add(at);
		}
		float[] positions = new float[coords.size() * COORDS];
		for (int i = 0; i < coords.size(); i++) System.arraycopy(coords.get(i), 0, positions, i * COORDS, COORDS);
		TrainMapEntry entry = new TrainMapEntry(train, positions, dimensions);
		entry.state = buf.readEnum(State.class);
		entry.signal = buf.readEnum(Signal.class);
		entry.fueled = buf.readBoolean();
		entry.backwards = buf.readBoolean();
		entry.stationDistance = buf.readVarInt();
		if (!light) {
			entry.owner = buf.readUtf();
			entry.station = buf.readUtf();
			entry.waitingFor = buf.readBoolean() ? buf.readUUID() : null;
		}
		return entry;
	}

	/** Client: takes over a newer entry; a light one keeps the names of the last full one. */
	void update(TrainMapEntry next, boolean light) {
		float[] last = positions;
		for (int i = 0; i < Math.min(dimensions.size(), next.dimensions.size()); i++) {
			// no glide across the map when a carriage changes dimension or comes back
			if (dimensions.get(i) != next.dimensions.get(i)) System.arraycopy(next.positions, i * COORDS, last, i * COORDS, COORDS);
		}
		lastPositions = last;
		positions = next.positions;
		dimensions = next.dimensions;
		state = next.state;
		signal = next.signal;
		fueled = next.fueled;
		backwards = next.backwards;
		stationDistance = next.stationDistance;
		if (light) return;
		owner = next.owner;
		station = next.station;
		waitingFor = next.waitingFor;
	}

	int carriages() {
		return dimensions.size();
	}

	/** Client: a bogey's place, {@code time} from 0 (the last packet but one) to 1 (the last packet). */
	Vec3 position(int carriage, boolean front, double time) {
		int at = carriage * COORDS + (front ? 0 : 3);
		Vec3 now = new Vec3(positions[at], positions[at + 1], positions[at + 2]);
		if (lastPositions == null || lastPositions.length < at + 3) return now;
		return new Vec3(lastPositions[at], lastPositions[at + 1], lastPositions[at + 2]).lerp(now, time);
	}
}
