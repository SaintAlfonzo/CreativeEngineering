// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.temperature;

import java.util.Optional;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativeelements.CreativeElements;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Server to client temperature sync (plan_cold_sweat.md 2.6; rows temperature #7, #33), channel
 * {@code creativeelements:temperature}. Message 1: the player's own felt body value and surroundings, their levels,
 * drift speed, grace left, Thermometer flag, acclimation shift and the drift target (clothing and heat sources in), once a second while it changes (the HUD icon and the inventory hover). Message 2:
 * one player's frost overlay stage, to that player and everyone tracking them. Body temperature itself stays server
 * side. Message 3: the server's tooltip style, on join (row temperature #57). Message 4: one player's or mob's visible
 * body cue byte ({@link CueRules#pack}, {@link TempCues}; row temperature #96), on change, to it and everyone tracking it.
 * Message 5, client to server: a capture client claims test immunity on login ({@link TestImmunity}; row temperature #112).
 * A side without the channel is accepted (no HUD, no frost overlay, no body cues).
 */
public final class TempSync {

	private TempSync() {}

	private static final String PROTOCOL = "5";

	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeElements.MOD_ID, "temperature"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	public static void register() {
		CHANNEL.registerMessage(1, State.class, State::encode, State::decode, State::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(2, Frost.class, Frost::encode, Frost::decode, Frost::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(3, Style.class, Style::encode, Style::decode, Style::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(4, Cue.class, Cue::encode, Cue::decode, Cue::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(5, TestImmunity.Claim.class, TestImmunity.Claim::encode, TestImmunity.Claim::decode,
				TestImmunity.Claim::handle, Optional.of(NetworkDirection.PLAY_TO_SERVER));
	}

	/** Message 3: the server's tooltip style (row temperature #57), sent on join. */
	public record Style(boolean simple) {
		void encode(FriendlyByteBuf buf) {
			buf.writeBoolean(simple);
		}

		static Style decode(FriendlyByteBuf buf) {
			return new Style(buf.readBoolean());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> TempClientState.tooltipStyle = simple ? TempTooltips.Style.SIMPLE : TempTooltips.Style.EXACT);
			c.setPacketHandled(true);
		}
	}

	/** Forge bus: a joining player gets the server's tooltip style. */
	public static void onLogin(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		boolean simple = TempTooltips.Style.of(com.SaintAlfonzo.creativeelements.ElementsConfig.TEMPERATURE.tooltipStyle.get())
				== TempTooltips.Style.SIMPLE;
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Style(simple));
	}

	public record State(float body, float world, byte bodyLevel, byte worldLevel, float factor, int grace, boolean thermometer,
			float shift, float target) {
		void encode(FriendlyByteBuf buf) {
			buf.writeFloat(body);
			buf.writeFloat(world);
			buf.writeByte(bodyLevel);
			buf.writeByte(worldLevel);
			buf.writeFloat(factor);
			buf.writeVarInt(grace);
			buf.writeBoolean(thermometer);
			buf.writeFloat(shift);
			buf.writeFloat(target);
		}

		static State decode(FriendlyByteBuf buf) {
			return new State(buf.readFloat(), buf.readFloat(), buf.readByte(), buf.readByte(), buf.readFloat(),
					buf.readVarInt(), buf.readBoolean(), buf.readFloat(), buf.readFloat());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				int n = TempScale.Level.values().length;
				TempClientState.body = body;
				TempClientState.world = world;
				TempClientState.bodyLevel = Math.floorMod(bodyLevel, n);
				TempClientState.worldLevel = Math.floorMod(worldLevel, n);
				TempClientState.factor = factor;
				TempClientState.graceTicks = grace;
				TempClientState.thermometer = thermometer;
				TempClientState.shift = shift;
				TempClientState.target = target;
				TempClientState.known = true;
			});
			c.setPacketHandled(true);
		}

		/** Worth sending: a level, the Thermometer flag or the grace minute changed, or a value moved 0.5 or more. */
		boolean differs(State o) {
			return o == null || o.bodyLevel != bodyLevel || o.worldLevel != worldLevel || o.thermometer != thermometer
					|| Math.abs(o.body - body) >= 0.5f || Math.abs(o.world - world) >= 0.5f
					|| Math.abs(o.factor - factor) >= 0.01f || o.grace / 1200 != grace / 1200
					|| Math.abs(o.shift - shift) >= 0.1f || Math.abs(o.target - target) >= 0.5f;
		}
	}

	public record Frost(int entityId, byte stage) {
		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(entityId);
			buf.writeByte(stage);
		}

		static Frost decode(FriendlyByteBuf buf) {
			return new Frost(buf.readVarInt(), buf.readByte());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				if (stage <= 0) TempClientState.FROST.remove(entityId);
				else TempClientState.FROST.put(entityId, (int) stage);
			});
			c.setPacketHandled(true);
		}
	}

	/** Message 4: an entity's body cue byte (row temperature #96); 0 clears it. */
	public record Cue(int entityId, byte cue) {
		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(entityId);
			buf.writeByte(cue);
		}

		static Cue decode(FriendlyByteBuf buf) {
			return new Cue(buf.readVarInt(), buf.readByte());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> {
				if (cue == 0) TempClientState.CUES.remove(entityId);
				else TempClientState.CUES.put(entityId, cue & 0xFF);
			});
			c.setPacketHandled(true);
		}
	}

	static void sendCue(Entity entity, int cue) {
		CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new Cue(entity.getId(), (byte) cue));
	}

	static void sendCueTo(ServerPlayer to, Entity entity, int cue) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), new Cue(entity.getId(), (byte) cue));
	}

	static void sendState(ServerPlayer player, State state) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), state);
	}

	static void sendFrost(Entity entity, int stage) {
		CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity), new Frost(entity.getId(), (byte) stage));
	}

	static void sendFrostTo(ServerPlayer to, Entity entity, int stage) {
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> to), new Frost(entity.getId(), (byte) stage));
	}
}
