// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.compat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.mixin.DhSessionConfigAccessor;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiGeneratorPlan;
import com.seibel.distanthorizons.api.enums.worldGeneration.EDhApiWorldGenerationStep;
import com.seibel.distanthorizons.core.api.internal.SharedApi;
import com.seibel.distanthorizons.core.config.Config;
import com.seibel.distanthorizons.core.dataObjects.fullData.sources.FullDataSourceV2;
import com.seibel.distanthorizons.core.level.AbstractDhServerLevel;
import com.seibel.distanthorizons.core.multiplayer.config.SessionConfig;
import com.seibel.distanthorizons.core.multiplayer.fullData.FullDataPayload;
import com.seibel.distanthorizons.core.multiplayer.server.ServerPlayerState;
import com.seibel.distanthorizons.core.multiplayer.server.ServerPlayerStateManager;
import com.seibel.distanthorizons.core.network.exceptions.RateLimitedException;
import com.seibel.distanthorizons.core.network.exceptions.RequestOutOfRangeException;
import com.seibel.distanthorizons.core.network.exceptions.RequestRejectedException;
import com.seibel.distanthorizons.core.network.exceptions.SectionRequiresSplittingException;
import com.seibel.distanthorizons.core.network.messages.fullData.FullDataSourceRequestMessage;
import com.seibel.distanthorizons.core.network.messages.fullData.FullDataSourceResponseMessage;
import com.seibel.distanthorizons.core.pos.DhChunkPos;
import com.seibel.distanthorizons.core.pos.DhSectionPos;
import com.seibel.distanthorizons.core.pos.blockPos.DhBlockPos2D;
import com.seibel.distanthorizons.core.util.WorldGenUtil;
import com.seibel.distanthorizons.core.util.math.DhVec3d;
import com.seibel.distanthorizons.core.util.threading.ThreadPoolUtil;
import com.seibel.distanthorizons.core.world.IDhServerWorld;
import com.seibel.distanthorizons.core.wrapperInterfaces.misc.IServerPlayerWrapper;
import net.minecraftforge.event.TickEvent;

/**
 * A dedicated server whose Distant Horizons generator is off sends the terrain it has stored, in the dimensions of
 * {@code [distant_horizons] sendStoredTerrain} (feature_writeup/plan_server_world.md 1.1). DH alone sends nothing then: it
 * tells players that the generator is off, so they never ask, and refuses who asks.
 *
 * Two places, both only for a player in a listed dimension: what the server tells about itself
 * ({@code mixin.DhServerPlayerStateMixin}), and the requests for sections, answered here instead of by DH's queue
 * ({@code mixin.DhStoredTerrainMixin}). The answer only reads DH's database, as DH's own sync on load does; it never
 * reaches the generator. Everywhere else DH's own code answers, unchanged.
 */
public final class DhStoredTerrain {

	/** On DH's state of a player ({@code mixin.DhServerPlayerStateMixin}). */
	public interface Told {
		/** Tells the player again when the dimension they are in now has another answer. */
		void creativecompat$tellIfMoved();
	}

	/** DH tells a player once, at login; the dimension is looked at this often. */
	private static final int TICKS = 5;

	/** Empty while the server generates by itself, and in singleplayer. */
	private static volatile Map<String, StoredTerrainRules.Area> areas = Map.of();
	private static int ticks;

	private DhStoredTerrain() {}

	/** At server start, after the generator is off ({@link DhServerGeneration}). */
	static void start(List<? extends String> lines) {
		areas = Map.copyOf(StoredTerrainRules.areas(lines));
		if (!areas.isEmpty()) CreativeCompat.LOGGER.info("[creativecompat] Distant Horizons sends its stored terrain in {}", areas.keySet());
	}

