// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6.trainmap;

import java.util.ArrayList;
import java.util.List;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.donor.Create6Looks;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.EdgePointType;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.foundation.gui.RemovedGuiUtils;
import com.simibubi.create.foundation.utility.AnimationTickHolder;
import com.simibubi.create.foundation.utility.Couple;
import com.simibubi.create.foundation.utility.Lang;
import com.simibubi.create.foundation.utility.LangBuilder;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Client: draws tracks, stations, trains and the button over an open map (Create 6 TrainMapManager). */
final class TrainMapOverlay {
	private static final int SHEET_WIDTH = 512;
	private static final int SHEET_HEIGHT = 256;

	private static final int PALE = 0xFFEFEF;
	private static final int BLUE = 0xD3DEDC;
	private static final int DARK_BLUE = 0x92A9BD;
	private static final int ORANGE = 0xFFAD60;
	private static final int TOOLTIP_WIDTH = 256;

	private TrainMapOverlay() {
	}

	/**
	 * The whole overlay, over the map and under the map screen's own buttons and menus.
	 *
	 * @param pose      GUI pixels
	 * @param dimension the one the map shows
	 * @param smooth    blurs the tracks, for a map smaller than one pixel per block
	 * @param tooltips  false while a menu of the map screen is open
	 * @return whether a tooltip was drawn
	 */
	static boolean render(PoseStack pose, MapView view, ResourceKey<Level> dimension, TrainMapButton button, boolean smooth, boolean tooltips) {
		boolean depth = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
		boolean blend = GL11.glIsEnabled(GL11.GL_BLEND);
		RenderSystem.enableDepthTest();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1, 1, 1, 1);

		// the tracks are drawn on the first tick of an open map
		List<Component> tooltip = TrainMapClient.isShown() && TrainMapTracks.dimension() == dimension ? renderWorld(pose, view, smooth) : List.of();
		button.draw(pose);
		int tooltipY = view.mouseY();
		if (button.isHovered(view.mouseX(), view.mouseY())) {
			tooltip = List.of(text("toggle").component());
			tooltipY += 20;
		}
		boolean show = tooltips && !tooltip.isEmpty();
		if (show) {
			RemovedGuiUtils.drawHoveringText(pose, tooltip, view.mouseX(), tooltipY, view.width(), view.height(), TOOLTIP_WIDTH, Minecraft.getInstance().font);
		}

