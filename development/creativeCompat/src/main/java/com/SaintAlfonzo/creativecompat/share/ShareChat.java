// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.share;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.CreativeCompat;
import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.ChatMessageContent;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;

/**
 * Shares an item in a slot or a mob in view in chat (plan_pet_overhaul.md PET-59; keys: client/ShareKeys). The client
 * says only which slot or which entity; what stands in chat is the server's own stack or mob, so nothing can be made up.
 * The one stack a client sends is an item of a creative tab, and only a creative player's is taken: such a player can
 * make any item as it is.
 *
 * <p>The line goes out as a system-signed message under the player's name: an unsigned one carrying the player's id
 * would break the signature chain of clients with keys. Mutes and chat bridges see it as any other line.
 */
public final class ShareChat {

	private static final Logger LOGGER = LogUtils.getLogger();

	public static final String SHARED = "shared", COOLDOWN = "cooldown", EMPTY = "empty", BAD_SLOT = "bad_slot",
			BAD_TARGET = "bad_target", TOO_FAR = "too_far", HIDDEN = "hidden";

	/** Characters of one chat piece as JSON; the network's own limit is 262144. */
	private static final int PIECE = 16384;
	/** How long and for how many mobs a shared name shows a card (pets/PetCard). */
	private static final long CARD_MS = 10 * 60 * 1000;
	private static final int CARDS = 64;

	private static final Map<UUID, Long> LAST = new HashMap<>();
	private static final RecentIds RECENT = new RecentIds(CARDS, CARD_MS);

	private static final String VERSION = "1";
	// A client or server without this channel still connects; the key then does nothing.
	public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
			new ResourceLocation(CreativeCompat.MOD_ID, "share"), () -> VERSION, v -> true, v -> true);

	private ShareChat() {}

	public static void register() {
		CHANNEL.messageBuilder(SlotAsk.class, 0, NetworkDirection.PLAY_TO_SERVER)
				.encoder((ask, buf) -> buf.writeVarInt(ask.container).writeVarInt(ask.index))
				.decoder(buf -> new SlotAsk(buf.readVarInt(), buf.readVarInt()))
				.consumerMainThread((ask, context) -> receive(context.get(), ask, (player, a) -> slot(player, a.container, a.index)))
				.add();
		CHANNEL.messageBuilder(MobAsk.class, 1, NetworkDirection.PLAY_TO_SERVER)
				.encoder((ask, buf) -> buf.writeVarInt(ask.entity))
				.decoder(buf -> new MobAsk(buf.readVarInt()))
				.consumerMainThread((ask, context) -> receive(context.get(), ask, (player, a) -> mob(player, a.entity)))
				.add();
		CHANNEL.messageBuilder(TabAsk.class, 2, NetworkDirection.PLAY_TO_SERVER)
				.encoder((ask, buf) -> buf.writeItem(ask.stack))
				.decoder(buf -> new TabAsk(buf.readItem()))
				.consumerMainThread((ask, context) -> receive(context.get(), ask, (player, a) -> tab(player, a.stack)))
				.add();
	}

	/** A slot of the open container. */
	public record SlotAsk(int container, int index) {}

	public record MobAsk(int entity) {}

	/** An item of a creative tab, which the server does not know. */
	public record TabAsk(ItemStack stack) {}

	private static <T> void receive(NetworkEvent.Context context, T ask, BiConsumer<ServerPlayer, T> share) {
		ServerPlayer player = context.getSender();
		if (player == null) return;
		if (player.getChatVisibility() == ChatVisiblity.HIDDEN) {
			// as the game answers a chat line of such a player
			player.sendSystemMessage(Component.translatable("chat.disabled.options").withStyle(ChatFormatting.RED));
			return;
		}
		share.accept(player, ask);
	}

	/** Shares what lies in a slot of the container the player has open. */
	public static String slot(ServerPlayer player, int container, int index) {
		AbstractContainerMenu menu = player.containerMenu;
		if (menu.containerId != container || index < 0 || !menu.stillValid(player)) return BAD_SLOT;
		ItemStack stack;
		try {
			// a backpack's upgrade slots are in no list of the menu, only here
			stack = menu.getSlot(index).getItem();
		} catch (IndexOutOfBoundsException e) {
			return BAD_SLOT;
		}
		return item(player, stack);
	}

	private static String tab(ServerPlayer player, ItemStack stack) {
		return player.isCreative() ? item(player, stack) : BAD_SLOT;
	}

	private static String item(ServerPlayer player, ItemStack stack) {
		if (stack.isEmpty()) return EMPTY;
		if (!allowed(player)) return COOLDOWN;
		send(player, ShareText.item(stack, PIECE));
		return SHARED;
	}

	/** Shares a mob the player sees. */
	public static String mob(ServerPlayer player, int id) {
		Entity entity = player.getLevel().getEntity(id);
		String refused = refusal(player, entity);
		if (refused != null) return refused;
		if (!allowed(player)) return COOLDOWN;
		RECENT.add(entity.getUUID(), Util.getMillis());
		send(player, ShareText.mob((Mob) entity));
		return SHARED;
	}

	/** Why the player cannot share this entity, null when it can. Both sides ask: the client to leave the key to chat. */
	public static String refusal(Player player, Entity entity) {
		if (!(entity instanceof Mob mob) || !mob.isAlive() || mob.isRemoved() || mob.level != player.level) return BAD_TARGET;
		if (player.distanceTo(mob) - mob.getBbWidth() / 2 > CompatConfig.SHARE.mobRange.get()) return TOO_FAR;
		return mob.isInvisibleTo(player) || !player.hasLineOfSight(mob) ? HIDDEN : null;
	}

	/** Whether this mob was shared not long ago, so that its name in chat may show a card. */
	public static boolean recentlyShared(UUID mob) {
		return RECENT.has(mob, Util.getMillis());
	}

	/** One share per player and {@code [share] cooldownSeconds}, items and mobs together. */
	private static boolean allowed(ServerPlayer player) {
		long now = Util.getMillis();
		long pause = CompatConfig.SHARE.cooldownSeconds.get() * 1000L;
		LAST.values().removeIf(last -> now - last >= pause);
		return LAST.putIfAbsent(player.getUUID(), now) == null;
	}

	private static void send(ServerPlayer player, Component text) {
		ForgeHooks.getServerChatSubmittedDecorator().decorate(player, text).thenAcceptAsync(line -> {
			// null: a mute or another listener stopped it
			if (line == null || player.hasDisconnected()) return;
			player.server.getPlayerList().broadcastChatMessage(
					PlayerChatMessage.system(new ChatMessageContent(ShareText.cut(line.getString(), 256), line)), player,
					ChatType.bind(ChatType.CHAT, player));
		}, player.server).exceptionally(e -> {
			LOGGER.error("[creativecompat] sharing in chat failed", e);
			return null;
		});
	}

	/** {@code [name]} with the item's tooltip on hover, at most {@code limit} characters of JSON ({@link ShareText}). */
	public static Component itemName(ItemStack stack, int limit) {
		return ShareText.item(stack, limit);
	}
}
