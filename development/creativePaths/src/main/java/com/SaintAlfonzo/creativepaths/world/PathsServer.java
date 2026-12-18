// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.world;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.PathsConfig;
import com.SaintAlfonzo.creativepaths.donor.Donor;
import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import com.SaintAlfonzo.creativepaths.graph.SignRules;
import com.SaintAlfonzo.creativepaths.net.PathsNet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The server side of the addon: the on/off switch (the server decides from its own donor file and tells each client),
 * the taken-over sign clicks, sign breaking, old links on chunk load, and the sign lists the clients need.
 */
public final class PathsServer {

	private static boolean decided, active;
	/** Players whose game has the donor too, so screens may open for them. */
	private static final Map<UUID, Boolean> CLIENT_DONOR = new HashMap<>();
	/** Last left click per player (game time), so one click is one action. */
	private static final Map<UUID, Long> LAST_CLICK = new HashMap<>();
	/** Sign positions of chunks that loaded, read on the next tick. */
	private static final ArrayDeque<Object[]> CHUNK_SIGNS = new ArrayDeque<>();

	private PathsServer() {
	}

	public static boolean active() {
		return active;
	}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onServerTick);
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onPlayerTick);
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onLogin);
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onLogout);
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onDimension);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, PathsServer::onLeftClick);
		MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, PathsServer::onBreak);
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onChunkLoad);
		MinecraftForge.EVENT_BUS.addListener(PathsServer::onStopped);
	}

	// ---- switch ------------------------------------------------------------------------------------------------------

	private static void decide(MinecraftServer server) {
		decided = true;
		active = Donor.present();
		if (active) {
			ViaRomanaBridge.takeOverClicks(true);
			CreativePaths.LOGGER.info("[creativepaths] on: Via Romana 2.2.3 donor in place");
		} else {
			CreativePaths.LOGGER.warn("[creativepaths] off, Via Romana 1.1.3 works as before: the donor jar is not usable:{}", Donor.problems());
		}
		for (ServerPlayer p : server.getPlayerList().getPlayers()) greet(p);
	}

	private static void greet(ServerPlayer player) {
		PathsNet.send(player, new PathsNet.Status(active));
		if (!active) player.sendSystemMessage(Donor.missingLine(player.server.isDedicatedServer() ? "the server" : "this game"));
	}

	public static void onReady(ServerPlayer player, boolean donor) {
		CLIENT_DONOR.put(player.getUUID(), donor);
		if (active) sendSigns(player);
	}

	/** Whether screens may open for this player: the addon is on and the player's game has the donor. */
	public static boolean screens(ServerPlayer player) {
		return active && CLIENT_DONOR.getOrDefault(player.getUUID(), false);
	}

	// ---- events -------------------------------------------------------------------------------------------------------

	private static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) return;
		MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
		if (server == null) return;
		if (!decided) {
			if (Donor.decided()) decide(server);
			return;
		}
		if (!active) return;
		int budget = 64;
		while (!CHUNK_SIGNS.isEmpty() && budget-- > 0) {
			Object[] item = CHUNK_SIGNS.poll();
			@SuppressWarnings("unchecked")
			ServerLevel level = server.getLevel((ResourceKey<Level>) item[0]);
			if (level != null) OldLinks.read(level, (BlockPos) item[1]);
		}
		for (ServerLevel level : server.getAllLevels()) {
			if (!PathData.get(level).takeSignsChanged()) continue;
			for (ServerPlayer p : level.players()) if (CLIENT_DONOR.containsKey(p.getUUID())) sendSigns(p);
		}
	}

	private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
		Charting.tick(player);
		Travel.tick(player);
	}

	private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player && decided) greet(player);
	}

	private static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		UUID id = event.getEntity().getUUID();
		CLIENT_DONOR.remove(id);
		LAST_CLICK.remove(id);
		Charting.forget(id);
		Travel.forget(id);
	}

	private static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		if (event.getEntity() instanceof ServerPlayer player && active && CLIENT_DONOR.containsKey(player.getUUID())) sendSigns(player);
	}

	/** A left click on a network sign opens the destination list; sneaking players mine it as usual. */
	private static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
		if (!active || !(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
		BlockPos pos = event.getPos();
		if (!Signs.isSign(level.getBlockState(pos)) || player.isShiftKeyDown()) return;
		OldLinks.read(level, pos);
		PathData data = PathData.get(level);
		PathGraph.Node node = data.signAt(pos);
		if (node == null) return;
		event.setCanceled(true);
		long now = level.getGameTime();
		Long last = LAST_CLICK.put(player.getUUID(), now);
		if (last != null && now - last < 10) return;
		openList(player, level, pos);
	}

	/** Discovers the sign and sends its destination list (or says why not). */
	public static void openList(ServerPlayer player, ServerLevel level, BlockPos pos) {
		PathData data = PathData.get(level);
		PathGraph.Node node = data.signAt(pos);
		if (node == null) return;
		if (data.discover(player.getUUID(), pos)) {
			player.displayClientMessage(Component.translatable("message.creativepaths.discovered", Signs.shownName(node)), true);
		}
		if (!screens(player)) {
			player.sendSystemMessage(Donor.missingLine("your game"));
			return;
		}
		if (Charting.charting(player)) {
			player.displayClientMessage(Component.translatable("message.creativepaths.travel.charting"), true);
			return;
		}
		PathsNet.send(player, new PathsNet.OpenList(pos, Signs.shownName(node), Travel.destinations(player, node)));
	}

	private static void onBreak(BlockEvent.BreakEvent event) {
		if (!active || !(event.getLevel() instanceof ServerLevel level) || !Signs.isSign(event.getState())) return;
		BlockEntity be = level.getBlockEntity(event.getPos());
		if (be != null && OldLinks.hasData(be)) OldLinks.clear(be);
		dropSign(level, event.getPos());
	}

	/**
	 * The sign is gone: its node keeps the path but loses the sign; a node that only stood for a 1.1.3 link goes, and so
	 * does a partner left without edges and without a sign.
	 */
	public static void dropSign(ServerLevel level, BlockPos pos) {
		PathData data = PathData.get(level);
		PathGraph.Node n = data.graph.at(pos.getX(), pos.getY(), pos.getZ());
		if (n == null) return;
		n.sign = null;
		boolean onlyOld = n.edges().values().stream().allMatch(k -> k == PathGraph.EdgeKind.OLD_LINK);
		if (onlyOld) {
			List<Long> partners = new ArrayList<>(n.edges().keySet());
			data.graph.remove(n.id);
			for (long id : partners) {
				PathGraph.Node o = data.graph.get(id);
				if (o != null && o.edges().isEmpty() && o.sign == null) data.graph.remove(id);
			}
		}
		data.signsChanged();
	}

	private static void onChunkLoad(ChunkEvent.Load event) {
		if (!active || !(event.getLevel() instanceof ServerLevel level) || !(event.getChunk() instanceof LevelChunk chunk)) return;
		for (BlockEntity be : chunk.getBlockEntities().values()) {
			if (OldLinks.hasData(be)) CHUNK_SIGNS.add(new Object[] {level.dimension(), be.getBlockPos()});
		}
	}

	private static void onStopped(ServerStoppedEvent event) {
		decided = false;
		active = false;
		CLIENT_DONOR.clear();
		LAST_CLICK.clear();
		CHUNK_SIGNS.clear();
		Charting.clear();
		Travel.clear();
		ViaRomanaBridge.takeOverClicks(false);
	}

	// ---- signs ---------------------------------------------------------------------------------------------------------

	private static void sendSigns(ServerPlayer player) {
		PathData data = PathData.get(player.getLevel());
		Set<Long> positions = new HashSet<>();
		for (PathGraph.Node n : data.graph.all()) if (n.sign != null) positions.add(new BlockPos(n.x, n.y, n.z).asLong());
		PathsNet.send(player, new PathsNet.Signs(new ArrayList<>(positions)));
	}

	/**
	 * Right click with the Charting Map on a sign that is not on a network: joins it to the nearest node within twice
	 * the node reach. Result keys: added, no_node, off.
	 */
	public static String addSign(ServerPlayer player, ServerLevel level, BlockPos pos) {
		if (!active) return "off";
		PathData data = PathData.get(level);
		PathGraph.Node near = data.graph.nearest(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, PathsConfig.NODE_REACH.get() * 2.0);
		if (near == null) return "no_node";
		PathGraph.Node sign = Signs.ensure(data, level, pos, player.getStringUUID());
		if (sign.id != near.id) data.graph.connect(sign.id, near.id, PathGraph.EdgeKind.CHARTED);
		data.discover(player.getUUID(), pos);
		data.signsChanged();
		return "added";
	}

	/** Right click with the Charting Map on a network sign: the editor, read-only for players who may not change it. */
	public static void openEdit(ServerPlayer player, ServerLevel level, BlockPos pos) {
		PathGraph.Node n = PathData.get(level).signAt(pos);
		if (n == null) return;
		if (!screens(player)) {
			player.sendSystemMessage(Donor.missingLine("your game"));
			return;
		}
		boolean may = SignRules.mayEdit(n.sign, player.getStringUUID(), player.hasPermissions(2));
		PathsNet.send(player, new PathsNet.OpenEdit(pos, n.sign.name(), n.sign.icon(), n.sign.access(), may));
	}

	/** The edit message: linker or operator, the player still at the sign, a plain name of at most 32 characters, a known icon. */
	public static void onEditSign(ServerPlayer player, PathsNet.EditSign m) {
		String result = edit(player, m.pos(), m.name(), m.icon(), m.access());
		player.displayClientMessage(Component.translatable("message.creativepaths.edit." + result), true);
	}

	/** Result keys: ok, off, not_linked, too_far, not_allowed, bad_name, bad_icon, bad_access. */
	public static String edit(ServerPlayer player, BlockPos pos, String name, String icon, String access) {
		if (!active) return "off";
		ServerLevel level = player.getLevel();
		PathData data = PathData.get(level);
		PathGraph.Node n = data.signAt(pos);
		if (n == null) return "not_linked";
		if (!Travel.atSign(player, pos)) return "too_far";
		if (!SignRules.mayEdit(n.sign, player.getStringUUID(), player.hasPermissions(2))) return "not_allowed";
		if (!SignRules.validName(name)) return "bad_name";
		if (!SignRules.validIcon(icon)) return "bad_icon";
		if (!SignRules.validAccess(access)) return "bad_access";
		String owner = n.sign.owner().isEmpty() ? player.getStringUUID() : n.sign.owner();
		n.sign = new PathGraph.Sign(name, icon, access, owner);
		data.setDirty();
		return "ok";
	}
}
