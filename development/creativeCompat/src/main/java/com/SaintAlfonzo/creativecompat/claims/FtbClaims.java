// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.claims;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import dev.ftb.mods.ftbchunks.client.map.MapManager;
import dev.ftb.mods.ftbchunks.net.RequestChunkChangePacket;
import dev.ftb.mods.ftbchunks.net.SendChunkPacket;
import dev.ftb.mods.ftblibrary.math.XZ;
import dev.ftb.mods.ftbteams.data.ClientTeam;
import dev.ftb.mods.ftbteams.data.ClientTeamManager;
import dev.ftb.mods.ftbteams.event.TeamEvent;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;
import xaero.map.WorldMapSession;
import xaero.map.gui.GuiMap;
import xaero.map.gui.MapTileSelection;
import xaero.map.gui.dropdown.rightclick.RightClickOption;
import xaero.map.highlight.ChunkHighlighter;
import xaero.map.world.MapDimension;

/**
 * FTB Chunks' claims on Xaero's World Map: drawn there ({@link Highlighter}) and changed there ({@link #addOptions}, the
 * menu of a selection of chunks). The claims are the ones FTB Chunks sends the client. Client only, loaded with FTB
 * Chunks, FTB Teams and Xaero's World Map.
 */
public final class FtbClaims {

	private static final ClaimStore<ResourceKey<Level>> CLAIMS = new ClaimStore<>();
	/** Of 255: how much of the team's color covers a chunk, and its edge. */
	private static final int FILL = 90, EDGE = 200;
	private static final int WHITE = 0xFFFFFF;
	/** Chunks one request may name. */
	private static final int MOST = 1024;

