// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.Map;

import com.SaintAlfonzo.creativeengineering.create6.Create6ClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.graph.TrackNodeLocation;
import com.simibubi.create.content.trains.track.BezierConnection;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Client: the tracks of one dimension, drawn again when they, the dimension or the color changed while a map is open. */
public final class TrainMapTracks {
	private static final TrackTextures TEXTURES = new TrackTextures();

	/** Counts the track packets: 0.5.1's railway manager has no version. */
	private static int version;

	private static int drawnVersion;
	@Nullable private static ResourceKey<Level> drawnDimension;
	@Nullable private static TrainMapColor drawnColor;

	private TrainMapTracks() {
	}

	/** A track packet is here (TrackGraphSyncPacketMixin). */
	public static void changed() {
		version++;
	}

	static void update(ResourceKey<Level> dimension) {
		TrainMapColor color = Create6ClientConfig.TRAIN_MAP_COLOR.get();
		if (drawnVersion == version && drawnDimension == dimension && drawnColor == color) return;
		drawnVersion = version;
		drawnDimension = dimension;
		drawnColor = color;
		TrainMapPixels pixels = new TrainMapPixels();
		TrackPainter painter = new TrackPainter(pixels, color, Minecraft.getInstance().level.getMinBuildHeight());
		for (int phase : new int[] {TrackPainter.OUTLINES, TrackPainter.STRAIGHTS, TrackPainter.CURVES}) {
			for (TrackGraph graph : CreateClient.RAILWAYS.trackNetworks.values()) paint(painter, phase, graph, dimension);
		}
		painter.shadeCrossings();
		TEXTURES.upload(pixels);
	}

	private static void paint(TrackPainter painter, int phase, TrackGraph graph, ResourceKey<Level> dimension) {
		for (TrackNodeLocation location : graph.getNodes()) {
			if (location.dimension != dimension) continue;
			TrackNode node = graph.locateNode(location);
			for (Map.Entry<TrackNode, TrackEdge> connection : graph.getConnectionsFrom(node).entrySet()) {
				TrackNode other = connection.getKey();
				TrackEdge edge = connection.getValue();
				if (edge.isInterDimensional()) {
					painter.portal(phase, location.getLocation());
					continue;
				}
				// every edge is there in both directions
				if (other.getNetId() > node.getNetId()) continue;
				BezierConnection turn = edge.getTurn();
				if (turn == null) {
					painter.straight(phase, location.getLocation(), other.getLocation().getLocation());
				} else if (phase != TrackPainter.STRAIGHTS) {
					BlockPos origin = turn.tePositions.getFirst();
					painter.curve(phase, origin.getX(), origin.getY(), origin.getZ(), TrackCurve.cells(turn));
				}
			}
		}
	}

	/** The dimension on show, null before the first {@link #update}. */
	@Nullable
	static ResourceKey<Level> dimension() {
		return drawnDimension;
	}

	static void draw(PoseStack pose, MapView view, boolean smooth) {
		TEXTURES.draw(pose, view, smooth);
	}

	static void clear() {
		TEXTURES.clear();
		drawnDimension = null;
	}
}