	/** Not by dimension change events: a respawn, the way out of the End and Immersive Portals each have their own. */
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || areas.isEmpty() || ++ticks % TICKS != 0) return;
		IDhServerWorld world = SharedApi.tryGetDhServerWorld();
		if (world == null) return;
		for (ServerPlayerState player : world.getServerPlayerStateManager().getReadyPlayers()) ((Told) player).creativecompat$tellIfMoved();
	}

	/** The area of the dimension a player is in, or null where DH answers by itself. */
	public static StoredTerrainRules.Area area(IServerPlayerWrapper player) {
		return areas.isEmpty() ? null : areas.get(player.getLevel().getDimensionName());
	}

	/**
	 * What a player in an area is told instead of {@code own}: the generator makes full chunks, within the area. A copy,
	 * since DH keeps and reads its own. A player who turned distant generation off keeps that.
	 */
	public static SessionConfig tell(SessionConfig own, StoredTerrainRules.Area area) {
		Map<String, Object> values = new HashMap<>(((DhSessionConfigAccessor) own).creativecompat$allValues());
		if (own.constrainingConfig != null && own.constrainingConfig.getGeneratorPlan() != EDhApiGeneratorPlan.DISABLED) {
			values.put(Config.Common.WorldGenerator.generatorPlan.getChatCommandName(), EDhApiGeneratorPlan.CHUNKS_ONLY);
		}
		if (area.chunks() > 0) {
			values.put(Config.Common.WorldGenerator.generationCenterChunkX.getChatCommandName(), centerChunk());
			values.put(Config.Common.WorldGenerator.generationCenterChunkZ.getChatCommandName(), centerChunk());
			values.put(Config.Common.WorldGenerator.generationMaxChunkRadius.getChatCommandName(), area.chunks());
		}
		SessionConfig told = new SessionConfig();
		((DhSessionConfigAccessor) told).creativecompat$values().putAll(values);
		return told;
	}

	/** Answers a request for a section in an area. False: not ours, DH goes on. */
	public static boolean answer(AbstractDhServerLevel level, ServerPlayerStateManager players, FullDataSourceRequestMessage message) {
		StoredTerrainRules.Area area = areas.isEmpty() ? null : areas.get(level.getServerLevelWrapper().getDimensionName());
		// with a time stamp it asks for changes of a section it has (synchronizeOnLoad)
		if (area == null || message.clientTimestamp != null || !message.isSameLevelAs(level.getServerLevelWrapper())) return false;
		ServerPlayerState player = players.getConnectedPlayer(message.getSession().serverPlayer);
		if (player == null) return false;

		long pos = message.sectionPos;
		DhVec3d at = player.getServerPlayer().getPosition();
		int distance = DhSectionPos.getChebyshevSignedBlockDistance(pos, new DhBlockPos2D((int) at.x, (int) at.z)) / 16;
		switch (StoredTerrainRules.answer(DhSectionPos.getDetailLevel(pos), distance, Config.Server.maxGenerationRequestDistance.get(), inArea(pos, area))) {
			case REJECT -> message.sendResponse(new RequestRejectedException("Outside of the area with stored terrain"));
			case TOO_FAR -> message.sendResponse(new RequestOutOfRangeException("Distance too large: " + distance));
			case SPLIT -> message.sendResponse(new SectionRequiresSplittingException("Stored terrain is sent in full detail only"));
			case SEND -> send(level, player, message);
		}
		return true;
	}

	/**
	 * The chunk to name as the center of an area around 0, 0. DH 3.4.1 takes block (8 + x) * 16 for the middle of chunk x in
	 * its range check (here and on the client), 8 chunks too far; read from DH, so 0 once that is corrected.
	 */
	private static int centerChunk() {
		return -(new DhChunkPos(0, 0).centerBlockPos().getX() / 16);
	}

	private static boolean inArea(long pos, StoredTerrainRules.Area area) {
		if (area.chunks() > 0) return WorldGenUtil.isPosInWorldGenRange(pos, centerChunk(), centerChunk(), area.chunks());
		return WorldGenUtil.isPosInWorldGenRange(pos, Config.Common.WorldGenerator.generationCenterChunkX.get(),
				Config.Common.WorldGenerator.generationCenterChunkZ.get(), Config.Common.WorldGenerator.generationMaxChunkRadius.get());
	}

	/** As DH's {@code queueLodSyncForRequestMessage}, on its threads and within its limits per player. */
	private static void send(AbstractDhServerLevel level, ServerPlayerState player, FullDataSourceRequestMessage message) {
		var limiter = player.getRateLimiterSet(level).generationRequestRateLimiter;
		if (!limiter.tryAcquire(message)) return; // it has answered
		Executor files = ThreadPoolUtil.getFileHandlerExecutor();
		Executor network = ThreadPoolUtil.getNetworkCompressionExecutor();
		CompletableFuture<Void> sent;
		try {
			sent = CompletableFuture.supplyAsync(() -> stored(level, message.sectionPos), files).thenAcceptAsync(terrain -> {
				if (terrain == null) {
					limiter.release();
					message.sendResponse(new RequestRejectedException("No terrain stored here"));
					return;
				}
				FullDataPayload payload;
				try {
					payload = new FullDataPayload(terrain, level.beaconBeamRepo.getAllBeamsForPos(message.sectionPos));
				} finally {
					terrain.close();
				}
				player.fullDataPayloadSender.sendInChunks(payload, () -> {
					message.sendResponse(new FullDataSourceResponseMessage(payload));
					limiter.release();
				});
			}, network);
		} catch (RuntimeException e) { // no thread pool, or a full one: the game waits a second and asks again
			limiter.release();
			message.sendResponse(new RateLimitedException("Distant Horizons is busy"));
			return;
		}
		sent.exceptionally(e -> {
			limiter.release();
			CreativeCompat.LOGGER.warn("[creativecompat] Stored distant terrain at {} not sent", DhSectionPos.toString(message.sectionPos), e);
			message.sendResponse(new RequestRejectedException("Stored terrain not readable"));
			return null;
		});
	}

	/** A section from the database, all or part of it; null when there is nothing. */
	private static FullDataSourceV2 stored(AbstractDhServerLevel level, long pos) {
		if (level.getFullDataProvider().getTimestampForPos(pos) == null) return null;
		FullDataSourceV2 terrain = level.getFullDataProvider().get(pos);
		if (terrain == null) return null;
		for (int i = 0; i < terrain.columnGenerationSteps.size(); i++) {
			if (terrain.columnGenerationSteps.getByte(i) != EDhApiWorldGenerationStep.EMPTY.value) return terrain;
		}
		terrain.close();
		return null;
	}
}
