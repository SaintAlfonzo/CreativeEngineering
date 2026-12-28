// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.PathsConfig;
import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import com.SaintAlfonzo.creativepaths.graph.SignRules;
import com.SaintAlfonzo.creativepaths.graph.TravelCheck;
import com.SaintAlfonzo.creativepaths.net.PathsNet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The destination list and travel between signs (D115, R76: undiscovered signs cannot be traveled to). The travel itself
 * is Via Romana 1.1.3's own fade, started through {@link ViaRomanaBridge}; when that is not reachable, or the player has
 * not arrived after {@link #ARRIVE_TICKS}, the server teleports the player and applies 1.1.3's fatigue itself.
 */
public final class Travel {

	private static final int ARRIVE_TICKS = 60;

	/** A travel under way: where the player must end up, and by when. */
	private record Pending(ServerLevel level, Vec3 spot, long deadline) {
	}

	private static final Map<UUID, Pending> PENDING = new HashMap<>();

	private Travel() {
	}

	public static boolean traveling(ServerPlayer player) {
		return PENDING.containsKey(player.getUUID()) || ViaRomanaBridge.fading(player);
	}

	/** Whether the player stands within reach of the sign block. */
	public static boolean atSign(ServerPlayer player, BlockPos sign) {
		double reach = PathsConfig.SIGN_REACH.get();
		return player.distanceToSqr(Vec3.atCenterOf(sign)) <= reach * reach;
	}

	/** The destinations of a sign for this player, as list rows. Signs whose block is gone lose their sign on the way. */
	public static List<PathsNet.Entry> destinations(ServerPlayer player, PathGraph.Node from) {
		ServerLevel level = player.getLevel();
		PathData data = PathData.get(level);
		List<PathsNet.Entry> out = new ArrayList<>();
		for (SignRules.Destination d : SignRules.destinations(data.graph, from, player.getStringUUID(), data.discovered(player.getUUID()))) {
			BlockPos pos = new BlockPos(d.node().x, d.node().y, d.node().z);
			if (level.isLoaded(pos) && !Signs.isSign(level.getBlockState(pos))) {
				PathsServer.dropSign(level, pos);
				continue;
			}
			out.add(new PathsNet.Entry(pos, Signs.shownName(d.node()), d.node().sign.icon(), (int) Math.round(d.distance())));
		}
		return out;
	}

	/** From the client's list: travels, and tells the player why not. */
	public static void byPlayer(ServerPlayer player, BlockPos from, BlockPos to) {
		TravelCheck.Result r = travel(player, from, to);
		if (r != TravelCheck.Result.OK) {
			player.displayClientMessage(Component.translatable("message.creativepaths.travel." + r.key()), true);
		}
	}

	/** Checks the request (brief section 13) and starts the travel. */
	public static TravelCheck.Result travel(ServerPlayer player, BlockPos from, BlockPos to) {
		ServerLevel level = player.getLevel();
		PathData data = PathData.get(level);
		boolean active = PathsServer.active();
		if (active) OldLinks.read(level, from);
		PathGraph.Node start = data.signAt(from);
		boolean atStart = start != null && atSign(player, from);
		if (atStart) data.discover(player.getUUID(), from);
		PathGraph.Node target = data.signAt(to);
		Entity vehicle = player.getVehicle();
		boolean known = target != null && target.id != (start == null ? -1 : start.id);
		boolean stands = known && Signs.isSign(level.getBlockState(to));
		Vec3 spot = stands ? standSpot(level, to) : null;
		TravelCheck.Facts facts = new TravelCheck.Facts(active, start != null, atStart, Charting.charting(player), traveling(player),
				ViaRomanaBridge.fatigued(player), ViaRomanaBridge.dimensionAllowed(level.dimension().location()),
				vehicle == null || ViaRomanaBridge.entityAllowed(vehicle), known,
				known && data.discovered(player.getUUID()).contains(to.asLong()),
				known && start != null && data.graph.network(start.id).contains(target.id),
				known && SignRules.visibleTo(target.sign, player.getStringUUID()), stands, spot != null);
		TravelCheck.Result r = TravelCheck.check(facts);
		if (r == TravelCheck.Result.OK) go(player, level, spot, to);
		return r;
	}

	private static void go(ServerPlayer player, ServerLevel level, Vec3 spot, BlockPos sign) {
		PENDING.put(player.getUUID(), new Pending(level, spot, level.getGameTime() + ARRIVE_TICKS));
		if (!ViaRomanaBridge.startFade(player, spot.x, spot.y, spot.z, sign.getX(), sign.getY(), sign.getZ())) arrive(player, level, spot);
		CreativePaths.LOGGER.info("[creativepaths] {} travels to {}", player.getGameProfile().getName(), sign.toShortString());
	}

	/** Our own teleport: vehicle first when 1.1.3 allows it, else the player alone; then fatigue. */
	private static void arrive(ServerPlayer player, ServerLevel level, Vec3 spot) {
		PENDING.remove(player.getUUID());
		if (player.getLevel() != level) return;
		Entity vehicle = player.getVehicle();
		if (vehicle != null && ViaRomanaBridge.entityAllowed(vehicle)) {
			vehicle.teleportTo(spot.x, spot.y, spot.z);
		} else {
			if (vehicle != null) player.stopRiding();
			player.teleportTo(level, spot.x, spot.y, spot.z, player.getYRot(), player.getXRot());
		}
		ViaRomanaBridge.applyFatigue(player);
	}

	/** From the server player tick: done when arrived, our own teleport when the deadline passed. */
	public static void tick(ServerPlayer player) {
		if (PENDING.isEmpty()) return;
		Pending p = PENDING.get(player.getUUID());
		if (p == null) return;
		if (player.getLevel() != p.level) {
			PENDING.remove(player.getUUID());
			return;
		}
		if (player.position().distanceToSqr(p.spot) < 9) {
			PENDING.remove(player.getUUID());
			// 1.1.3 skips its fatigue while its world value is still 0; the same effect and length from its config here.
			ViaRomanaBridge.applyFatigue(player);
			return;
		}
		if (p.level.getGameTime() >= p.deadline) arrive(player, p.level, p.spot);
	}

	/**
	 * A place to stand next to the sign: feet and head free, ground under the feet that the game's own path finder calls
	 * walkable (no fire, lava, cactus or open drop). Nearest first, the sign's own block last.
	 */
	@Nullable
	public static Vec3 standSpot(ServerLevel level, BlockPos sign) {
		List<BlockPos> candidates = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(sign.offset(-2, -1, -2), sign.offset(2, 1, 2))) candidates.add(p.immutable());
		candidates.sort(Comparator.comparingDouble((BlockPos p) -> p.equals(sign) ? 1e9 : p.distSqr(sign)));
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (BlockPos p : candidates) {
			m.set(p);
			if (WalkNodeEvaluator.getBlockPathTypeStatic(level, m) != BlockPathTypes.WALKABLE) continue;
			BlockPos head = p.above();
			if (!level.getBlockState(head).getCollisionShape(level, head).isEmpty() || !level.getFluidState(head).isEmpty()) continue;
			if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty() || !level.getFluidState(p).isEmpty()) continue;
			return new Vec3(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		}
		return null;
	}

	public static void forget(UUID player) {
		PENDING.remove(player);
	}

	public static void clear() {
		PENDING.clear();
	}
}
