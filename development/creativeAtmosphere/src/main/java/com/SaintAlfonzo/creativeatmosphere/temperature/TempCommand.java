// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.temperature;

import java.util.Locale;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * {@code /elementstemp [pos]} (operators): the world temperature at the player's eyes or at a position, each factor's share,
 * the value in every display unit, and the player's body temperature. For testing the rules (rows temperature #1 to #4)
 * before the HUD exists.
 */
public final class TempCommand {

	private TempCommand() {}

	public static void register(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("elementstemp").requires(s -> s.hasPermission(2))
				.executes(ctx -> show(ctx, null))
				.then(Commands.argument("pos", BlockPosArgument.blockPos())
						.executes(ctx -> show(ctx, BlockPosArgument.getLoadedBlockPos(ctx, "pos")))));
	}

	private static int show(CommandContext<CommandSourceStack> ctx, BlockPos at) throws CommandSyntaxException {
		CommandSourceStack src = ctx.getSource();
		ServerLevel level = src.getLevel();
		ServerPlayer player = src.getPlayer();
		BlockPos pos = at != null ? at : player != null ? new BlockPos(player.getEyePosition()) : new BlockPos(src.getPosition());
		TempParams p = WorldTemperature.params();
		WorldTemperature.Reading r = WorldTemperature.explain(level, pos);
		TempCurves.Breakdown b = r.breakdown;
		src.sendSuccess(Component.literal(String.format(Locale.ROOT, "World %s at %d %d %d: %s", line(b.total, p),
				pos.getX(), pos.getY(), pos.getZ(), b.source)), false);
		if (r.climate != null) {
			src.sendSuccess(Component.literal(String.format(Locale.ROOT,
					"  %s (%s, %s) base %.1f, height %+.1f, weather %+.1f, time %+.1f; surface y%s, underground below y%.0f",
					r.climate.name().toLowerCase(Locale.ROOT), r.climateBiome, r.subSeason.toLowerCase(Locale.ROOT),
					b.base, b.height, b.weather, b.time, Double.isNaN(r.surfaceY) ? "?" : String.valueOf((int) r.surfaceY),
					b.line)), false);
		}
		if (player != null && at == null) {
			src.sendSuccess(Component.literal("Body " + line(BodyTemperature.get(player), p) + String.format(Locale.ROOT,
					", drift x%.2f", BodyTemperature.factor(player, pos, p))), false);
		}
		return (int) Math.round(b.total);
	}

	private static String line(double t, TempParams p) {
		StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "%.1f %s", t, TempScale.levelOf(t, p).id()));
		for (TempScale.Unit u : new TempScale.Unit[]{TempScale.Unit.PLUS_MINUS, TempScale.Unit.CELSIUS,
				TempScale.Unit.FAHRENHEIT, TempScale.Unit.KELVIN}) {
			s.append(" | ").append(TempScale.format(t, u, p));
		}
		return s.toString();
	}
}
