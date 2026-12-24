package com.SaintAlfonzo.cdevperfbot;

import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.AttributeKey;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraftforge.network.NetworkConstants;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * A connection with no client. Packets are dropped before encoding (so the suite does not measure packet encoding
 * or compression, perf_suite.md 4); send listeners still run, so a disconnect goes through the normal logout path.
 * Forge reads the channel's FML version attribute (a null one throws in {@code ConnectionType.forVersionFlag}),
 * and some mods read the remote address, so both are set.
 */
final class BotConnection extends Connection {

	BotConnection() {
		super(PacketFlow.SERVERBOUND);
		EmbeddedChannel channel = new EmbeddedChannel();
		// NetworkConstants.FML_NETVERSION is package-private; AttributeKey.valueOf returns the same pooled key
		channel.attr(AttributeKey.<String>valueOf("fml:netversion")).set(NetworkConstants.NETVERSION);
		setField(Channel.class, channel);
		setField(SocketAddress.class, new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
	}

	// Connection's fields are private and their names differ between dev and SRG, so they are found by type
	private void setField(Class<?> type, Object value) {
		for (Field f : Connection.class.getDeclaredFields()) {
			if (f.getType() == type) {
				try {
					f.setAccessible(true);
					f.set(this, value);
					return;
				} catch (IllegalAccessException e) {
					throw new IllegalStateException("cdevperfbot: can't set Connection's " + type.getSimpleName(), e);
				}
			}
		}
		throw new IllegalStateException("cdevperfbot: Connection has no " + type.getSimpleName() + " field");
	}

	/** Mod channels the bot answers: the channel, then the first byte (message number) of its reply. */
	private final Map<ResourceLocation, Integer> answers = new HashMap<>();
	private int asked;

	/**
	 * Answers every message on {@code channel} with the empty message {@code reply} of the same channel, at the end of the
	 * tick, as a client's handler would. The channel is announced first ({@code minecraft:register}, as a client that has
	 * it does), since a mod asks {@code SimpleChannel.isRemotePresent} before it sends.
	 */
	void answer(ServerGamePacketListenerImpl listener, ResourceLocation channel, int reply) {
		answers.put(channel, reply);
		FriendlyByteBuf names = new FriendlyByteBuf(Unpooled.buffer());
		for (ResourceLocation known : answers.keySet()) names.writeBytes((known + "\0").getBytes(StandardCharsets.UTF_8));
		listener.handleCustomPayload(new ServerboundCustomPayloadPacket(new ResourceLocation("minecraft", "register"), names));
	}

	/** Messages received so far on the channels the bot answers. */
	int asked() {
		return asked;
	}

	private void reply(ResourceLocation channel) {
		Integer reply = answers.get(channel);
		if (reply == null || !(getPacketListener() instanceof ServerGamePacketListenerImpl listener)) return;
		asked++;
		var server = listener.player.server;
		server.tell(new TickTask(server.getTickCount(), () -> {
			if (listener.player.isRemoved()) return;
			FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
			buf.writeByte(reply);
			listener.handleCustomPayload(new ServerboundCustomPayloadPacket(channel, buf));
		}));
	}

	/** Id of the last server teleport the bot has not answered, or -1 (a client answers each one). */
	private int teleport = -1;

	/** Answers the last teleport as a client does, so the server stops waiting for the bot's position. */
	void ackTeleport(ServerGamePacketListenerImpl listener) {
		int id = teleport;
		teleport = -1;
		if (id >= 0) listener.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id));
	}

	@Override
	public void send(Packet<?> packet) {
		send(packet, null);
	}

	@Override
	public void send(Packet<?> packet, @Nullable PacketSendListener listener) {
		if (packet instanceof ClientboundPlayerPositionPacket p) teleport = p.getId();
		if (!answers.isEmpty() && packet instanceof ClientboundCustomPayloadPacket p) reply(p.getIdentifier());
		if (listener != null) listener.onSuccess();
	}
}
