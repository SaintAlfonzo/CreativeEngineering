// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.packversion;

import com.mojang.logging.LogUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Supplier;

/**
 * Pack version handshake (feature_writeup/plan_update_pipeline.md R9). tools/build_deploy.py writes the version being
 * staged into {@link #FILE} in every payload; on join the server sends its version, and the client compares it with its
 * own: older client -> disconnected onto {@code packversion.client.PackOutdatedScreen} (Close game, update in the
 * launcher); newer client -> one chat warning; equal, unreadable, or the file missing on either side -> nothing.
 * No internet call: the two game folders only.
 */
public final class PackVersion {
	private static final Logger LOG = LogUtils.getLogger();
	/** From the game folder; ships on both sides with kubejs/ (build_deploy.py PACK_VERSION_FILE). */
	public static final String FILE = "kubejs/pack_version.txt";
	private static final String PROTOCOL = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation("creativecommon", "pack_version"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	private static String local;
	private static boolean read;

	private PackVersion() {
	}

	public static void register() {
		CHANNEL.messageBuilder(ServerVersion.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(ServerVersion::encode).decoder(ServerVersion::decode).consumerMainThread(ServerVersion::handle).add();
	}

	/** This game folder's pack version, or null when the file is missing or empty (read once). */
	public static synchronized String local() {
		if (!read) {
			read = true;
			local = readFile(FMLPaths.GAMEDIR.get().resolve(FILE));
			LOG.info("[creativecommon] pack version: {}", local == null ? "unknown (no " + FILE + ")" : local);
		}
		return local;
	}

	static String readFile(Path file) {
		try {
			if (!Files.isRegularFile(file)) return null;
			List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
			String first = lines.isEmpty() ? "" : lines.get(0).trim();
			return first.isEmpty() ? null : first;
		} catch (IOException e) {
			LOG.warn("[creativecommon] could not read {}: {}", file, e.toString());
			return null;
		}
	}

	/**
	 * Negative when {@code a} is older than {@code b}, positive when newer, 0 when equal; null when either is not a
	 * dotted number list (then no action is taken). Parts compare as numbers, so 1.1.04 equals 1.1.4 and 1.10 > 1.9.
	 */
	public static Integer compare(String a, String b) {
		long[] x = parse(a), y = parse(b);
		if (x == null || y == null) return null;
		for (int i = 0; i < Math.max(x.length, y.length); i++) {
			long p = i < x.length ? x[i] : 0, q = i < y.length ? y[i] : 0;
			if (p != q) return p < q ? -1 : 1;
		}
		return 0;
	}

	private static long[] parse(String v) {
		if (v == null || !v.matches("\\d{1,9}(\\.\\d{1,9})*")) return null;
		String[] parts = v.split("\\.");
		long[] out = new long[parts.length];
		for (int i = 0; i < parts.length; i++) out[i] = Long.parseLong(parts[i]);
		return out;
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		String version = local();
		if (version == null || !CHANNEL.isRemotePresent(player.connection.connection)) return;
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ServerVersion(version));
	}

	public record ServerVersion(String version) {
		void encode(FriendlyByteBuf buf) {
			buf.writeUtf(version, 64);
		}

		static ServerVersion decode(FriendlyByteBuf buf) {
			return new ServerVersion(buf.readUtf(64));
		}

		void handle(Supplier<NetworkEvent.Context> context) {
			if (context.get().getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
				DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () ->
						com.SaintAlfonzo.creativecommon.packversion.client.PackVersionClient.onServerVersion(version));
			}
		}
	}
}
