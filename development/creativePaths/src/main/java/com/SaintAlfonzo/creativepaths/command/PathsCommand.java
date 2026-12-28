// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativepaths.command;

import com.SaintAlfonzo.creativepaths.graph.PathGraph;
import com.SaintAlfonzo.creativepaths.graph.TravelCheck;
import com.SaintAlfonzo.creativepaths.world.Charting;
import com.SaintAlfonzo.creativepaths.world.OldLinks;
import com.SaintAlfonzo.creativepaths.world.PathData;
import com.SaintAlfonzo.creativepaths.world.PathsServer;
import com.SaintAlfonzo.creativepaths.world.Signs;
import com.SaintAlfonzo.creativepaths.world.Travel;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.Locale;

/**
 * {@code /cpaths} (permission 2), the test and admin door to the same server methods the clicks and screens use (brief
 * misc_2026-12-17 section 13). Every answer is one line {@code [cpaths] key=value ...}, as the rows of r1221a read it.
 * <pre>
 *   /cpaths network X Y Z                   the network of the node or sign there
 *   /cpaths sign X Y Z                      a sign: linked, edges, old (1.1.3) edges; reads its 1.1.3 link first
 *   /cpaths link X Y Z X Y Z                joins two signs with a charted edge (tests)
 *   /cpaths chart PLAYER start|finish|cancel
 *   /cpaths discover PLAYER X Y Z
 *   /cpaths travel PLAYER X Y Z X Y Z
 *   /cpaths open PLAYER X Y Z               the left click on a sign: discovers it, sends the list
 * </pre>
 */
public final class PathsCommand {

	private PathsCommand() {
	}

