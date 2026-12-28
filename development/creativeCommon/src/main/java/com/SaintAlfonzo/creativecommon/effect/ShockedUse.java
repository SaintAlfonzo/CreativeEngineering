// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.effect;

import java.util.List;
import java.util.function.Supplier;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.SaintAlfonzo.creativecommon.client.ShockedClient;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.BlockSnapshot;
import net.minecraftforge.event.entity.player.FillBucketEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * {@code [shocked] useItemsWhenShocked} (TODO effects #31): shocked players use and attack at random with either hand.
 * <p>
 * The server picks the moment and asks the client, the only side that knows whether the player's own inventory is open:
 * an open container screen is closed and nothing else happens, otherwise the client answers and the server acts. While
 * it acts, item use that would fill an empty spot or leave one is canceled ({@link #onPlace}), so blocks are changed in
 * place (stripping, paths, weathering) but never placed or broken.
 */
public final class ShockedUse {

	private static final String PROTOCOL = "1";
	private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation("creativecommon", "shocked_use"),
			() -> PROTOCOL, NetworkRegistry.acceptMissingOr(PROTOCOL), NetworkRegistry.acceptMissingOr(PROTOCOL));

	/** The player acting at random right now. Server thread. */
	private static ServerPlayer acting;
	/** Players asked and not answered yet, so a client cannot act unasked. */
	private static final java.util.Set<ServerPlayer> ASKED = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

	private ShockedUse() {}

	public static void register() {
		CHANNEL.messageBuilder(Ask.class, 0, NetworkDirection.PLAY_TO_CLIENT)
				.encoder((m, buf) -> {}).decoder(buf -> new Ask()).consumerMainThread(Ask::handle).add();
		CHANNEL.messageBuilder(Go.class, 1, NetworkDirection.PLAY_TO_SERVER)
				.encoder((m, buf) -> {}).decoder(buf -> new Go()).consumerMainThread(Go::handle).add();
	}

	static void tick(ServerPlayer player, int level) {
		if (!CommonConfig.SHOCKED.useItemsWhenShocked.get() || player.isSpectator()) return;
		List<? extends Double> rates = CommonConfig.SHOCKED.usesPerSecond.get();
		if (rates.isEmpty()) return;
		double rate = rates.get(Math.min(level, rates.size()) - 1);
		if (player.getRandom().nextDouble() >= rate / 20 || !CHANNEL.isRemotePresent(player.connection.connection)) return;
		ASKED.add(player);
		CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Ask());
	}

	private static void act(ServerPlayer player) {
		if (!ASKED.remove(player) || Shocked.level(player) == 0 || !player.isAlive()) return;
		if (player.containerMenu != player.inventoryMenu) return;
		InteractionHand hand = player.getRandom().nextBoolean() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		boolean attack = player.getRandom().nextBoolean();
		acting = player;
		try {
			HitResult hit = aim(player);
			if (hit instanceof EntityHitResult entity) {
				if (attack) player.attack(entity.getEntity());
				else player.interactOn(entity.getEntity(), hand);
			} else if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
				BlockState state = player.level.getBlockState(block.getBlockPos());
				if (attack) state.attack(player.level, block.getBlockPos(), player);
				else if (!explodes(state)) {
					if (!player.gameMode.useItemOn(player, player.level, player.getItemInHand(hand), hand, block).consumesAction()) {
						player.gameMode.useItem(player, player.level, player.getItemInHand(hand), hand);
					}
				}
			} else if (!attack) {
				player.gameMode.useItem(player, player.level, player.getItemInHand(hand), hand);
			}
			player.swing(hand, true);
			player.containerMenu.sendAllDataToRemote();
		} finally {
			acting = null;
		}
	}

	/** Blocks that break others when used. */
	private static boolean explodes(BlockState state) {
		return state.getBlock() instanceof TntBlock || state.getBlock() instanceof BedBlock || state.getBlock() instanceof RespawnAnchorBlock;
	}

	private static HitResult aim(ServerPlayer player) {
		HitResult block = player.pick(player.getReachDistance(), 1.0F, false);
		Vec3 eye = player.getEyePosition();
		Vec3 look = player.getViewVector(1.0F).scale(player.getAttackRange());
		double max = Math.min(look.lengthSqr(), block.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : block.getLocation().distanceToSqr(eye));
		EntityHitResult entity = ProjectileUtil.getEntityHitResult(player, eye, eye.add(look),
				player.getBoundingBox().expandTowards(look).inflate(1.0), (Entity e) -> !e.isSpectator() && e.isPickable(), max);
		return entity != null ? entity : block;
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onPlace(BlockEvent.EntityPlaceEvent event) {
		if (acting == null || event.getEntity() != acting) return;
		if (event instanceof BlockEvent.EntityMultiPlaceEvent multi) {
			for (BlockSnapshot snapshot : multi.getReplacedBlockSnapshots()) {
				if (!allowed(snapshot)) event.setCanceled(true);
			}
		} else if (!allowed(event.getBlockSnapshot())) {
			event.setCanceled(true);
		}
	}

	private static boolean allowed(BlockSnapshot snapshot) {
		return ShockRules.changeAllowed(snapshot.getReplacedBlock().getMaterial().isReplaceable(), snapshot.getCurrentBlock().isAir());
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onBreak(BlockEvent.BreakEvent event) {
		if (acting != null && event.getPlayer() == acting) event.setCanceled(true);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onBucket(FillBucketEvent event) {
		if (acting != null && event.getEntity() == acting) event.setCanceled(true);
	}

	/** Server to client: act at random, unless a container screen is open. */
	public record Ask() {
		static void handle(Ask m, Supplier<NetworkEvent.Context> ctx) {
			DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
				if (!ShockedClient.closeContainerScreen()) CHANNEL.sendToServer(new Go());
			});
			ctx.get().setPacketHandled(true);
		}
	}

	/** Client to server: no container screen was open. */
	public record Go() {
		static void handle(Go m, Supplier<NetworkEvent.Context> ctx) {
			ServerPlayer player = ctx.get().getSender();
			if (player != null) act(player);
			ctx.get().setPacketHandled(true);
		}
	}
}
