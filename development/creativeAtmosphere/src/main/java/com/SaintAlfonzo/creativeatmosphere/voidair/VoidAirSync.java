// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.voidair;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Channel {@code creativeatmosphere:void_air}: tells a player's client when its {@link VoidAir.State} changes (the air
 * itself is vanilla's synced value). A side without the channel is accepted: it sees vanilla bubbles.
 */
final class VoidAirSync {

	private VoidAirSync() {}

	private static final String PROTOCOL = "1";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeAtmosphere.MOD_ID, "void_air"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	static void register() {
		CHANNEL.registerMessage(1, Message.class, Message::encode, Message::decode, Message::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	static void send(ServerPlayer player, VoidAir.State state) {
		if (player.connection == null || !CHANNEL.isRemotePresent(player.connection.connection)) return;
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Message(state));
	}

	record Message(VoidAir.State state) {
		void encode(FriendlyByteBuf buf) {
			buf.writeByte(state.ordinal());
		}

		static Message decode(FriendlyByteBuf buf) {
			VoidAir.State[] all = VoidAir.State.values();
			return new Message(all[Math.floorMod(buf.readByte(), all.length)]);
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> VoidAir.setClientState(state));
			c.setPacketHandled(true);
		}
	}
}
