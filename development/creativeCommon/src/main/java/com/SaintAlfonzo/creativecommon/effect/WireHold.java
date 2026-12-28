// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.client.ShockedClient;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Live wire hold (TODO electrified-blocks #8, plan_shocked_electrified.md R70, R83, R85, R87, R89 to R92): a mob or player
 * that touches a live Immersive Engineering or Power Grid wire, on the ground or in the air, may be held in place. The
 * chance per contact follows the wire's tier; Faraday boots stop it at LV, boots and leggings up to MV, the full set at any
 * tier. A player breaks free with a jump or a crouch, on the ground or in the air, except from an HV source (R94), or by
 * switching items while their Shocked level allows it (not from acting level II), and is thrown back with the throw built
 * up so far, lifted by the source's tier (R96); a hold that lasts the configured time (mobs never break free) throws at
 * the largest throw and starts the immunity to electricity ({@link Shocked#startImmunity}). The server keeps a player on
 * the spot ({@code mixin/ServerGamePacketListenerShockedMixin}) and a mob in its tick; the wire keeps shocking as usual.
 * The client is told when its player is held and sends its jump and crouch key presses ({@link Held}, {@link Free}): a
 * jump in the air moves nothing the server could see. Numbers: {@link ShockRules}.
 * <p>
 * Common API for the wire mixins in Creative Compat and for electrified rows: {@link #contact}, {@link #held},
 * {@link #keepAlive}. Line holds (R98, {@link LineShocks}): {@link #lineContact}, {@link #dropLine}; their end breaks the
 * line instead of a throw.
 */
public final class WireHold {

	private static final class Hold {
		final double x, y, z;
		final double dirX, dirZ;
		final long start;
		/** 1 LV, 2 MV, 3 HV: the jump and crouch release and the throw's lift. */
		final int tier;
		/** On the ground when the hold started: only then can a rise of the player be a jump. */
		final boolean grounded;

		Hold(LivingEntity entity, double[] dir, long start, int tier) {
			this.x = entity.getX();
			this.y = entity.getY();
			this.z = entity.getZ();
			this.dirX = dir[0];
			this.dirZ = dir[1];
			this.start = start;
			this.tier = tier;
			this.grounded = entity.isOnGround();
		}
	}

	/** Ticks without a live touch after which a hold ends without a throw (the wire went dead or was cut). */
	private static final int DEAD_WIRE = 40;

	/** Game time of each entity's last live touch. Server thread. */
	private static final Map<LivingEntity, Long> LAST = new WeakHashMap<>();
	private static final Map<LivingEntity, Hold> HELD = new WeakHashMap<>();
	/** Holds through a player line: what ends them instead of a throw (R98). */
	private static final Map<LivingEntity, LineEnd> LINES = new WeakHashMap<>();

	/** The end of a hold through a line: the line breaks (or comes free) instead of a throw. */
	public interface LineEnd {
		void released(LineRules.Release release);
	}

	private static final String PROTOCOL = "1";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation("creativecommon", "wire_hold"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	private WireHold() {}

	public static void register() {
		CHANNEL.messageBuilder(Held.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder(Held::write).decoder(Held::read).consumerMainThread(Held::handle).add();
		CHANNEL.messageBuilder(Free.class, 1, NetworkDirection.PLAY_TO_SERVER)
				.encoder((m, buf) -> {}).decoder(buf -> new Free()).consumerMainThread(Free::handle).add();
	}

	/**
	 * A live wire of {@code tier} (1 LV, 2 MV, 3 HV) touches {@code entity}; the wire is at ({@code wireX}, {@code wireZ}).
	 * Call on every touch. A new contact rolls for a hold; true when a hold started.
	 */
	public static boolean contact(LivingEntity entity, int tier, double wireX, double wireZ) {
		if (entity.level.isClientSide) return false;
		long now = entity.level.getGameTime();
		Long last = LAST.put(entity, now);
		if (HELD.containsKey(entity) || last != null && !ShockRules.newContact(now - last)) return false;
		if (!entity.isAlive() || entity.isPassenger() || Shocked.immune(entity)) return false;
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
		if (ShockRules.holdBlocked(tier, Shocked.faraday(entity, EquipmentSlot.FEET), Shocked.faraday(entity, EquipmentSlot.LEGS),
				Shocked.fullFaraday(entity))) return false;
		if (entity.getRandom().nextDouble() >= ShockRules.holdChance(tier, CommonConfig.SHOCKED.wireHoldChance.get())) return false;
		HELD.put(entity, new Hold(entity, Shocked.direction(entity, wireX, wireZ), now, tier));
		ShockDeaths.mark(entity);
		stop(entity);
		entity.hurtMarked = true;
		if (entity instanceof ServerPlayer player) tell(player, tier);
		return true;
	}

	/**
	 * A player line of {@code entity} touches a live LV source at ({@code wireX}, {@code wireZ}) (R98): a hold without the
	 * chance roll, with the same Faraday, immunity and mode rules as a wire. True when the hold started; {@code end} hears
	 * how it ended.
	 */
	public static boolean lineContact(LivingEntity entity, int tier, double wireX, double wireZ, LineEnd end) {
		if (entity.level.isClientSide || HELD.containsKey(entity)) return false;
		if (!entity.isAlive() || entity.isPassenger() || Shocked.immune(entity)) return false;
		if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
		if (faradayStops(entity, tier)) return false;
		long now = entity.level.getGameTime();
		LAST.put(entity, now);
		HELD.put(entity, new Hold(entity, Shocked.direction(entity, wireX, wireZ), now, tier));
		LINES.put(entity, end);
		ShockDeaths.mark(entity);
		stop(entity);
		entity.hurtMarked = true;
		if (entity instanceof ServerPlayer player) tell(player, tier);
		return true;
	}

	/** True when the Faraday pieces {@code entity} wears stop a hold of {@code tier} (R83; for a line, R117). */
	public static boolean faradayStops(LivingEntity entity, int tier) {
		return ShockRules.holdBlocked(tier, Shocked.faraday(entity, EquipmentSlot.FEET), Shocked.faraday(entity, EquipmentSlot.LEGS),
				Shocked.fullFaraday(entity));
	}

	/** Ends a line hold of {@code entity} quietly (the line stopped being used); nothing is told to the line. */
	public static void dropLine(LivingEntity entity) {
		if (LINES.remove(entity) == null) return;
		HELD.remove(entity);
		if (entity instanceof ServerPlayer player) {
			ShockedMoves.allow(player);
			tell(player, 0);
		}
	}

	/** True while a wire holds {@code entity}; a held entity gets no wire push. */
	public static boolean held(LivingEntity entity) {
		return HELD.containsKey(entity);
	}

	/** A live source still touches a held {@code entity} without a new contact (an item held to a live row, R89). */
	public static void keepAlive(LivingEntity entity) {
		if (HELD.containsKey(entity)) LAST.put(entity, entity.level.getGameTime());
	}

	/**
	 * False when a held player's move to ({@code x}, {@code y}, {@code z}) leaves the spot, in any direction. A jump from a
	 * hold on the ground ends it with the throw built up so far, except from an HV source (R94).
	 */
	public static boolean mayMove(ServerPlayer player, double x, double y, double z) {
		Hold hold = HELD.get(player);
		if (hold == null) return true;
		if (hold.grounded && ShockRules.jumpBreaksHold(hold.tier) && ShockRules.jumped(hold.y, y)) {
			release(player, hold, false);
			return true;
		}
		return !ShockRules.leavesHold(x - hold.x, y - hold.y, z - hold.z);
	}

	/**
	 * The player switched the selected hotbar item while their Shocked level allows it (R87): a hold ends with the throw
	 * built up so far.
	 */
	public static void switched(ServerPlayer player) {
		Hold hold = HELD.get(player);
		if (hold == null || !ShockRules.switchBreaksHold(Shocked.acting(player))) return;
		LineEnd line = LINES.remove(player);
		if (line != null) {
			// a line breaks without durability loss (R98)
			HELD.remove(player);
			ShockedMoves.allow(player);
			tell(player, 0);
			line.released(LineRules.Release.SWITCHED);
			return;
		}
		release(player, hold, false);
	}

	/**
	 * The held player jumped or crouched, on the ground or in the air (R94): the hold ends with the throw built up so far,
	 * except from an HV source, which runs to the maximum throw. Whatever the player's Shocked level.
	 */
	public static void jumpOrCrouch(ServerPlayer player) {
		Hold hold = HELD.get(player);
		if (hold != null && ShockRules.jumpBreaksHold(hold.tier)) release(player, hold, false);
	}

	/**
	 * Every server tick of a living entity: keeps a held mob on the spot, throws at the largest throw once the hold has
	 * lasted the configured time (then immunity), and ends a hold without a throw once the wire is dead, the entity died,
	 * changed mode or was moved away.
	 */
	static void tick(LivingEntity entity) {
		Hold hold = HELD.get(entity);
		if (hold == null) return;
		long now = entity.level.getGameTime();
		double dx = entity.getX() - hold.x, dy = entity.getY() - hold.y, dz = entity.getZ() - hold.z;
		if (now - LAST.getOrDefault(entity, now) > DEAD_WIRE || !entity.isAlive() || entity.isPassenger() || dx * dx + dy * dy + dz * dz > 4
				|| entity instanceof Player player && (player.isCreative() || player.isSpectator())) {
			HELD.remove(entity);
			if (entity instanceof ServerPlayer player) tell(player, 0);
			LineEnd line = LINES.remove(entity);
			if (line != null) line.released(LineRules.Release.DEAD);
			return;
		}
		if (ShockRules.holdMaxed(now - hold.start, maxTicks())) {
			release(entity, hold, true);
			return;
		}
		entity.fallDistance = 0;
		if (entity instanceof Player) return;
		// a mob: back on the spot, no walking, no fall
		entity.setPos(hold.x, hold.y, hold.z);
		stop(entity);
		if (entity instanceof Mob mob) mob.getNavigation().stop();
	}

	private static void stop(LivingEntity entity) {
		entity.setDeltaMovement(0, 0, 0);
	}

	private static int maxTicks() {
		return CommonConfig.SHOCKED.wireHoldMaxSeconds.get() * 20;
	}

	/** Ends the hold with a throw away from the wire; at the largest throw the immunity starts (R85). */
	private static void release(LivingEntity entity, Hold hold, boolean maxed) {
		HELD.remove(entity);
		LineEnd line = LINES.remove(entity);
		if (line != null) {
			// a line hold breaks the line instead of a throw (R98)
			ShockDeaths.mark(entity);
			if (entity instanceof ServerPlayer player) {
				ShockedMoves.allow(player);
				tell(player, 0);
			}
			if (maxed) Shocked.startImmunity(entity);
			line.released(maxed ? LineRules.Release.MAXED : LineRules.Release.FREED);
			return;
		}
		CommonConfig.ShockedConfig config = CommonConfig.SHOCKED;
		long heldTicks = entity.level.getGameTime() - hold.start;
		double strength = ShockRules.throwStrength(maxed ? Long.MAX_VALUE / 2 : heldTicks, config.wireHoldThrowBase.get(),
				config.wireHoldThrowMax.get(), maxTicks());
		entity.setDeltaMovement(hold.dirX * strength, Math.max(ShockRules.throwLift(hold.tier), entity.getDeltaMovement().y),
				hold.dirZ * strength);
		entity.hurtMarked = true;
		ShockDeaths.mark(entity);
		if (entity instanceof ServerPlayer player) {
			ShockedMoves.allow(player);
			tell(player, 0);
		}
		if (maxed) Shocked.startImmunity(entity);
	}

	/** Tells the player's client the tier of its hold, 0 when it ended. */
	private static void tell(ServerPlayer player, int tier) {
		if (player.connection != null && CHANNEL.isRemotePresent(player.connection.connection)) {
			CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Held(tier));
		}
	}

	/** Server to client: the local player is held by a source of {@code tier}, 0 when free. */
	public record Held(int tier) {
		void write(FriendlyByteBuf buf) {
			buf.writeByte(tier);
		}

		static Held read(FriendlyByteBuf buf) {
			return new Held(buf.readByte());
		}

		static void handle(Held m, Supplier<NetworkEvent.Context> ctx) {
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ShockedClient.held(m.tier));
			ctx.get().setPacketHandled(true);
		}
	}

	/** Client to server: the held player pressed jump or crouch. */
	public record Free() {
		static void handle(Free m, Supplier<NetworkEvent.Context> ctx) {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) jumpOrCrouch(player);
			ctx.get().setPacketHandled(true);
		}
	}

	/** Client side: the held player pressed jump or crouch. */
	public static void sendFree() {
		CHANNEL.sendToServer(new Free());
	}
}
