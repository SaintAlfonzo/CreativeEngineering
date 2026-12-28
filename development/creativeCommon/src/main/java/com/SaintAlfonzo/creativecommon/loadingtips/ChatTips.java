// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.loadingtips;

import com.SaintAlfonzo.creativecommon.CommonConfig;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * A tip in chat for each player every {@code [chat_tips] minutes} of their own play time (TODO ui/loadingtips #2): the
 * pack's own tips ({@link Tip#own}), from the loading screens' files, with the same gates asked of the server.
 * {@code /playersettings tips on|off} is each player's own switch. The switch, the play time of the last tip and the
 * dimensions the player has been in stay in their player data, through death.
 */
public final class ChatTips {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final String DATA = "creativecommon_tips";
	private static final String OFF = "off";
	private static final String LAST = "last";
	private static final String VISITED = "visited";
	private static final int LABEL_COLOR = 0x3AB35A; // the loading screens' label
	private static final int OPERATOR_LEVEL = 2;
	private static final int CHECK_TICKS = 20;

	private static volatile List<Tip> tips = List.of();
	private static final Map<UUID, TipDeck> DECKS = new HashMap<>();

	private ChatTips() {}

	private record PlayerReader(ServerPlayer player) implements Tip.Reader {
		@Override
		public Object config(String key) {
			return TipConfig.value(key);
		}

		@Override
		public boolean operator() {
			return player.hasPermissions(OPERATOR_LEVEL);
		}

		@Override
		public boolean visited(String dimension) {
			return data(player).getList(VISITED, Tag.TAG_STRING).contains(StringTag.valueOf(dimension));
		}
	}

	/** This feature's part of the player data that survives death. */
	private static CompoundTag data(ServerPlayer player) {
		return child(child(player.getPersistentData(), Player.PERSISTED_NBT_TAG), DATA);
	}

	private static CompoundTag child(CompoundTag tag, String key) {
		if (!tag.contains(key, Tag.TAG_COMPOUND)) tag.put(key, new CompoundTag());
		return tag.getCompound(key);
	}

	@SubscribeEvent
	public static void onReload(AddReloadListenerEvent event) {
		event.addListener((ResourceManagerReloadListener) manager -> {
			TipFiles.Result read = TipSources.read();
			List<Tip> own = read.tips().stream().filter(Tip::own).toList();
			synchronized (DECKS) {
				tips = own;
				DECKS.clear();
			}
			LOGGER.info("Chat tips: {} own tips of {}", own.size(), read);
		});
	}

	@SubscribeEvent
	public static void onServerStopped(ServerStoppedEvent event) {
		synchronized (DECKS) {
			DECKS.clear();
		}
	}

	@SubscribeEvent
	public static void onJoinLevel(EntityJoinLevelEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player)) return;
		CompoundTag data = data(player);
		ListTag visited = data.getList(VISITED, Tag.TAG_STRING);
		StringTag here = StringTag.valueOf(event.getLevel().dimension().location().toString());
		if (!visited.contains(here)) visited.add(here);
		data.put(VISITED, visited);
	}

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END || event.side != LogicalSide.SERVER || event.player.tickCount % CHECK_TICKS != 0
				|| !CommonConfig.CHAT_TIPS.enabled.get() || !(event.player instanceof ServerPlayer player)) return;
		CompoundTag data = data(player);
		int played = player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME));
		// first time here, or the statistics were reset: a full wait from now
		if (!data.contains(LAST, Tag.TAG_INT) || data.getInt(LAST) > played) data.putInt(LAST, played);
		if (played - data.getInt(LAST) < CommonConfig.CHAT_TIPS.minutes.get() * 1200) return;
		data.putInt(LAST, played);
		if (!data.getBoolean(OFF)) send(player);
	}

	private static void send(ServerPlayer player) {
		PlayerReader reader = new PlayerReader(player);
		Tip tip;
		synchronized (DECKS) {
			tip = DECKS.computeIfAbsent(player.getUUID(), id -> new TipDeck(tips, new Random())).next(t -> t.shows(reader));
		}
		if (tip == null) return;
		Component label = Component.translatable("creativecommon.loading_tips.label").withStyle(s -> s.withColor(LABEL_COLOR)
				.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("creativecommon.chat_tips.hint")))
				.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/playersettings tips off")));
		player.sendSystemMessage(Component.empty().append(label).append(" ").append(TipText.component(tip.textFor(reader), ChatTips::key)));
		LOGGER.debug("Chat tips: {} to {}", tip.id(), player.getGameProfile().getName());
	}

	/** The client puts in the key bound to an action; hovering it names the action. */
	private static Component key(String action) {
		return Component.keybind(action).withStyle(s -> s.withHoverEvent(
				new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable(action))));
	}

	/** {@code /playersettings tips [on|off]}, added to that command by {@code playersettings.PlayerSettings}. */
	public static LiteralArgumentBuilder<CommandSourceStack> command() {
		return Commands.literal("tips").executes(ctx -> tell(ctx.getSource(), data(ctx.getSource().getPlayerOrException())))
				.then(Commands.literal("on").executes(ctx -> set(ctx.getSource(), false)))
				.then(Commands.literal("off").executes(ctx -> set(ctx.getSource(), true)));
	}

	private static int set(CommandSourceStack source, boolean off) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		CompoundTag data = data(source.getPlayerOrException());
		data.putBoolean(OFF, off);
		return tell(source, data);
	}

	private static int tell(CommandSourceStack source, CompoundTag data) {
		boolean server = CommonConfig.CHAT_TIPS.enabled.get();
		boolean on = server && !data.getBoolean(OFF);
		source.sendSuccess(!server ? Component.translatable("creativecommon.chat_tips.server_off")
				: on ? Component.translatable("creativecommon.chat_tips.on", CommonConfig.CHAT_TIPS.minutes.get())
				: Component.translatable("creativecommon.chat_tips.off"), false);
		return on ? 1 : 0;
	}
}
