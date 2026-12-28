// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.commands;

import com.SaintAlfonzo.creativecompat.CreativeCompat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * {@code /cc}, short commands for operators (level 2). {@code /cc nv}: endless Night Vision without particles; the same
 * command takes it off again. A Night Vision from a potion is replaced.
 */
@Mod.EventBusSubscriber(modid = CreativeCompat.MOD_ID)
public final class CcCommand {

	private static final int ENDLESS = Integer.MAX_VALUE;
	/** An effect with more ticks left than this came from the command: no potion lasts a year. */
	private static final int YEAR = 365 * 24 * 3600 * 20;

	private CcCommand() {}

	@SubscribeEvent
	public static void onRegister(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cc").requires(s -> s.hasPermission(2))
				.then(Commands.literal("nv").executes(c -> nightVision(c.getSource()))));
	}

	private static int nightVision(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
		ServerPlayer player = source.getPlayerOrException();
		MobEffectInstance now = player.getEffect(MobEffects.NIGHT_VISION);
		boolean on = now == null || now.getDuration() < YEAR;
		if (now != null) player.removeEffect(MobEffects.NIGHT_VISION);
		if (on) player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, ENDLESS, 0, false, false, true));
		source.sendSuccess(Component.translatable(on ? "creativecompat.command.nv.on" : "creativecompat.command.nv.off"), false);
		return on ? 1 : 0;
	}
}
