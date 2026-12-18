// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.net;

import com.SaintAlfonzo.creativepaths.CreativePaths;
import com.SaintAlfonzo.creativepaths.client.ClientPaths;
import com.SaintAlfonzo.creativepaths.world.PathsServer;
import com.SaintAlfonzo.creativepaths.world.Travel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.List;

/**
 * Channel {@code creativepaths:main}. The client only asks; the server checks everything again (brief misc_2026-12-17
 * section 13, the message table): node positions come from the server's own player position, never from a message.
 */
public final class PathsNet {

	private static final String VERSION = "1";
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(new ResourceLocation(CreativePaths.MOD_ID, "main"),
			() -> VERSION, VERSION::equals, VERSION::equals);

	/** To the client: whether the addon is on on the server. */
	public record Status(boolean active) {
	}

	/** To the client: the network signs of its dimension, so its own click handler knows which signs to keep. */
	public record Signs(List<Long> positions) {
	}

	/** One row of the destination list. */
	public record Entry(BlockPos pos, String name, String icon, int distance) {
	}

	/** To the client: open the destination list at sign {@code from}. */
	public record OpenList(BlockPos from, String fromName, List<Entry> entries) {
	}

	/** To the client: open the sign editor. */
	public record OpenEdit(BlockPos pos, String name, String icon, String access, boolean canEdit) {
	}

	/** To the server: the client's own donor file is there (or not), after a {@link Status}. */
	public record Ready(boolean donor) {
	}

	/** To the server: travel from one sign to another. */
	public record TravelTo(BlockPos from, BlockPos to) {
	}

	/** To the server: new name, icon and access of a sign. */
	public record EditSign(BlockPos pos, String name, String icon, String access) {
	}

	private PathsNet() {
	}

	public static void register() {
		int id = 0;
		CHANNEL.messageBuilder(Status.class, id++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> buf.writeBoolean(m.active))
				.decoder(buf -> new Status(buf.readBoolean()))
				.consumerMainThread((m, ctx) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPaths.onStatus(m)))
				.add();
		CHANNEL.messageBuilder(Signs.class, id++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> buf.writeCollection(m.positions, FriendlyByteBuf::writeLong))
				.decoder(buf -> new Signs(buf.readList(FriendlyByteBuf::readLong)))
				.consumerMainThread((m, ctx) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPaths.onSigns(m)))
				.add();
		CHANNEL.messageBuilder(OpenList.class, id++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> {
					buf.writeBlockPos(m.from).writeUtf(m.fromName, 64);
					buf.writeCollection(m.entries, (b, e) -> {
						b.writeBlockPos(e.pos).writeUtf(e.name, 64).writeUtf(e.icon, 32);
						b.writeVarInt(e.distance);
					});
				})
				.decoder(buf -> new OpenList(buf.readBlockPos(), buf.readUtf(64),
						buf.readList(b -> new Entry(b.readBlockPos(), b.readUtf(64), b.readUtf(32), b.readVarInt()))))
				.consumerMainThread((m, ctx) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPaths.onOpenList(m)))
				.add();
		CHANNEL.messageBuilder(OpenEdit.class, id++, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> buf.writeBlockPos(m.pos).writeUtf(m.name, 64).writeUtf(m.icon, 32).writeUtf(m.access, 32).writeBoolean(m.canEdit))
				.decoder(buf -> new OpenEdit(buf.readBlockPos(), buf.readUtf(64), buf.readUtf(32), buf.readUtf(32), buf.readBoolean()))
				.consumerMainThread((m, ctx) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPaths.onOpenEdit(m)))
				.add();
		CHANNEL.messageBuilder(Ready.class, id++, NetworkDirection.PLAY_TO_SERVER)
				.encoder((m, buf) -> buf.writeBoolean(m.donor))
				.decoder(buf -> new Ready(buf.readBoolean()))
				.consumerMainThread((m, ctx) -> {
					ServerPlayer player = ctx.get().getSender();
					if (player != null) PathsServer.onReady(player, m.donor);
				})
				.add();
		CHANNEL.messageBuilder(TravelTo.class, id++, NetworkDirection.PLAY_TO_SERVER)
				.encoder((m, buf) -> buf.writeBlockPos(m.from).writeBlockPos(m.to))
				.decoder(buf -> new TravelTo(buf.readBlockPos(), buf.readBlockPos()))
				.consumerMainThread((m, ctx) -> {
					ServerPlayer player = ctx.get().getSender();
					if (player != null) Travel.byPlayer(player, m.from, m.to);
				})
				.add();
		CHANNEL.messageBuilder(EditSign.class, id++, NetworkDirection.PLAY_TO_SERVER)
				.encoder((m, buf) -> buf.writeBlockPos(m.pos).writeUtf(m.name, 64).writeUtf(m.icon, 32).writeUtf(m.access, 32))
				.decoder(buf -> new EditSign(buf.readBlockPos(), buf.readUtf(64), buf.readUtf(32), buf.readUtf(32)))
				.consumerMainThread((m, ctx) -> {
					ServerPlayer player = ctx.get().getSender();
					if (player != null) PathsServer.onEditSign(player, m);
				})
				.add();
	}

	public static void send(ServerPlayer player, Object message) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
	}

	public static void toServer(Object message) {
		CHANNEL.sendToServer(message);
	}

	public static List<Long> list(Iterable<Long> values) {
		List<Long> out = new ArrayList<>();
		values.forEach(out::add);
		return out;
	}
}