	private FtbClaims() {}

	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> CLAIMS.clear());
		TeamEvent.CLIENT_PROPERTIES_CHANGED.register(event -> redrawAll());
	}

	private static boolean on() {
		return CompatConfig.CLAIMS.onXaerosMap.get();
	}

	// ------------------------------------------------------------------ what the server says (mixin/FtbChunksClaimsMixin)

	public static void received(ResourceKey<Level> dimension, SendChunkPacket.SingleChunk chunk, UUID team) {
		CLAIMS.put(dimension, chunk.x, chunk.z, Util.NIL_UUID.equals(team) ? null : team);
		MapDimension map = map(dimension);
		if (map == null) return;
		// the edges of the neighbors change too
		for (int x = chunk.x - 1 >> 5; x <= chunk.x + 1 >> 5; x++) {
			for (int z = chunk.z - 1 >> 5; z <= chunk.z + 1 >> 5; z++) map.getHighlightHandler().clearCachedHash(x, z);
		}
	}

	private static MapDimension map(ResourceKey<Level> dimension) {
		WorldMapSession session = WorldMapSession.getCurrentSession();
		return session == null || !session.isUsable() ? null : session.getMapProcessor().getMapWorld().getDimension(dimension);
	}

	private static void redrawAll() {
		Minecraft game = Minecraft.getInstance();
		MapDimension map = game.level == null ? null : map(game.level.dimension());
		if (map != null) map.getHighlightHandler().clearCachedHashes();
	}

	private static ClientTeam team(UUID id) {
		ClientTeamManager teams = ClientTeamManager.INSTANCE;
		return teams == null ? null : teams.getTeam(id);
	}

	private static int color(UUID id) {
		ClientTeam team = team(id);
		return team == null ? WHITE : team.getColor() & WHITE;
	}

	// ------------------------------------------------------------------ drawing (mixin/XaeroHighlighterRegistryMixin)

	public static final class Highlighter extends ChunkHighlighter {

		public Highlighter() {
			// also over parts of the map the player has not seen
			super(true);
		}

		@Override
		public int calculateRegionHash(ResourceKey<Level> dimension, int regionX, int regionZ) {
			return on() ? CLAIMS.hash(dimension, regionX, regionZ, FtbClaims::color) : 0;
		}

		@Override
		public boolean regionHasHighlights(ResourceKey<Level> dimension, int regionX, int regionZ) {
			return on() && CLAIMS.hasRegion(dimension, regionX, regionZ);
		}

		@Override
		public boolean chunkIsHighlit(ResourceKey<Level> dimension, int x, int z) {
			return on() && CLAIMS.get(dimension, x, z) != null;
		}

		@Override
		protected int[] getColors(ResourceKey<Level> dimension, int x, int z) {
			UUID team = on() ? CLAIMS.get(dimension, x, z) : null;
			if (team == null) return null;
			int rgb = color(team);
			// Xaero's order: blue, green, red, alpha
			int color = (rgb & 0xFF) << 24 | (rgb >> 8 & 0xFF) << 16 | (rgb >> 16 & 0xFF) << 8;
			int[] colors = {color | FILL, color | FILL, color | FILL, color | FILL, color | FILL};
			boolean[] borders = CLAIMS.borders(dimension, x, z, team);
			for (int side = 0; side < borders.length; side++) if (borders[side]) colors[side + 1] = color | EDGE;
			return colors;
		}

		@Override
		public Component getChunkHighlightSubtleTooltip(ResourceKey<Level> dimension, int x, int z) {
			UUID id = CLAIMS.get(dimension, x, z);
			if (id == null) return null;
			ClientTeam team = team(id);
			int color = color(id);
			return Component.literal("\u25A1 ").withStyle(style -> style.withColor(color))
					.append(team == null ? Component.translatable("gui.creativecompat.claims.unknown")
							: Component.literal(team.getDisplayName()).withStyle(style -> style.withColor(WHITE)));
		}

		@Override
		public Component getChunkHighlightBluntTooltip(ResourceKey<Level> dimension, int x, int z) {
			return null;
		}

		@Override
		public void addMinimapBlockHighlightTooltips(List<Component> list, ResourceKey<Level> dimension, int x, int z, int width) {}
	}

	// ------------------------------------------------------------------ claiming (mixin/XaeroClaimOptionsMixin)

	/** Claim and unclaim in the menu of a right-click on the map, for the chunk or the chunks dragged over. */
	public static void addOptions(GuiMap screen, ArrayList<RightClickOption> options, MapTileSelection selection, MapDimension shown) {
		Minecraft game = Minecraft.getInstance();
		// without FTB Chunks on the server there is no map manager
		if (!on() || selection == null || game.level == null || MapManager.inst == null || ClientTeamManager.INSTANCE == null
				|| ClientTeamManager.INSTANCE.selfTeam == null) return;
		ResourceKey<Level> dimension = game.level.dimension();
		if (shown == null || !dimension.equals(shown.getDimId())) {
			// the server claims in the dimension the player is in, whatever the map shows
			info(screen, options, "gui.creativecompat.claims.other_dimension");
			return;
		}
		int width = selection.getRight() - selection.getLeft() + 1, height = selection.getBottom() - selection.getTop() + 1;
		if ((long) width * height > MOST) {
			info(screen, options, "gui.creativecompat.claims.too_many");
			return;
		}
		UUID own = ClientTeamManager.INSTANCE.selfTeam.getId();
		Set<XZ> free = new LinkedHashSet<>(), ours = new LinkedHashSet<>();
		for (int x = selection.getLeft(); x <= selection.getRight(); x++) {
			for (int z = selection.getTop(); z <= selection.getBottom(); z++) {
				UUID team = CLAIMS.get(dimension, x, z);
				if (team == null) free.add(XZ.of(x, z));
				else if (team.equals(own)) ours.add(XZ.of(x, z));
			}
		}
		request(screen, options, "gui.creativecompat.claims.claim", RequestChunkChangePacket.CLAIM, free);
		request(screen, options, "gui.creativecompat.claims.unclaim", RequestChunkChangePacket.UNCLAIM, ours);
		if (free.isEmpty() && ours.isEmpty()) info(screen, options, "gui.creativecompat.claims.taken");
	}

	private static void request(GuiMap screen, ArrayList<RightClickOption> options, String key, int action, Set<XZ> chunks) {
		if (chunks.isEmpty()) return;
		ResourceKey<Level> dimension = Minecraft.getInstance().level.dimension();
		options.add(new RightClickOption(key, options.size(), screen) {
			@Override
			public void onAction(Screen screen) {
				Minecraft game = Minecraft.getInstance();
				// changed dimension while the menu was open
				if (game.level != null && dimension.equals(game.level.dimension())) {
					new RequestChunkChangePacket(action, chunks).sendToServer();
				}
			}
		}.setNameFormatArgs(chunks.size()));
	}

	private static void info(GuiMap screen, ArrayList<RightClickOption> options, String key) {
		options.add(new RightClickOption(key, options.size(), screen) {
			@Override
			public void onAction(Screen screen) {}
		}.setActive(false));
	}
}
