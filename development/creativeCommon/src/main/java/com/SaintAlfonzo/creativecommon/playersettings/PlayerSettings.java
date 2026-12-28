// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.playersettings;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.loadingtips.ChatTips;
import com.mojang.logging.LogUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Players' own settings kept on the server they join (feature_writeup/plan_update_pipeline.md R12, R14, R15; row
 * releases #6). On join the server tells the client whether it holds a copy; the client asks its player once, sends
 * its settings ({@link SettingsBundle}) on later joins when they changed, and offers them back after a pack update or on
 * a fresh install ({@code client.PlayerSettingsClient}). The server only stores the bytes, one zip per player in the
 * world folder ({@link #FOLDER}); it never opens them, and {@code /playersettings forget} deletes them.
 */
public final class PlayerSettings {
	private static final Logger LOG = LogUtils.getLogger();
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("creativecommon", "player_settings"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	/** Below the world folder: {@code <uuid>.zip}, {@code <uuid>.properties} and {@code server_id.txt}. */
	static final String FOLDER = "creativecommon/player_settings";
	/** Bytes per packet: a client may send at most 32767 in one. */
	static final int PART = 30_000;
	static final int MAX_PARTS = SettingsBundle.MAX_ZIP / PART + 1;
	/** Least time between two uploads of one player. */
	private static final long UPLOAD_PAUSE_MS = 10_000;

	/** What a client asks for, or a command tells the client to do. */
	public enum Action {
		FETCH, SAVE, RESTORE, FORGET
	}

	private static final Map<UUID, Parts> RECEIVING = new HashMap<>();
	private static final Map<UUID, Long> LAST_UPLOAD = new HashMap<>();

	private PlayerSettings() {
	}

	public static void register() {
		int id = 0;
		CHANNEL.messageBuilder(Offer.class, id++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(Offer::encode).decoder(Offer::decode).consumerMainThread(Offer::handle).add();
		CHANNEL.messageBuilder(Part.class, id++).encoder(Part::encode).decoder(Part::decode).consumerMainThread(Part::handle).add();
		CHANNEL.messageBuilder(Ask.class, id).encoder(Ask::encode).decoder(Ask::decode).consumerMainThread(Ask::handle).add();
	}

	private static boolean enabledFor(ServerPlayer player) {
		return CommonConfig.PLAYER_SETTINGS.enabled.get()
				&& !player.server.isSingleplayerOwner(player.getGameProfile()) // their settings are in this game folder
				&& CHANNEL.isRemotePresent(player.connection.connection);
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity() instanceof ServerPlayer player && enabledFor(player)) sendOffer(player);
	}

	@SubscribeEvent
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		RECEIVING.remove(event.getEntity().getUUID());
		LAST_UPLOAD.remove(event.getEntity().getUUID());
	}

	private static void sendOffer(ServerPlayer player) {
		try {
			Path dir = folder(player.server);
			Properties saved = info(dir, player.getUUID());
			CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Offer(serverId(dir), saved != null,
					saved == null ? 0 : Long.parseLong(saved.getProperty("saved", "0")),
					saved == null ? "" : saved.getProperty("sha", "")));
		} catch (IOException | NumberFormatException e) {
			LOG.warn("[player_settings] could not read the stored settings: {}", e.toString());
		}
	}

	private static Path folder(MinecraftServer server) {
		return server.getWorldPath(LevelResource.ROOT).resolve(FOLDER);
	}

	/** A random id for this world, so a client can keep its answer per server without noting an address. */
	private static UUID serverId(Path dir) throws IOException {
		Path file = dir.resolve("server_id.txt");
		if (Files.isRegularFile(file)) {
			try {
				return UUID.fromString(Files.readString(file, StandardCharsets.UTF_8).trim());
			} catch (IllegalArgumentException e) {
				LOG.warn("[player_settings] {} is not an id, a new one is made", FOLDER + "/server_id.txt");
			}
		}
		UUID id = UUID.randomUUID();
		Files.createDirectories(dir);
		Files.writeString(file, id + "\n", StandardCharsets.UTF_8);
		return id;
	}

	private static Properties info(Path dir, UUID player) throws IOException {
		Path file = dir.resolve(player + ".properties");
		if (!Files.isRegularFile(file) || !Files.isRegularFile(dir.resolve(player + ".zip"))) return null;
		Properties p = new Properties();
		try (InputStream in = Files.newInputStream(file)) {
			p.load(in);
		}
		return p;
	}

	private static void store(ServerPlayer player, String sha, byte[] zip) {
		Path dir = folder(player.server);
		try {
			Files.createDirectories(dir);
			Path part = dir.resolve(player.getUUID() + ".zip.part");
			Files.write(part, zip);
			Files.move(part, dir.resolve(player.getUUID() + ".zip"), StandardCopyOption.REPLACE_EXISTING);
			Properties p = new Properties();
			p.setProperty("sha", sha);
			p.setProperty("saved", String.valueOf(System.currentTimeMillis()));
			try (OutputStream out = Files.newOutputStream(dir.resolve(player.getUUID() + ".properties"))) {
				p.store(out, null);
			}
			LOG.info("[player_settings] stored the settings of {} ({} bytes)", player.getGameProfile().getName(), zip.length);
			player.displayClientMessage(Component.translatable("creativecommon.player_settings.saved"), false);
		} catch (IOException e) {
			LOG.warn("[player_settings] could not store the settings of {}: {}", player.getGameProfile().getName(), e.toString());
		}
	}

	private static void sendStored(ServerPlayer player) {
		Path dir = folder(player.server);
		try {
			Properties p = info(dir, player.getUUID());
			Path zip = dir.resolve(player.getUUID() + ".zip");
			if (p == null || Files.size(zip) > SettingsBundle.MAX_ZIP) return;
			for (Part part : split(p.getProperty("sha", ""), Files.readAllBytes(zip))) {
				CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), part);
			}
		} catch (IOException e) {
			LOG.warn("[player_settings] could not send the settings of {}: {}", player.getGameProfile().getName(), e.toString());
		}
	}

	private static boolean forget(ServerPlayer player) {
		Path dir = folder(player.server);
		try {
			boolean had = Files.deleteIfExists(dir.resolve(player.getUUID() + ".zip"));
			return Files.deleteIfExists(dir.resolve(player.getUUID() + ".properties")) || had;
		} catch (IOException e) {
			LOG.warn("[player_settings] could not delete the settings of {}: {}", player.getGameProfile().getName(), e.toString());
			return false;
		}
	}

	// ── command ─────────────────────────────────────────────────────────

	@SubscribeEvent
	public static void onCommands(RegisterCommandsEvent event) {
		var root = Commands.literal("playersettings");
		for (Action a : new Action[] {Action.SAVE, Action.RESTORE, Action.FORGET}) {
			root.then(Commands.literal(a.name().toLowerCase(java.util.Locale.ROOT)).executes(ctx -> command(ctx.getSource(), a)));
		}
		root.then(ChatTips.command()); // the player's own switch for tips in chat
		event.getDispatcher().register(root);
	}

	private static int command(CommandSourceStack source, Action action) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		if (!enabledFor(player)) {
			source.sendFailure(Component.translatable("creativecommon.player_settings.off"));
			return 0;
		}
		try {
			if (action == Action.RESTORE && info(folder(player.server), player.getUUID()) == null) {
				source.sendFailure(Component.translatable("creativecommon.player_settings.none"));
				return 0;
			}
		} catch (IOException e) {
			return 0;
		}
		if (action == Action.FORGET) {
			boolean had = forget(player);
			source.sendSuccess(Component.translatable("creativecommon.player_settings." + (had ? "forgotten" : "none")), false);
		}
		sendAsk(player, action);
		return 1;
	}

	private static void sendAsk(ServerPlayer player, Action action) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Ask(action));
	}

	// ── packets ─────────────────────────────────────────────────────────

	/** The zip as packets of at most {@link #PART} bytes. */
	public static Part[] split(String sha, byte[] zip) {
		int n = Math.max(1, (zip.length + PART - 1) / PART);
		Part[] out = new Part[n];
		for (int i = 0; i < n; i++) {
			out[i] = new Part(sha, i, n, Arrays.copyOfRange(zip, i * PART, Math.min(zip.length, (i + 1) * PART)));
		}
		return out;
	}

	/** Puts the packets of one zip together; they arrive in order. */
	public static final class Parts {
		private final java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
		private int next;

		/** The whole zip once the last part is in, else null. A part out of order starts over and gives null. */
		public byte[] add(Part p) {
			if (p.index == 0) {
				bytes.reset();
				next = 0;
			}
			if (p.index != next || p.total > MAX_PARTS) {
				next = -1;
				return null;
			}
			bytes.writeBytes(p.data);
			next++;
			return next == p.total ? bytes.toByteArray() : null;
		}
	}

	/** Join: this world's id, and the copy the server holds (time and digest). */
	public record Offer(UUID server, boolean stored, long savedAt, String sha) {
		void encode(FriendlyByteBuf buf) {
			buf.writeUUID(server);
			buf.writeBoolean(stored);
			buf.writeLong(savedAt);
			buf.writeUtf(sha, 64);
		}

		static Offer decode(FriendlyByteBuf buf) {
			return new Offer(buf.readUUID(), buf.readBoolean(), buf.readLong(), buf.readUtf(64));
		}

		void handle(Supplier<NetworkEvent.Context> context) {
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
					com.SaintAlfonzo.creativecommon.playersettings.client.PlayerSettingsClient.onOffer(this));
		}
	}

	/** One piece of a zip, either way. */
	public record Part(String sha, int index, int total, byte[] data) {
		void encode(FriendlyByteBuf buf) {
			buf.writeUtf(sha, 64);
			buf.writeVarInt(index);
			buf.writeVarInt(total);
			buf.writeByteArray(data);
		}

		static Part decode(FriendlyByteBuf buf) {
			return new Part(buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readByteArray(PART));
		}

		void handle(Supplier<NetworkEvent.Context> context) {
			ServerPlayer player = context.get().getSender();
			if (player == null) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
						com.SaintAlfonzo.creativecommon.playersettings.client.PlayerSettingsClient.onPart(this));
				return;
			}
			if (!enabledFor(player)) return;
			byte[] zip = RECEIVING.computeIfAbsent(player.getUUID(), k -> new Parts()).add(this);
			if (zip == null) return;
			RECEIVING.remove(player.getUUID());
			long now = System.currentTimeMillis();
			Long last = LAST_UPLOAD.get(player.getUUID());
			if (zip.length > SettingsBundle.MAX_ZIP || last != null && now - last < UPLOAD_PAUSE_MS) return;
			LAST_UPLOAD.put(player.getUUID(), now);
			store(player, sha, zip);
		}
	}

	/** Client: send me my copy, or delete it. Server: a {@code /playersettings} command for the client to carry out. */
	public record Ask(Action action) {
		void encode(FriendlyByteBuf buf) {
			buf.writeEnum(action);
		}

		static Ask decode(FriendlyByteBuf buf) {
			return new Ask(buf.readEnum(Action.class));
		}

		void handle(Supplier<NetworkEvent.Context> context) {
			ServerPlayer player = context.get().getSender();
			if (player == null) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
						com.SaintAlfonzo.creativecommon.playersettings.client.PlayerSettingsClient.onCommand(action));
			} else if (enabledFor(player)) {
				if (action == Action.FETCH) sendStored(player);
				else if (action == Action.FORGET) forget(player);
			}
		}
	}
}
