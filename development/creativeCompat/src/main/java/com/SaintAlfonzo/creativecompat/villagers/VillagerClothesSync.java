// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.villagers;

import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.SaintAlfonzo.creativecompat.compat.VillagerClothes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Sends an MCA villager's clothing slots ({@link VillagerClothes}) to the players near it, for drawing: when a player starts
 * seeing it, and at the end of a server tick in which they changed (mob-and-block-tweaks #11).
 */
public final class VillagerClothesSync {

	private static final String VERSION = "1";
	// A client without this channel still connects; it then draws no clothing.
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeCompat.MOD_ID, "villager_clothes"), () -> VERSION, v -> true, v -> true);

	private static final Set<LivingEntity> CHANGED = Collections.newSetFromMap(new WeakHashMap<>());

	private VillagerClothesSync() {
	}

	/** The four clothing stacks of one entity, head to feet. */
	public record Clothes(int entity, List<ItemStack> stacks) {}

	public static void register() {
		CHANNEL.messageBuilder(Clothes.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> {
					buf.writeVarInt(m.entity).writeVarInt(m.stacks.size());
					for (ItemStack stack : m.stacks) buf.writeItem(stack);
				})
				.decoder(buf -> {
					int entity = buf.readVarInt(), n = Math.min(buf.readVarInt(), 8);
					List<ItemStack> stacks = new ArrayList<>(n);
					for (int i = 0; i < n; i++) stacks.add(buf.readItem());
					return new Clothes(entity, stacks);
				})
				.consumerMainThread(VillagerClothesSync::receive)
				.add();
		MinecraftForge.EVENT_BUS.addListener(VillagerClothesSync::onTrack);
		MinecraftForge.EVENT_BUS.addListener(VillagerClothesSync::onServerTick);
	}

	/** Server: the clothing changed; sent at the end of the tick. */
	public static void changed(LivingEntity entity) {
		CHANGED.add(entity);
	}

	private static Clothes message(LivingEntity entity) {
		SimpleContainer clothes = VillagerClothes.clothes(entity);
		List<ItemStack> stacks = new ArrayList<>(clothes.getContainerSize());
		for (int i = 0; i < clothes.getContainerSize(); i++) stacks.add(clothes.getItem(i));
		return new Clothes(entity.getId(), stacks);
	}

	private static void onTrack(PlayerEvent.StartTracking event) {
		if (!(event.getTarget() instanceof LivingEntity entity) || !VillagerClothes.has(entity)
				|| !(event.getEntity() instanceof ServerPlayer player)
				|| !CHANNEL.isRemotePresent(player.connection.getConnection())) return;
		Clothes m = message(entity);
		if (m.stacks.stream().allMatch(ItemStack::isEmpty)) return;
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), m);
	}

	private static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || CHANGED.isEmpty()) return;
		List<LivingEntity> due = new ArrayList<>(CHANGED);
		CHANGED.clear();
		for (LivingEntity entity : due) {
			if (entity.isRemoved() || entity.level.isClientSide) continue;
			CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message(entity));
		}
	}

	private static void receive(Clothes m, Supplier<NetworkEvent.Context> context) {
		context.get().setPacketHandled(true);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.SaintAlfonzo.creativecompat.client.VillagerClothesRender.receive(m.entity, m.stacks));
	}
}
