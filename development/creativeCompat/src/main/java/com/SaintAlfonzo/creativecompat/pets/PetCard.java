// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.pets;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.client.PetCardView;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.Entry;
import com.SaintAlfonzo.creativecompat.pets.PetRecords.State;
import com.SaintAlfonzo.creativecompat.share.ShareChat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Hovering a pet's name in chat shows the pet and its stats (plan_pet_overhaul.md PET-12). The client asks for the
 * hovered entity's card; the server answers for pets, loaded ones and those in {@link PetRecords}, with what a
 * player standing next to the pet could see: its synced data and the lines below. Never a position or an inventory.
 * For a wild mob shared in chat not long ago ({@link ShareChat}) the card is its type and health only, without a picture.
 * Only loaded with Domestication Innovation.
 */
public final class PetCard {

	/** Asks per player and second, over which the server does not answer. */
	private static final int ASKS = 5;
	private static final Map<UUID, long[]> ASKED = new HashMap<>();

	private static final String VERSION = "1";
	// A client or server without this channel still connects; the card then never shows.
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeCompat.MOD_ID, "pet_card"), () -> VERSION, v -> true, v -> true);

	private PetCard() {}

	public static void register() {
		CHANNEL.registerMessage(0, Ask.class, (ask, buf) -> buf.writeUUID(ask.pet), buf -> new Ask(buf.readUUID()), Ask::handle);
		CHANNEL.registerMessage(1, Card.class, Card::encode, Card::decode, Card::handle);
	}

	/** Forge bus. */
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		ASKED.remove(event.getEntity().getUUID());
	}

	public record Ask(UUID pet) {

		void handle(Supplier<NetworkEvent.Context> context) {
			NetworkEvent.Context c = context.get();
			if (c.getDirection() == NetworkDirection.PLAY_TO_SERVER) {
				c.enqueueWork(() -> {
					ServerPlayer player = c.getSender();
					if (player == null || !allowed(player)) return;
					Card card = card(player.getLevel(), pet);
					if (card != null) CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), card);
				});
			}
			c.setPacketHandled(true);
		}
	}

	/** @param data {@code SynchedEntityData.getAll}, null for a card without a picture */
	public record Card(UUID pet, ResourceLocation type, List<SynchedEntityData.DataItem<?>> data, List<Component> lines) {

		void encode(FriendlyByteBuf buf) {
			buf.writeUUID(pet);
			buf.writeResourceLocation(type);
			buf.writeCollection(lines, FriendlyByteBuf::writeComponent);
			SynchedEntityData.pack(data, buf);
		}

		static Card decode(FriendlyByteBuf buf) {
			UUID pet = buf.readUUID();
			ResourceLocation type = buf.readResourceLocation();
			List<Component> lines = buf.readList(FriendlyByteBuf::readComponent);
			return new Card(pet, type, SynchedEntityData.unpack(buf), lines);
		}

		void handle(Supplier<NetworkEvent.Context> context) {
			NetworkEvent.Context c = context.get();
			if (c.getDirection() == NetworkDirection.PLAY_TO_CLIENT) {
				c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PetCardView.received(this)));
			}
			c.setPacketHandled(true);
		}
	}

	private static boolean allowed(ServerPlayer player) {
		long second = player.getLevel().getGameTime() / 20;
		long[] asked = ASKED.computeIfAbsent(player.getUUID(), id -> new long[2]);
		if (asked[0] != second) {
			asked[0] = second;
			asked[1] = 0;
		}
		return ++asked[1] <= ASKS;
	}

	/** Null when the entity is unknown, or neither a pet nor a mob shared in chat lately. */
	static Card card(ServerLevel level, UUID id) {
		MinecraftServer server = level.getServer();
		for (ServerLevel each : server.getAllLevels()) {
			Entity entity = each.getEntity(id);
			if (!(entity instanceof LivingEntity living) || !living.isAlive()) continue;
			if (Pets.isPet(living)) return card(server, id, living, null);
			if (ShareChat.recentlyShared(id)) return wild(living);
		}
		Entry entry = PetRecords.get(server).find(id);
		if (entry == null) return null;
		LivingEntity pet = PetRevival.build(level, entry);
		return pet == null ? null : card(server, id, pet, entry);
	}

	private static Card wild(LivingEntity mob) {
		List<Component> lines = new ArrayList<>();
		if (mob.hasCustomName()) lines.add(mob.getType().getDescription().copy());
		lines.add(line("health", number(mob.getHealth()), number(mob.getMaxHealth())));
		return new Card(mob.getUUID(), ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()), null, lines);
	}

	private static Card card(MinecraftServer server, UUID id, LivingEntity pet, Entry entry) {
		List<Component> lines = new ArrayList<>();
		if (pet.hasCustomName()) lines.add(pet.getType().getDescription().copy());
		UUID owner = Pets.owner(pet);
		if (owner != null) {
			server.getProfileCache().get(owner).ifPresent(profile -> lines.add(line("owner", profile.getName())));
		}
		// a record also stands behind a living pet: one carried, or one just back and not saved yet
		if (entry == null || entry.returned || entry.state == State.CARRIED) {
			lines.add(line("health", number(pet.getHealth()), number(pet.getMaxHealth())));
		} else {
			lines.add(line(entry.state == State.BED ? "at_bed" : "at_lantern"));
			lines.add(line("max_health", number(pet.getMaxHealth())));
		}
		if (pet.getArmorValue() > 0) lines.add(line("armor", pet.getArmorValue()));
		double attack = value(pet, Attributes.ATTACK_DAMAGE);
		if (attack > 0 && !(pet instanceof AbstractHorse)) lines.add(line("attack", number(attack)));
		if (pet instanceof AbstractHorse horse) {
			lines.add(line("speed", number(value(pet, Attributes.MOVEMENT_SPEED) * 42.16)));
			double jump = horse.getCustomJump();
			lines.add(line("jump", number(-0.1817584952 * jump * jump * jump + 3.689713992 * jump * jump + 2.128599134 * jump - 0.343930367)));
		}
		int deaths = pet.getPersistentData().getInt(PetRevival.DEATHS);
		if (deaths > 0) lines.add(line("deaths", deaths));
		List<SynchedEntityData.DataItem<?>> data = pet.getEntityData().getAll();
		return new Card(id, ForgeRegistries.ENTITY_TYPES.getKey(pet.getType()), data, lines);
	}

	private static double value(LivingEntity pet, Attribute attribute) {
		return pet.getAttributes().hasAttribute(attribute) ? pet.getAttributeValue(attribute) : 0;
	}

	private static Component line(String key, Object... args) {
		return Component.translatable("gui.creativecompat.pet_card." + key, args);
	}

	private static String number(double value) {
		double rounded = Math.round(value * 10) / 10.0;
		return rounded == Math.rint(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded);
	}
}
