// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Sends a dimension's rows and their circuit state to its players, for the WTHIT lines ({@link WthitRows}). */
public final class RowSync {

	/** One row as a client sees it. */
	record Seen(Row row, RowRules.Circuit circuit) {}

	private static final String PROTOCOL = "1";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeEngineering.MODID, "electrified"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	private static final Map<ServerLevel, List<Seen>> SENT = new WeakHashMap<>();
	/** Client: the rows of the player's dimension. */
	private static List<Seen> seen = List.of();

	private RowSync() {}

	static void register() {
		CHANNEL.messageBuilder(Message.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(Message::write).decoder(Message::read).consumerMainThread(Message::handle).add();
	}

	static void refresh(ServerLevel level, List<Row> rows) {
		List<Seen> now = new ArrayList<>(rows.size());
		for (Row row : rows) {
			if (level.isLoaded(row.first())) now.add(new Seen(row, Rows.circuit(level, row, Rows.poweredEnds(level, row))));
		}
		if (now.equals(SENT.put(level, now))) return;
		for (ServerPlayer player : level.players()) send(player, now);
	}

	private static void send(ServerPlayer player, List<Seen> rows) {
		if (CHANNEL.isRemotePresent(player.connection.connection)) CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Message(rows));
	}

	@SubscribeEvent
	public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
		sendAll(event);
	}

	@SubscribeEvent
	public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
		sendAll(event);
	}

	@SubscribeEvent
	public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
		sendAll(event);
	}

	private static void sendAll(PlayerEvent event) {
		if (event.getEntity() instanceof ServerPlayer player) send(player, SENT.getOrDefault(player.getLevel(), List.of()));
	}

	/** Client: the row through {@code pos}, the live one when two cross, or null. */
	static Seen at(BlockPos pos) {
		Seen found = null;
		for (Seen s : seen) {
			BlockPos d = pos.subtract(s.row.first());
			int along = s.row.dir().getAxis().choose(d.getX(), d.getY(), d.getZ());
			if (along < 0 || along >= s.row.length() || !s.row.at(along).equals(pos)) continue;
			if (found == null || s.circuit == RowRules.Circuit.LIVE) found = s;
		}
		return found;
	}

	private record Message(List<Seen> rows) {
		void write(FriendlyByteBuf buf) {
			buf.writeCollection(rows, (b, s) -> {
				s.row.write(b);
				b.writeEnum(s.circuit);
			});
		}

		static Message read(FriendlyByteBuf buf) {
			return new Message(buf.readList(b -> new Seen(Row.read(b), b.readEnum(RowRules.Circuit.class))));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			seen = rows;
			ctx.get().setPacketHandled(true);
		}
	}
}