	public static void register(RegisterCommandsEvent event) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("cpaths").requires(s -> s.hasPermission(2));
		root.then(Commands.literal("network").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(PathsCommand::network)));
		root.then(Commands.literal("sign").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(PathsCommand::sign)));
		root.then(Commands.literal("link").then(Commands.argument("a", BlockPosArgument.blockPos())
				.then(Commands.argument("b", BlockPosArgument.blockPos()).executes(PathsCommand::link))));
		root.then(Commands.literal("chart").then(Commands.argument("player", EntityArgument.player())
				.then(Commands.literal("start").executes(c -> chart(c, "start")))
				.then(Commands.literal("finish").executes(c -> chart(c, "finish")))
				.then(Commands.literal("cancel").executes(c -> chart(c, "cancel")))));
		root.then(Commands.literal("discover").then(Commands.argument("player", EntityArgument.player())
				.then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(PathsCommand::discover))));
		root.then(Commands.literal("travel").then(Commands.argument("player", EntityArgument.player())
				.then(Commands.argument("from", BlockPosArgument.blockPos())
						.then(Commands.argument("to", BlockPosArgument.blockPos()).executes(PathsCommand::travel)))));
		root.then(Commands.literal("open").then(Commands.argument("player", EntityArgument.player())
				.then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(PathsCommand::open))));
		event.getDispatcher().register(root);
	}

	private static int say(CommandContext<CommandSourceStack> c, String line) {
		String text = "[cpaths] " + line + (PathsServer.active() ? "" : " active=false");
		c.getSource().sendSuccess(Component.literal(text), false);
		return 1;
	}

	private static String pos(BlockPos p) {
		return p.getX() + "," + p.getY() + "," + p.getZ();
	}

	private static String name(ServerPlayer p) {
		return p.getGameProfile().getName();
	}

	private static int network(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
		BlockPos p = BlockPosArgument.getSpawnablePos(c, "pos");
		ServerLevel level = c.getSource().getLevel();
		PathData data = PathData.get(level);
		PathGraph.Node n = data.graph.at(p.getX(), p.getY(), p.getZ());
		if (n == null) n = data.graph.nearest(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 4);
		if (n == null) return say(c, "network=none pos=" + pos(p));
		long id = data.graph.networkId(n.id);
		int nodes = data.graph.network(n.id).size();
		int signs = data.graph.signs(n.id).size();
		return say(c, "network=" + id + " nodes=" + nodes + " signs=" + signs);
	}

	private static int sign(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
		BlockPos p = BlockPosArgument.getSpawnablePos(c, "pos");
		ServerLevel level = c.getSource().getLevel();
		if (PathsServer.active()) OldLinks.read(level, p);
		PathGraph.Node n = PathData.get(level).signAt(p);
		if (n == null || n.edges().isEmpty()) return say(c, "sign=" + pos(p) + " linked=false");
		long old = n.edges().values().stream().filter(k -> k == PathGraph.EdgeKind.OLD_LINK).count();
		return say(c, String.format(Locale.ROOT, "sign=%s linked=true edges=%d old=%d name=\"%s\" icon=%s access=%s", pos(p), n.edges().size(), old,
				n.sign.name(), n.sign.icon(), n.sign.access()));
	}

	private static int link(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
		BlockPos a = BlockPosArgument.getSpawnablePos(c, "a"), b = BlockPosArgument.getSpawnablePos(c, "b");
		ServerLevel level = c.getSource().getLevel();
		if (!PathsServer.active()) return say(c, "link result=off");
		if (!Signs.isSign(level, a) || !Signs.isSign(level, b) || a.equals(b)) return say(c, "link result=not_signs");
		PathData data = PathData.get(level);
		String owner = c.getSource().getEntity() instanceof ServerPlayer p ? p.getStringUUID() : "";
		PathGraph.Node na = Signs.ensure(data, level, a, owner), nb = Signs.ensure(data, level, b, owner);
		data.graph.connect(na.id, nb.id, PathGraph.EdgeKind.CHARTED);
		data.signsChanged();
		return say(c, "link result=ok network=" + data.graph.networkId(na.id));
	}

	private static int chart(CommandContext<CommandSourceStack> c, String what) throws CommandSyntaxException {
		ServerPlayer player = EntityArgument.getPlayer(c, "player");
		String result = switch (what) {
			case "start" -> Charting.start(player);
			case "finish" -> Charting.finish(player);
			default -> Charting.cancel(player) ? "canceled" : "not_charting";
		};
		return say(c, "chart " + name(player) + " " + what + " result=" + result);
	}

	private static int discover(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
		ServerPlayer player = EntityArgument.getPlayer(c, "player");
		BlockPos p = BlockPosArgument.getSpawnablePos(c, "pos");
		ServerLevel level = player.getLevel();
		if (PathsServer.active()) OldLinks.read(level, p);
		PathData data = PathData.get(level);
		if (data.signAt(p) == null) return say(c, "discover " + name(player) + " sign=" + pos(p) + " result=not_linked");
		data.discover(player.getUUID(), p);
		return say(c, "discover " + name(player) + " sign=" + pos(p) + " result=ok");
	}

	private static int travel(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
		ServerPlayer player = EntityArgument.getPlayer(c, "player");
		BlockPos from = BlockPosArgument.getSpawnablePos(c, "from"), to = BlockPosArgument.getSpawnablePos(c, "to");
		TravelCheck.Result r = Travel.travel(player, from, to);
		return say(c, "travel " + name(player) + " result=" + r.key());
	}

	private static int open(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
		ServerPlayer player = EntityArgument.getPlayer(c, "player");
		BlockPos p = BlockPosArgument.getSpawnablePos(c, "pos");
		ServerLevel level = player.getLevel();
		if (PathsServer.active()) OldLinks.read(level, p);
		PathGraph.Node n = PathData.get(level).signAt(p);
		if (n == null) return say(c, "open " + name(player) + " result=not_linked");
		PathsServer.openList(player, level, p);
		return say(c, "open " + name(player) + " result=" + (PathsServer.screens(player) ? "sent" : "no_screen") + " destinations="
				+ Travel.destinations(player, n).size());
	}
}
