// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.conversion;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.SaintAlfonzo.creativeflesh.conversion.client.ConversionClient;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Channel {@code creativeflesh:conversion} (FTH plan 4.1, 4.3), server to client only:
 *
 * <ul>
 *   <li>1 {@link Effect}: the conversion cloud over a hitbox (red dust, falling flesh chunks), sent to the players
 *   tracking that chunk; {@link FleshConversions#effect} builds it from the config.</li>
 *   <li>2 {@link Converting}: an entity's standing-conversion shake on or off, sent to its trackers and on start of
 *   tracking. The client keeps it in the entity's own persistent data ({@link ConversionClient#CONVERTING}), read by
 *   {@code mixin/conversion/client/ConvertingShakeMixin}.</li>
 * </ul>
 */
public final class ConversionNet {

	private ConversionNet() {}

	private static final String PROTOCOL = "1";

	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeFlesh.MOD_ID, "conversion"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	/** Mod construction. */
	public static void register() {
		CHANNEL.registerMessage(1, Effect.class, Effect::encode, Effect::decode, Effect::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(2, Converting.class, Converting::encode, Converting::decode, Converting::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	/** Sends the effect to every player tracking the chunk at the box's center. */
	public static void sendEffect(ServerLevel level, Effect effect) {
		BlockPos pos = new BlockPos(effect.box().getCenter());
		CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)), effect);
	}

	/** Sends an entity's shake state to its trackers. */
	public static void sendConverting(Entity entity, boolean on) {
		CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), new Converting(entity.getId(), on));
	}

	/** Sends an entity's shake state to one player (start of tracking). */
	public static void sendConverting(ServerPlayer player, Entity entity, boolean on) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Converting(entity.getId(), on));
	}

	/** The conversion cloud: the old hitbox, particle counts and the chunk particle scale. */
	public record Effect(AABB box, int dust, int chunks, float chunkScale) {
		void encode(FriendlyByteBuf buf) {
			buf.writeDouble(box.minX);
			buf.writeDouble(box.minY);
			buf.writeDouble(box.minZ);
			buf.writeDouble(box.maxX);
			buf.writeDouble(box.maxY);
			buf.writeDouble(box.maxZ);
			buf.writeVarInt(dust);
			buf.writeVarInt(chunks);
			buf.writeFloat(chunkScale);
		}

		static Effect decode(FriendlyByteBuf buf) {
			AABB box = new AABB(buf.readDouble(), buf.readDouble(), buf.readDouble(),
					buf.readDouble(), buf.readDouble(), buf.readDouble());
			return new Effect(box, Math.min(buf.readVarInt(), 4000), Math.min(buf.readVarInt(), 1000), buf.readFloat());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ConversionClient.effect(this)));
			c.setPacketHandled(true);
		}
	}

	/** An entity's standing-conversion shake. */
	public record Converting(int entityId, boolean on) {
		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(entityId);
			buf.writeBoolean(on);
		}

		static Converting decode(FriendlyByteBuf buf) {
			return new Converting(buf.readVarInt(), buf.readBoolean());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ConversionClient.converting(this)));
			c.setPacketHandled(true);
		}
	}
}
