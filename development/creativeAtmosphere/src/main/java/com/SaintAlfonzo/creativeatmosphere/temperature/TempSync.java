// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Optional;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativeatmosphere.CreativeAtmosphere;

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
 * {@code creativeatmosphere:temperature}. Message 1: the player's own felt body value and surroundings, their levels,
 * drift speed, grace left, Thermometer flag, acclimation shift and the drift target (clothing and heat sources in), once a second while it changes (the HUD icon and the inventory hover). Message 2:
 * one player's frost overlay stage, to that player and everyone tracking them. Body temperature itself stays server
 * side. Message 3: the server's tooltip style, on join (row temperature #57). Message 4: one player's or mob's visible
 * body cue byte ({@link CueRules#pack}, {@link TempCues}; row temperature #96), on change, to it and everyone tracking it.
 * Message 5, client to server: a capture client claims test immunity on login ({@link TestImmunity}; row temperature #112).
 * Message 6: the server's precipitation settings, on join and after a config reload ({@link Precipitation}; CS-197, row
 * temperature #117), so the client draws rain or snow by the server's numbers.
 * Message 7, client to server: what is this mob's temperature (the Minecraft Comes Alive interact screen and WTHIT, rows
 * temperature #123 and wthit #22); message 8 answers it ({@link MobInfo}).
 * A side without the channel is accepted (no HUD, no frost overlay, no body cues).
 */
public final class TempSync {

	private TempSync() {}

	private static final String PROTOCOL = "7";

	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeAtmosphere.MOD_ID, "temperature"),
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
		CHANNEL.registerMessage(6, Weather.class, Weather::encode, Weather::decode, Weather::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
		CHANNEL.registerMessage(7, MobAsk.class, MobAsk::encode, MobAsk::decode, MobAsk::handle,
				Optional.of(NetworkDirection.PLAY_TO_SERVER));
		CHANNEL.registerMessage(8, MobInfo.class, MobInfo::encode, MobInfo::decode, MobInfo::handle,
				Optional.of(NetworkDirection.PLAY_TO_CLIENT));
	}

	/** Message 7: asks for one mob in sight; the server answers only for mobs within 32 blocks. */
	public record MobAsk(int entityId) {
		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(entityId);
		}

		static MobAsk decode(FriendlyByteBuf buf) {
			return new MobAsk(buf.readVarInt());
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			ServerPlayer sender = c.getSender();
			c.enqueueWork(() -> {
				if (sender == null || !(sender.level.getEntity(entityId) instanceof net.minecraft.world.entity.Mob mob)
						|| mob.distanceToSqr(sender) > 32 * 32) return;
				MobInfo info = MobTemperature.info(mob);
				if (info != null) CHANNEL.send(PacketDistributor.PLAYER.with(() -> sender), info);
			});
			c.setPacketHandled(true);
		}
	}

	/** Message 8: a mob's level, felt value, surroundings, acclimation shift, and its warm and cool clothing pieces. */
	public record MobInfo(int entityId, byte level, float felt, float world, float shift, byte warm, byte cool) {
		void encode(FriendlyByteBuf buf) {
			buf.writeVarInt(entityId);
			buf.writeByte(level);
			buf.writeFloat(felt);
			buf.writeFloat(world);
			buf.writeFloat(shift);
			buf.writeByte(warm);
			buf.writeByte(cool);
		}

		static MobInfo decode(FriendlyByteBuf buf) {
			return new MobInfo(buf.readVarInt(), buf.readByte(), buf.readFloat(), buf.readFloat(), buf.readFloat(),
					buf.readByte(), buf.readByte());
		}

		public TempScale.Level at() {
			return TempScale.Level.values()[Math.floorMod(level, TempScale.Level.values().length)];
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> TempClientState.MOBS.put(entityId, this));
			c.setPacketHandled(true);
		}
	}

	/**
	 * Message 6: what {@link TempCurves#precipSnows} reads (season values, scale edges, time of day, gradient, day
	 * fluctuation, snow-season lowering and its height rows, snowlines, pit floors, cave values) and the extreme cold
	 * tag. The client keeps its own config for everything else.
	 */
	public record Weather(boolean enabled, TempParams params, String extremeColdTag) {
		void encode(FriendlyByteBuf buf) {
			TempParams p = params;
			buf.writeBoolean(enabled);
			buf.writeUtf(extremeColdTag);
			for (double[] a : new double[][]{p.edges, p.temperate, p.cold, p.tropical, p.dry, p.heightTemperate, p.heightCold,
					p.heightFrozen, p.heightWarm}) {
				buf.writeVarInt(a.length);
				for (double v : a) buf.writeDouble(v);
			}
			for (double v : new double[]{p.arid, p.frozen, p.extremeCold, p.seasonless, p.permanentSpring, p.permanentSummer,
					p.permanentAutumn, p.permanentWinter, p.heightStartY, p.night, p.flatTicks, p.timeMinY, p.regionY, p.regionTopY,
					p.regionSnowValue, p.gradientDays, p.nightLeadDays, p.fluctuationShare, p.snowLineTemperate, p.snowLineCold,
					p.snowLineFrozen, p.snowLineWarm, p.precipDecisionY, p.precipFloorY, p.snowLayerFloorY}) {
				buf.writeDouble(v);
			}
			buf.writeBoolean(p.snowRegion);
			buf.writeBoolean(p.dayFluctuation);
			buf.writeVarInt(p.caves.size());
			p.caves.forEach((k, v) -> {
				buf.writeUtf(k);
				buf.writeDouble(v);
			});
		}

		static Weather decode(FriendlyByteBuf buf) {
			boolean enabled = buf.readBoolean();
			String tag = buf.readUtf();
			double[][] arrays = new double[9][];
			for (int i = 0; i < arrays.length; i++) {
				int n = Math.min(buf.readVarInt(), 64);
				arrays[i] = new double[n];
				for (int k = 0; k < n; k++) arrays[i][k] = buf.readDouble();
			}
			double[] v = new double[25];
			for (int i = 0; i < v.length; i++) v[i] = buf.readDouble();
			TempParams p = new TempParams();
			p.edges = arrays[0];
			p.temperate = arrays[1];
			p.cold = arrays[2];
			p.tropical = arrays[3];
			p.dry = arrays[4];
			p.heightTemperate = arrays[5];
			p.heightCold = arrays[6];
			p.heightFrozen = arrays[7];
			p.heightWarm = arrays[8];
			int i = 0;
			p.arid = v[i++];
			p.frozen = v[i++];
			p.extremeCold = v[i++];
			p.seasonless = v[i++];
			p.permanentSpring = v[i++];
			p.permanentSummer = v[i++];
			p.permanentAutumn = v[i++];
			p.permanentWinter = v[i++];
			p.heightStartY = v[i++];
			p.night = v[i++];
			p.flatTicks = v[i++];
			p.timeMinY = v[i++];
			p.regionY = v[i++];
			p.regionTopY = v[i++];
			p.regionSnowValue = v[i++];
			p.gradientDays = v[i++];
			p.nightLeadDays = v[i++];
			p.fluctuationShare = v[i++];
			p.snowLineTemperate = v[i++];
			p.snowLineCold = v[i++];
			p.snowLineFrozen = v[i++];
			p.snowLineWarm = v[i++];
			p.precipDecisionY = v[i++];
			p.precipFloorY = v[i++];
			p.snowLayerFloorY = v[i];
			p.snowRegion = buf.readBoolean();
			p.dayFluctuation = buf.readBoolean();
			int caves = Math.min(buf.readVarInt(), 4096);
			p.caves = new java.util.LinkedHashMap<>();
			for (int k = 0; k < caves; k++) p.caves.put(buf.readUtf(), buf.readDouble());
			if (p.edges.length != 6) p.edges = TempParams.DEFAULTS.edges;
			return new Weather(enabled, p, tag);
		}

		void handle(Supplier<NetworkEvent.Context> ctx) {
			NetworkEvent.Context c = ctx.get();
			c.enqueueWork(() -> Precipitation.setSynced(new Precipitation.Synced(enabled, params, extremeColdTag)));
			c.setPacketHandled(true);
		}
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
		boolean simple = TempTooltips.Style.of(com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig.TEMPERATURE.tooltipStyle.get())
				== TempTooltips.Style.SIMPLE;
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Style(simple));
	}

	public record State(float body, float world, byte bodyLevel, byte worldLevel, float factor, int grace, boolean thermometer,
			float shift, float target, float[] influences) {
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
			Influences.encode(influences, buf);
		}

		static State decode(FriendlyByteBuf buf) {
			return new State(buf.readFloat(), buf.readFloat(), buf.readByte(), buf.readByte(), buf.readFloat(),
					buf.readVarInt(), buf.readBoolean(), buf.readFloat(), buf.readFloat(), Influences.decode(buf));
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
				TempClientState.influences = influences;
				TempClientState.known = true;
			});
			c.setPacketHandled(true);
		}

		/** Worth sending: a level, the Thermometer flag or the grace minute changed, or a value moved 0.5 or more. */
		boolean differs(State o) {
			return o == null || o.bodyLevel != bodyLevel || o.worldLevel != worldLevel || o.thermometer != thermometer
					|| Math.abs(o.body - body) >= 0.5f || Math.abs(o.world - world) >= 0.5f
					|| Math.abs(o.factor - factor) >= 0.01f || o.grace / 1200 != grace / 1200
					|| Math.abs(o.shift - shift) >= 0.1f || Math.abs(o.target - target) >= 0.5f
					|| Influences.differ(o.influences, influences);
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
