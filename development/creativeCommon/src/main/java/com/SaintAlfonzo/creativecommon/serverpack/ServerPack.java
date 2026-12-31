// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.serverpack;

import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Function;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * /serverpack: updates, restarts and rollbacks of a dedicated server from chat. The work is done by the launcher outside
 * the game (tools/server_launcher, feature_writeup/design_server_updates.md); this passes commands on, shows admins what
 * the launcher says, keeps joins closed while an update is checked and shows that the main thread is alive.
 */
public final class ServerPack {
	private static final int ADMIN = 4;
	private static final long BEAT = 5_000, LOOK = 1_000, RECENT = 24 * 3600_000L;
	private static final LauncherLink LINK = LauncherLink.present() ? new LauncherLink(Path.of("")) : null;
	private static long beatAt, lookAt;

	private ServerPack() {
	}

	/** Asked by the login mixin when a join is decided. */
	public static String closedReason() {
		return LINK == null ? null : LINK.closedReason();
	}

	@SubscribeEvent
	public static void onCommands(RegisterCommandsEvent event) {
		if (event.getCommandSelection() != Commands.CommandSelection.DEDICATED) return;
		var root = Commands.literal("serverpack").requires(s -> s.hasPermission(ADMIN));
		for (String word : new String[] {"check", "cancel", "status"}) root.then(plain(word, word));
		for (String word : new String[] {"update", "restart", "rollback", "stop"}) root.then(timed(Commands.literal(word), c -> word));
		root.then(plain("logs", "logs").then(Commands.argument("name", StringArgumentType.word())
				.executes(c -> ask(c.getSource(), "logs " + StringArgumentType.getString(c, "name")))));
		root.then(Commands.literal("world").then(plain("list", "world list")).then(Commands.literal("restore")
				.then(timed(Commands.argument("name", StringArgumentType.word()), c -> "world restore " + StringArgumentType.getString(c, "name")))));
		event.getDispatcher().register(root);
	}

	private static LiteralArgumentBuilder<CommandSourceStack> plain(String word, String command) {
		return Commands.literal(word).executes(c -> ask(c.getSource(), command));
	}

	/** The command alone (the launcher's own delay), with "now", or with a number of minutes. */
	private static <T extends ArgumentBuilder<CommandSourceStack, T>> T timed(T node, Function<CommandContext<CommandSourceStack>, String> command) {
		return node.executes(c -> ask(c.getSource(), command.apply(c)))
				.then(Commands.literal("now").executes(c -> ask(c.getSource(), command.apply(c) + " now")))
				.then(Commands.argument("minutes", IntegerArgumentType.integer(1, 24 * 60))
						.executes(c -> ask(c.getSource(), command.apply(c) + " " + IntegerArgumentType.getInteger(c, "minutes"))));
	}

	private static int ask(CommandSourceStack source, String command) {
		if (LINK == null) {
			source.sendFailure(Component.translatable("creativecommon.server_pack.no_launcher"));
			return 0;
		}
		try {
			LINK.request(command, source.getTextName());
		} catch (IOException e) {
			LogUtils.getLogger().warn("[serverpack] could not pass on \"{}\": {}", command, e.toString());
			source.sendFailure(Component.translatable("creativecommon.server_pack.failed", e.toString()));
			return 0;
		}
		source.sendSuccess(Component.translatable("creativecommon.server_pack.asked"), false);
		return 1;
	}

	@SubscribeEvent
	public static void onTick(TickEvent.ServerTickEvent event) {
		if (LINK == null || event.phase != TickEvent.Phase.END) return;
		long now = System.currentTimeMillis();
		if (Math.abs(now - beatAt) >= BEAT) {
			beatAt = now;
			LINK.beat();
		}
		if (Math.abs(now - lookAt) < LOOK) return;
		lookAt = now;
		MinecraftServer server = event.getServer();
		for (LauncherLink.Message m : LINK.news()) {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) if (p.hasPermissions(ADMIN)) show(p, m);
		}
	}

	@SubscribeEvent
	public static void onJoin(PlayerEvent.PlayerLoggedInEvent event) {
		if (LINK == null || !(event.getEntity() instanceof ServerPlayer p) || !p.hasPermissions(ADMIN)) return;
		LauncherLink.Message m = LINK.latest(RECENT);
		if (m != null) show(p, m);
	}

	private static void show(ServerPlayer player, LauncherLink.Message m) {
		player.sendSystemMessage(Component.translatable("creativecommon.server_pack.says", m.text()).withStyle(ChatFormatting.GRAY));
	}
}
