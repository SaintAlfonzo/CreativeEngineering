// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.perf;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfig;
import com.SaintAlfonzo.creativeatmosphere.CalendarConfig;
import com.SaintAlfonzo.creativeatmosphere.itemphysic.LootPiles;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * {@code /cdevbench lootpiles}: shows the {@code [perf.loot_piles]} switches of creativeatmosphere-common.toml;
 * {@code /cdevbench lootpiles <collidableOnly|restingChecks|restingFluids|cachedRules|all> <true|false>} sets one or all of them, saves
 * the file and applies it at once. The perf suite plan {@code tools/perf/suite/plans/lootpiles.py} measures the same pile
 * with them on and off. Registered only with Creative Atmosphere loaded. Permission level 3.
 */
public final class LootPilesCommand {

	private LootPilesCommand() {}

	private static Map<String, ForgeConfigSpec.BooleanValue> switches() {
		CalendarConfig.Perf cfg = CalendarConfig.PERF;
		Map<String, ForgeConfigSpec.BooleanValue> out = new LinkedHashMap<>();
		out.put("collidableOnly", cfg.collidableOnly);
		out.put("restingChecks", cfg.restingChecks);
		out.put("restingFluids", cfg.restingFluids);
		out.put("cachedRules", cfg.cachedRules);
		return out;
	}

	public static void onRegisterCommands(RegisterCommandsEvent event) {
		LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("lootpiles").executes(ctx -> show(ctx.getSource()));
		for (String key : switches().keySet()) root.then(setter(key));
		root.then(setter("all"));
		event.getDispatcher().register(Commands.literal("cdevbench").requires(src -> src.hasPermission(3)).then(root));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> setter(String key) {
		return Commands.literal(key).then(Commands.argument("value", BoolArgumentType.bool())
				.executes(ctx -> set(ctx.getSource(), key, BoolArgumentType.getBool(ctx, "value"))));
	}

	private static int set(CommandSourceStack src, String key, boolean value) {
		switches().forEach((k, v) -> {
			if (key.equals("all") || key.equals(k)) v.set(value);
		});
		AtmosphereConfig.SPEC.save();
		LootPiles.refresh();
		return show(src);
	}

	private static int show(CommandSourceStack src) {
		StringBuilder line = new StringBuilder("[cdevbench] lootpiles");
		switches().forEach((k, v) -> line.append(' ').append(k).append('=').append(v.get()));
		line.append(" checkTicks=").append(CalendarConfig.PERF.checkTicks.get());
		src.sendSuccess(Component.literal(line.toString()), true);
		return 1;
	}
}
