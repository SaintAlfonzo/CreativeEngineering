// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.plots;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * {@code /cdevplots temperature [x y z]} (temperature #162): builds the plots of the temperature test world at a place
 * (default: under the caller's feet) in any world, from the command list tools/test_world/gen_temperature_plots.py
 * writes. Prints {@code [cdevplots] temperature commands=N failed=M} and the first failures.
 */
public final class PlotCommand {

	private PlotCommand() {
	}

	public static void onRegisterCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cdevplots").requires(s -> s.hasPermission(2))
				.then(Commands.literal("temperature")
						.executes(c -> run(c, new BlockPos(c.getSource().getPosition()).below()))
						.then(Commands.argument("pos", BlockPosArgument.blockPos())
								.executes(c -> run(c, BlockPosArgument.getSpawnablePos(c, "pos"))))));
	}

	private static int run(CommandContext<CommandSourceStack> ctx, BlockPos origin) {
		CommandSourceStack src = ctx.getSource();
		ServerLevel level = src.getLevel();
		CommandSourceStack at = src.withPosition(Vec3.atLowerCornerOf(origin)).withPermission(4).withSuppressedOutput();
		int done = 0, failed = 0;
		try (InputStream in = PlotCommand.class.getResourceAsStream("/data/creativedevtools/plots/temperature.mcfunction")) {
			if (in == null) throw new IOException("no plots in the jar");
			BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			for (String line; (line = r.readLine()) != null; ) {
				if (line.startsWith("#box ")) load(level, origin, line.substring(5).trim().split(" "));
				if (line.isBlank() || line.startsWith("#")) continue;
				done++;
				try {
					src.getServer().getCommands().getDispatcher().execute(line, at);
				} catch (CommandSyntaxException e) {
					// "nothing changed" answers of fill and setblock are failures to brigadier too, so only name them
					if (++failed <= 5) src.sendFailure(Component.literal("[cdevplots] " + e.getMessage() + ": " + line));
				}
			}
		} catch (IOException | RuntimeException e) {
			src.sendFailure(Component.literal("[cdevplots] " + e));
			return 0;
		}
		src.sendSuccess(Component.literal("[cdevplots] temperature commands=" + done + " failed=" + failed), true);
		return done - failed;
	}

	/** The chunks of the plots, so that no command meets an unloaded place. */
	private static void load(ServerLevel level, BlockPos origin, String[] box) {
		int x0 = origin.getX() + Integer.parseInt(box[0]) >> 4, z0 = origin.getZ() + Integer.parseInt(box[1]) >> 4;
		int x1 = origin.getX() + Integer.parseInt(box[2]) >> 4, z1 = origin.getZ() + Integer.parseInt(box[3]) >> 4;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) level.getChunk(x, z);
	}
}
