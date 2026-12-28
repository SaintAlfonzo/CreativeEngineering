// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.incubator;

import com.SaintAlfonzo.creativeflesh.CreativeFlesh;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;
import java.util.function.BiConsumer;

/**
 * {@code /cflesh incubators} (op 2): one line per incubator of the source's level, for scratch tests and the D11 tuning;
 * {@code /cflesh incubator lf|spent <value>} sets the tank or the LF spent of the main claiming the source's chunk;
 * {@code /cflesh awareness}: what each main noticed.
 *
 * <pre>cflesh incubator id=1a2b3c4d size=small role=main lf=12.0 capacity=700 spent=0 subs=5 counted=5 spawned=0 cap=14 claim=9 pos=1,64,2 main=- spot=none</pre>
 */
@Mod.EventBusSubscriber(modid = CreativeFlesh.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IncubatorCommand {

	private IncubatorCommand() {}

	@SubscribeEvent
	public static void register(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cflesh").requires(s -> s.hasPermission(2))
				.then(Commands.literal("incubators").executes(IncubatorCommand::list))
				.then(Commands.literal("awareness").executes(IncubatorCommand::awareness))
				.then(Commands.literal("incubator")
						.then(Commands.literal("lf").then(Commands.argument("value", DoubleArgumentType.doubleArg(0))
								.executes(c -> set(c, (m, v) -> m.lf = v))))
						.then(Commands.literal("spent").then(Commands.argument("value", DoubleArgumentType.doubleArg(0))
								.executes(c -> set(c, (m, v) -> m.spent = v))))));
	}

	private static int list(CommandContext<CommandSourceStack> c) {
		ServerLevel level = c.getSource().getLevel();
		IncubatorData data = IncubatorData.get(level);
		int n = 0;
		for (IncubatorData.Incubator inc : data.all()) {
			c.getSource().sendSuccess(Component.literal(line(data, inc) + (inc.isMain() ? " spot=" + Awareness.spotText(level, inc) : "")), false);
			n++;
		}
		c.getSource().sendSuccess(Component.literal("cflesh incubators=" + n + " dim=" + level.dimension().location()), false);
		return n;
	}

	/** One line per main: what it noticed ({@link Awareness}). */
	private static int awareness(CommandContext<CommandSourceStack> c) {
		ServerLevel level = c.getSource().getLevel();
		int n = 0;
		for (IncubatorData.Incubator inc : IncubatorData.get(level).all()) {
			if (!inc.isMain()) continue;
			boolean fresh = Awareness.spot(level, inc) != null;
			c.getSource().sendSuccess(Component.literal(String.format(Locale.ROOT,
					"cflesh awareness main=%s size=%s pos=%d,%d,%d spot=%s age=%s messages=%d", inc.id.toString().substring(0, 8),
					inc.big ? "big" : "small", inc.pos.getX(), inc.pos.getY(), inc.pos.getZ(), Awareness.spotText(level, inc),
					fresh ? level.getGameTime() - inc.spotTime : "-", inc.messages)), false);
			n++;
		}
		c.getSource().sendSuccess(Component.literal("cflesh awareness mains=" + n + " dim=" + level.dimension().location()), false);
		return n;
	}

	private static int set(CommandContext<CommandSourceStack> c, BiConsumer<IncubatorData.Incubator, Double> setter) {
		ServerLevel level = c.getSource().getLevel();
		IncubatorData data = IncubatorData.get(level);
		IncubatorData.Incubator main = data.claimerAt(new BlockPos(c.getSource().getPosition()));
		if (main == null) {
			c.getSource().sendFailure(Component.literal("cflesh no claim here"));
			return 0;
		}
		setter.accept(main, DoubleArgumentType.getDouble(c, "value"));
		main.lf = Math.min(main.lf, data.capacity(main));
		data.setDirty();
		c.getSource().sendSuccess(Component.literal(line(data, main)), false);
		return 1;
	}

	static String line(IncubatorData data, IncubatorData.Incubator inc) {
		IncubatorData.Incubator main = data.mainOf(inc);
		boolean isMain = inc.isMain();
		return String.format(Locale.ROOT,
				"cflesh incubator id=%s size=%s role=%s lf=%.1f capacity=%.0f spent=%.0f subs=%d counted=%d spawned=%d cap=%d"
						+ " claim=%d pos=%d,%d,%d main=%s",
				inc.id.toString().substring(0, 8), inc.big ? "big" : "small", isMain ? "main" : "sub",
				isMain ? inc.lf : 0.0, main == null ? 0.0 : data.capacity(main), isMain ? inc.spent : 0.0, inc.subs.size(),
				isMain ? data.countedSubs(inc).size() : 0, inc.spawned.size(), main == null ? 0 : data.spawnCap(main),
				inc.claim.size(), inc.pos.getX(), inc.pos.getY(), inc.pos.getZ(),
				isMain ? "-" : inc.main.toString().substring(0, 8));
	}
}
