// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import java.util.function.Supplier;

import com.SaintAlfonzo.creativeengineering.CreativeEngineering;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

/** Packets of the Create 6 parts. */
final class Create6Net {
	private static final String PROTOCOL = "1";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeEngineering.MODID, "create6"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	private Create6Net() {
	}

	static void register() {
		CHANNEL.messageBuilder(Turn.class, 0, NetworkDirection.PLAY_TO_SERVER)
				.encoder(Turn::write).decoder(Turn::read).consumerMainThread(Turn::handle).add();
	}

	/** Client: the wrench menu's pick. */
	static void sendTurn(BlockPos pos, int property, String value) {
		CHANNEL.sendToServer(new Turn(pos, property, value));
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
