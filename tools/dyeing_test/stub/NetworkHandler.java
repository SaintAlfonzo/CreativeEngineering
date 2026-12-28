// SPDX-License-Identifier: GPL-3.0-only
package net.mehvahdjukaar.supplementaries.common.network;

import net.mehvahdjukaar.moonlight.api.platform.network.ChannelHandler;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkDir;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.function.Function;

/** Test stand-in: soap sends its bubbles to nobody. */
public class NetworkHandler {

	public static final ChannelHandler CHANNEL = new ChannelHandler(new ResourceLocation("supplementaries", "network")) {
		@Override
		public <M extends Message> void register(NetworkDir dir, Class<M> type, Function<FriendlyByteBuf, M> read) {
		}

		@Override
		public void sendToClientPlayer(ServerPlayer player, Message message) {
		}

		@Override
		public void sendToAllClientPlayers(Message message) {
		}

		@Override
		public void sendToAllClientPlayersInRange(Level level, BlockPos pos, double radius, Message message) {
		}

		@Override
		public void sentToAllClientPlayersTrackingEntity(Entity target, Message message) {
		}

		@Override
		public void sentToAllClientPlayersTrackingEntityAndSelf(Entity target, Message message) {
		}

		@Override
		public void sendToServer(Message message) {
		}
	};

	public static void registerMessages() {
	}
}