		RenderSystem.setShaderColor(1, 1, 1, 1);
		if (depth) RenderSystem.enableDepthTest();
		else RenderSystem.disableDepthTest();
		if (blend) RenderSystem.enableBlend();
		else RenderSystem.disableBlend();
		return show;
	}

	private static List<Component> renderWorld(PoseStack pose, MapView view, boolean smooth) {
		pose.pushPose();
		pose.scale((float) view.scale(), (float) view.scale(), 1);
		TrainMapTracks.draw(pose, view, smooth);
		Train train = drawTrains(pose, view);
		GlobalStation station = drawStations(pose, view, train == null);
		pose.popPose();
		if (train != null) return describe(train);
		return station == null ? List.of() : List.of(Component.literal(station.name));
	}

	/** @return the station under the mouse */
	@Nullable
	private static GlobalStation drawStations(PoseStack pose, MapView view, boolean pick) {
		GlobalStation hovered = null;
		for (TrackGraph graph : CreateClient.RAILWAYS.trackNetworks.values()) {
			for (GlobalStation station : graph.getPoints(EdgePointType.STATION)) {
				TrackNode node = graph.locateNode(station.edgeLocation.getFirst());
				TrackNode other = graph.locateNode(station.edgeLocation.getSecond());
				if (node == null || other == null || node.getLocation().dimension != TrainMapTracks.dimension()) continue;
				TrackEdge edge = graph.getConnection(Couple.create(node, other));
				if (edge == null) continue;
				double at = station.getLocationOn(edge);
				Vec3 pos = edge.getPosition(graph, at / edge.getLength());
				int x = Mth.floor(pos.x);
				int z = Mth.floor(pos.z);
				if (!view.sees(x, z)) continue;
				Vec3 along = edge.getDirectionAt(at).normalize();
				double angle = Math.toDegrees(Math.atan2(along.z, along.x)) + 90 + (station.isPrimary(node) ? 180 : 0);
				int eighths = Mth.positiveModulo(Mth.floor(0.5 + angle / 45), 8);
				boolean diagonal = eighths % 2 != 0;
				TrainMapSprite sprite = diagonal ? TrainMapSprite.STATION_DIAGONAL : TrainMapSprite.STATION;
				boolean here = pick && hovered == null
						&& Math.max(Math.abs(view.mouseBlockX() - x - 0.5), Math.abs(view.mouseBlockZ() - z - 0.5)) < 2.5;
				pose.pushPose();
				pose.translate(x - 2 - view.left(), z - 2 - view.top(), 5);
				pose.translate(sprite.width / 2.0, sprite.height / 2.0, 0);
				pose.mulPose(Vector3f.ZP.rotationDegrees(90 * (eighths / 2)));
				pose.translate(-sprite.width / 2.0, -sprite.height / 2.0, 0);
				sprite.draw(pose, 0, 0);
				if (here) {
					pose.translate(0, 0, 5);
					(diagonal ? TrainMapSprite.STATION_DIAGONAL_HOVERED : TrainMapSprite.STATION_HOVERED).draw(pose, -1, -1);
					hovered = station;
				}
				pose.popPose();
			}
		}
		return hovered;
	}

	/** @return the train under the mouse */
	@Nullable
	private static Train drawTrains(PoseStack pose, MapView view) {
		Train hovered = null;
		double time = TrainMapTrains.time();
		ResourceKey<Level> dimension = TrainMapTracks.dimension();
		for (Train train : CreateClient.RAILWAYS.trains.values()) {
			TrainMapEntry entry = TrainMapTrains.get(train.id);
			if (entry == null) continue;
			int carriages = Math.min(entry.carriages(), train.carriages.size());
			double height = 0;
			for (int i = 0; i < carriages; i++) height += (entry.position(i, true, time).y + entry.position(i, false, time).y) / (2 * carriages);
			Vec3 head = null;
			int color = CarriageSprite.color(train.id);
			for (int i = 0; i < carriages; i++) {
				if (entry.dimensions.get(i) != dimension) continue;
				Vec3 front = entry.position(i, true, time);
				Vec3 rear = entry.position(i, false, time);
				if (!view.sees(front.x, front.z) && !view.sees(rear.x, rear.z)) continue;
				if (i == (entry.backwards ? carriages - 1 : 0)) head = entry.backwards ? rear : front;

				int turn = CarriageSprite.turn(front, rear);
				// a derailed train spins
				if (entry.state == TrainMapEntry.State.DERAILED) {
					turn = Mth.positiveModulo((AnimationTickHolder.getTicks() / 8 + i * 3) * (i % 2 == 0 ? 1 : -1), 8);
				}
				Carriage carriage = train.carriages.get(i);
				CarriageSprite sprite = new CarriageSprite(turn, carriage.bogeySpacing + 1);
				Vec3 middle = front.add(rear).scale(0.5);
				drawCarriage(pose, sprite, color, middle.x - view.left(), middle.z - view.top(), 10 + height / 512 + layer(middle.z));
				if (hovered == null && sprite.contains(view.mouseBlockX() - middle.x, view.mouseBlockZ() - middle.z)) hovered = train;
			}
			if (head != null && entry.signal != TrainMapEntry.Signal.NOT_WAITING) {
				pose.pushPose();
				pose.translate(head.x - 0.5 - view.left(), head.z - 0.5 - view.top(), 20 + layer(head.z));
				TrainMapSprite.SIGNAL.draw(pose, 0, -3);
				pose.popPose();
			}
		}
		return hovered;
	}

	/** Further south is further up: 0 to 8. */
	private static double layer(double z) {
		return Mth.positiveModulo(z, 8192) / 1024;
	}

	private static void drawCarriage(PoseStack pose, CarriageSprite sprite, int color, double x, double y, double depth) {
		RenderSystem.setShaderTexture(0, Create6Looks.TRAIN_MAP);
		pose.pushPose();
		pose.translate(x - sprite.pivotX(), y - sprite.pivotY(), depth);
		for (int piece = 0; piece < sprite.pieces; piece++) {
			GuiComponent.blit(pose, sprite.x(piece), sprite.y(piece), sprite.sheetX(color), sprite.sheetY(color, piece),
					CarriageSprite.PIECE, CarriageSprite.PIECE, SHEET_WIDTH, SHEET_HEIGHT);
		}
		pose.popPose();
	}

	private static List<Component> describe(Train train) {
		List<Component> out = new ArrayList<>();
		TrainMapEntry entry = TrainMapTrains.get(train.id);
		if (entry == null) return out;
		Lang.text(train.name.getString()).color(PALE).addTo(out);
		if (!entry.owner.isBlank()) line(out, BLUE, "owner", entry.owner);
		switch (entry.state) {
			case CONDUCTOR_MISSING -> line(out, ORANGE, "conductor_missing");
			case DERAILED -> line(out, ORANGE, "derailed");
			case NAVIGATION_FAILED -> line(out, ORANGE, "navigation_failed");
			case SCHEDULE_INTERRUPTED -> line(out, ORANGE, "schedule_interrupted");
			case RUNNING_MANUALLY -> {
				line(out, BLUE, "player_controlled");
				describeTrip(out, entry);
			}
			case RUNNING -> describeTrip(out, entry);
		}
		return out;
	}

	private static void describeTrip(List<Component> out, TrainMapEntry entry) {
		if (!entry.station.isBlank()) {
			if (entry.stationDistance == 0) line(out, DARK_BLUE, "at_station", entry.station);
			else line(out, DARK_BLUE, "to_station", entry.station, entry.stationDistance);
		}
		if (entry.signal != TrainMapEntry.Signal.NOT_WAITING) {
			line(out, ORANGE, "waiting_at_signal");
			Train other = entry.waitingFor == null ? null : CreateClient.RAILWAYS.trains.get(entry.waitingFor);
			if (entry.signal == TrainMapEntry.Signal.WAITING_FOR_REDSTONE) line(out, BLUE, "redstone_powered");
			else if (other != null) line(out, BLUE, "other_train", other.name.getString());
			else if (entry.signal == TrainMapEntry.Signal.CHAIN_SIGNAL) line(out, BLUE, "section_beyond_taken");
			else line(out, BLUE, "section_taken");
		}
		if (entry.fueled) line(out, DARK_BLUE, "fueled");
	}

	private static void line(List<Component> out, int color, String key, Object... args) {
		text(key, args).color(color).addTo(out);
	}

	private static LangBuilder text(String key, Object... args) {
		return Lang.builder(CreativeEngineering.MODID).translate("train_map." + key, args);
	}
}
