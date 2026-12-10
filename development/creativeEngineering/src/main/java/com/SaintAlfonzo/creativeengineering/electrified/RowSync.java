// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.electrified;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Sends a dimension's rows, their circuit state and the embedded connector ends to its players, for the WTHIT lines
 * ({@link WthitRows}) and the embedded connector model ({@link EmbedClient}); takes the attack button held on a block
 * from them (R74) and tells them when an item hold starts and ends (R89).
 */
public final class RowSync {

	/** One row as a client sees it: the part of each of its blocks (R102). */
	record Seen(Row row, List<RowRules.Part> parts) {}

	/** A row block as a client sees it: its row and its own part (live, dead or cut). */
	record Spot(Row row, RowRules.Part part) {}

	private static final String PROTOCOL = "4";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeEngineering.MODID, "electrified"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	private static final Map<ServerLevel, Message> SENT = new WeakHashMap<>();
	/** Client: the rows of the player's dimension. */
	private static List<Seen> seen = List.of();

	private RowSync() {}

	static void register() {
		CHANNEL.messageBuilder(Message.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(Message::write).decoder(Message::read).consumerMainThread(Message::handle).add();
		CHANNEL.messageBuilder(Held.class, 1, NetworkDirection.PLAY_TO_SERVER)
				.encoder(Held::write).decoder(Held::read).consumerMainThread(Held::handle).add();
		CHANNEL.messageBuilder(ItemHeld.class, 2, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(ItemHeld::write).decoder(ItemHeld::read).consumerMainThread(ItemHeld::handle).add();
	}

	static void refresh(ServerLevel level, RowData data) {
		List<Seen> now = new ArrayList<>(data.rows().size());
		for (Row row : data.rows()) {
			if (level.isLoaded(row.first())) now.add(new Seen(row, List.of(Rows.flow(level, row).parts())));
		}
		Message message = new Message(now, data.embeddedEnds(level));
		if (message.equals(SENT.put(level, message))) return;
		for (ServerPlayer player : level.players()) send(player, message);
	}

	private static void send(ServerPlayer player, Message message) {
		if (CHANNEL.isRemotePresent(player.connection.connection)) CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
	}

	/** Tells {@code player} that an item hold on a live block started or ended (R89). */
	static void sendItemHeld(ServerPlayer player, boolean held) {
		if (CHANNEL.isRemotePresent(player.connection.connection)) CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ItemHeld(held));
	}

	/** Client: the attack button is held on {@code pos}. */
	static void sendHeld(BlockPos pos, Direction face) {
		CHANNEL.sendToServer(new Held(pos, face));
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
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		send(player, SENT.getOrDefault(player.getLevel(), new Message(List.of(), List.of())));
		// a new player entity or place: no item hold carries over
		sendItemHeld(player, false);
	}

	/** Client: the row block at {@code pos} and its part, the live one when two rows cross there, or null. */
	static Spot at(BlockPos pos) {
		Spot found = null;
		for (Seen s : seen) {
			int i = Rows.index(s.row, pos);
			if (i < 0 || i >= s.parts.size()) continue;
			RowRules.Part part = s.parts.get(i);
			if (found == null || part == RowRules.Part.LIVE) found = new Spot(s.row, part);
		}
		return found;
	}

	private record Message(List<Seen> rows, List<BlockPos> embedded) {
		void write(FriendlyByteBuf buf) {
			buf.writeCollection(rows, (b, s) -> {
				s.row.write(b);
				b.writeCollection(s.parts, FriendlyByteBuf::writeEnum);
			});
			buf.writeCollection(embedded, FriendlyByteBuf::writeBlockPos);
		}

		static Message read(FriendlyByteBuf buf) {
			return new Message(buf.readList(b -> new Seen(Row.read(b), b.readList(c -> c.readEnum(RowRules.Part.class)))), buf.readList(FriendlyByteBuf::readBlockPos));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			seen = rows;
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EmbedClient.embedded(embedded));
			ctx.get().setPacketHandled(true);
		}
	}

	/** Client to server: the attack button is held on a block (R74). */
	private record Held(BlockPos pos, Direction face) {
		void write(FriendlyByteBuf buf) {
			buf.writeBlockPos(pos).writeEnum(face);
		}

		static Held read(FriendlyByteBuf buf) {
			return new Held(buf.readBlockPos(), buf.readEnum(Direction.class));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			ServerPlayer player = ctx.get().getSender();
			// within reach of the block, as the server checks a mined block
			if (player != null && player.level.isLoaded(pos) && player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) < 6 * 6) {
				Rows.handTouch(player, pos, face, Rows.Reach.MINE);
			}
			ctx.get().setPacketHandled(true);
		}
	}

	/** Server to client: an item hold on a live block started or ended (R89). */
	private record ItemHeld(boolean held) {
		void write(FriendlyByteBuf buf) {
			buf.writeBoolean(held);
		}

		static ItemHeld read(FriendlyByteBuf buf) {
			return new ItemHeld(buf.readBoolean());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> EmbedClient.itemHeld(held));
			ctx.get().setPacketHandled(true);
		}
	}
}
