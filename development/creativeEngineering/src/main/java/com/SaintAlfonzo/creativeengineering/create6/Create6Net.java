// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.List;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;
import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapEntry;
import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapServer;
import com.SaintAlfonzo.creativeengineering.create6.trainmap.TrainMapTrains;

import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Packets of the Create 6 parts. */
public final class Create6Net {
	private static final String PROTOCOL = "1";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeEngineering.MODID, "create6"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	private Create6Net() {
	}

	static void register() {
		CHANNEL.messageBuilder(Turn.class, 0, NetworkDirection.PLAY_TO_SERVER)
				.encoder(Turn::write).decoder(Turn::read).consumerMainThread(Turn::handle).add();
		CHANNEL.messageBuilder(TrainRequest.class, 1, NetworkDirection.PLAY_TO_SERVER)
				.encoder((request, buf) -> { }).decoder(buf -> new TrainRequest()).consumerMainThread(TrainRequest::handle).add();
		CHANNEL.messageBuilder(Trains.class, 2, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(Trains::write).decoder(Trains::read).consumerMainThread(Trains::handle).add();
	}

	/** Client: the wrench menu's pick. */
	static void sendTurn(BlockPos pos, int property, String value) {
		CHANNEL.sendToServer(new Turn(pos, property, value));
	}

	/** Client: a train map is open. A server without this mod is not asked. */
	public static void requestTrains(Connection toServer) {
		if (CHANNEL.isRemotePresent(toServer)) CHANNEL.sendToServer(new TrainRequest());
	}

	/** Server: where the trains are, for the players with a train map open. {@code light} leaves the names out. */
	public static void sendTrains(List<ServerPlayer> players, boolean light, List<TrainMapEntry> entries) {
		Trains packet = new Trains(light, entries);
		for (ServerPlayer player : players) CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
	}

	private record TrainRequest() {
		void handle(Supplier<NetworkEvent.Context> ctx) {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) TrainMapServer.onRequest(player);
			ctx.get().setPacketHandled(true);
		}
	}

	private record Trains(boolean light, List<TrainMapEntry> entries) {
		void write(FriendlyByteBuf buf) {
			buf.writeBoolean(light);
			buf.writeCollection(entries, (b, entry) -> entry.write(b, light));
		}

		static Trains read(FriendlyByteBuf buf) {
			boolean light = buf.readBoolean();
			return new Trains(light, buf.readList(b -> TrainMapEntry.read(b, light)));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			TrainMapTrains.receive(entries, light);
			ctx.get().setPacketHandled(true);
		}
	}

	private record Turn(BlockPos pos, int property, String value) {
		private static final int MAX_VALUE = 32;

		void write(FriendlyByteBuf buf) {
			buf.writeBlockPos(pos).writeByte(property);
			buf.writeUtf(value, MAX_VALUE);
		}

		static Turn read(FriendlyByteBuf buf) {
			return new Turn(buf.readBlockPos(), buf.readByte(), buf.readUtf(MAX_VALUE));
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) WrenchMenuRules.turn(player, pos, property, value);
			ctx.get().setPacketHandled(true);
		}
	}
}
