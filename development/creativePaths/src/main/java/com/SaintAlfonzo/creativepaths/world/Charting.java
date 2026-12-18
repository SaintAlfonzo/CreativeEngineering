// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.PathsConfig;
import com.SaintAlfonzo.creativepaths.graph.ChartSession;
import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import com.SaintAlfonzo.creativepaths.item.ChartingMapItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Charting with the Charting Map (design section 4 "Charting"): start from a sign, a node or open path; a node every
 * {@code nodeSpacing} blocks while enough of the ground is path; finishing at a sign or near a node joins the networks.
 * Every position is the server's own view of the player. The graph changes only when a walk finishes well.
 */
public final class Charting {

	/** A walk under way. {@code startSign} is the sign block it started at, when it started at one. */
	private record Active(ChartSession session, ResourceKey<Level> dimension, @Nullable BlockPos startSign) {
	}

	private static final Map<UUID, Active> ACTIVE = new HashMap<>();
	/** Ticks between two samples of a charting player. */
	private static final int SAMPLE_TICKS = 4;

	private Charting() {
	}

	public static boolean charting(ServerPlayer player) {
		return ACTIVE.containsKey(player.getUUID());
	}

	/** The block the player stands in. */
	private static BlockPos feet(ServerPlayer player) {
		return new BlockPos(player.getBlockX(), (int) Math.floor(player.getY() + 1.0E-3), player.getBlockZ());
	}

	private static ChartSession.Point point(BlockPos p) {
		return new ChartSession.Point(p.getX(), p.getY(), p.getZ());
	}

	/** Result keys: started, already, map, low_quality, off, dimension. */
	public static String start(ServerPlayer player) {
		if (!PathsServer.active()) return "off";
		if (!ChartingMapItem.holding(player)) return "map";
		if (charting(player)) return "already";
		ServerLevel level = player.getLevel();
		if (!ViaRomanaBridge.dimensionAllowed(level.dimension().location())) return "dimension";
		PathData data = PathData.get(level);
		BlockPos feet = feet(player);
		BlockPos sign = Signs.near(level, feet);
		long startNode = -1;
		ChartSession.Point start;
		if (sign != null) {
			PathGraph.Node n = data.graph.at(sign.getX(), sign.getY(), sign.getZ());
			if (n != null) startNode = n.id;
			start = point(sign);
		} else {
			PathGraph.Node near = data.graph.nearest(player.getX(), player.getY(), player.getZ(), PathsConfig.NODE_REACH.get());
			if (near != null) {
				startNode = near.id;
				start = new ChartSession.Point(near.x, near.y, near.z);
			} else {
				if (PathCheck.quality(level, feet, PathsConfig.CHECK_RADIUS.get()) < PathsConfig.PATH_QUALITY.get()) return "low_quality";
				start = point(feet);
			}
		}
		ACTIVE.put(player.getUUID(), new Active(new ChartSession(startNode, start, PathsConfig.rules()), level.dimension(), sign));
		return "started";
	}

	public static boolean cancel(ServerPlayer player) {
		return ACTIVE.remove(player.getUUID()) != null;
	}

	/** Result keys: ok, map, not_charting, off, dimension, or a {@link ChartSession.Result} key. */
	public static String finish(ServerPlayer player) {
		if (!PathsServer.active()) return "off";
		Active a = ACTIVE.get(player.getUUID());
		if (a == null) return "not_charting";
		if (!ChartingMapItem.holding(player)) return "map";
		ServerLevel level = player.getLevel();
		if (!level.dimension().equals(a.dimension)) {
			ACTIVE.remove(player.getUUID());
			return "dimension";
		}
		sample(player, a);
		PathData data = PathData.get(level);
		BlockPos feet = feet(player);
		BlockPos endSign = Signs.near(level, feet);
		if (endSign != null && endSign.equals(a.startSign)) endSign = null;
		PathGraph.Node endNode = null;
		ChartSession.Point end;
		if (endSign != null) {
			end = point(endSign);
		} else {
			endNode = data.graph.nearest(player.getX(), player.getY(), player.getZ(), PathsConfig.NODE_REACH.get());
			if (endNode != null && endNode.id == a.session.startNode) endNode = null;
			end = endNode != null ? new ChartSession.Point(endNode.x, endNode.y, endNode.z) : point(feet);
		}
		ChartSession.Result result = a.session.finish(end);
		ACTIVE.remove(player.getUUID());
		if (result != ChartSession.Result.OK) return result.key();
		commit(player, level, data, a, endSign, endNode, end);
		return "ok";
	}

	private static void commit(ServerPlayer player, ServerLevel level, PathData data, Active a, @Nullable BlockPos endSign,
							   @Nullable PathGraph.Node endNode, ChartSession.Point end) {
		String owner = player.getStringUUID();
		PathGraph.Node first;
		if (a.startSign != null) first = Signs.ensure(data, level, a.startSign, owner);
		else if (a.session.startNode >= 0 && data.graph.get(a.session.startNode) != null) first = data.graph.get(a.session.startNode);
		else first = node(data, level, a.session.start, (float) a.session.quality());
		PathGraph.Node prev = first;
		List<ChartSession.Point> pending = a.session.pending();
		List<Float> quality = a.session.pendingQuality();
		for (int i = 0; i < pending.size(); i++) {
			PathGraph.Node n = node(data, level, pending.get(i), quality.get(i));
			if (n.id != prev.id) data.graph.connect(prev.id, n.id, PathGraph.EdgeKind.CHARTED);
			prev = n;
		}
		PathGraph.Node last;
		if (endSign != null) last = Signs.ensure(data, level, endSign, owner);
		else if (endNode != null) last = endNode;
		else last = node(data, level, end, (float) a.session.quality());
		if (last.id != prev.id) data.graph.connect(prev.id, last.id, PathGraph.EdgeKind.CHARTED);
		// Charting again between the two ends of a 1.1.3 link replaces its dashed edge (R77).
		// With no node between them, connect() above already turned it into a charted edge.
		if (first.edges().get(last.id) == PathGraph.EdgeKind.OLD_LINK) data.graph.disconnect(first.id, last.id);
		if (first.sign != null) data.discover(player.getUUID(), new BlockPos(first.x, first.y, first.z));
		if (last.sign != null) data.discover(player.getUUID(), new BlockPos(last.x, last.y, last.z));
		data.signsChanged();
		CreativePaths.LOGGER.info("[creativepaths] {} charted {} nodes in {}", player.getGameProfile().getName(), pending.size() + 2,
				level.dimension().location());
	}

	/** An existing node at the point, or a new one. */
	private static PathGraph.Node node(PathData data, ServerLevel level, ChartSession.Point p, float quality) {
		PathGraph.Node n = data.graph.at(p.x(), p.y(), p.z());
		if (n != null) return n;
		n = data.graph.add(p.x(), p.y(), p.z());
		n.quality = quality;
		n.clearance = PathCheck.clearance(level, new BlockPos(p.x(), p.y(), p.z()));
		data.setDirty();
		return n;
	}

	private static void sample(ServerPlayer player, Active a) {
		BlockPos feet = feet(player);
		float q = PathCheck.quality(player.getLevel(), feet, PathsConfig.CHECK_RADIUS.get());
		a.session.sample(point(feet), q);
	}

	/** From the server player tick. */
	public static void tick(ServerPlayer player) {
		if (ACTIVE.isEmpty() || player.tickCount % SAMPLE_TICKS != 0) return;
		Active a = ACTIVE.get(player.getUUID());
		if (a == null) return;
		if (!player.getLevel().dimension().equals(a.dimension)) {
			ACTIVE.remove(player.getUUID());
			player.displayClientMessage(Component.translatable("message.creativepaths.chart.dimension"), true);
			return;
		}
		if (player.isPassenger() || player.getAbilities().flying || player.isSwimming()) return;
		sample(player, a);
	}

	public static void forget(UUID player) {
		ACTIVE.remove(player);
	}

	public static void clear() {
		ACTIVE.clear();
	}
}
