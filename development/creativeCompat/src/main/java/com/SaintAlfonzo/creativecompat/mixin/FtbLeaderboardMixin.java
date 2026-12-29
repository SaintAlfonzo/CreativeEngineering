// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;

import dev.ftb.mods.ftbessentials.command.MiscCommands;
import dev.ftb.mods.ftbessentials.config.FTBEConfig;
import net.minecraft.commands.CommandSourceStack;

/** FTB Essentials registers /leaderboard whatever its config says; {@code misc.leaderboard.enabled} now counts, as for its other commands. */
@Mixin(value = MiscCommands.class, remap = false)
public abstract class FtbLeaderboardMixin {

	@Redirect(method = "register", at = @At(value = "INVOKE", ordinal = 3,
			target = "Lcom/mojang/brigadier/CommandDispatcher;register(Lcom/mojang/brigadier/builder/LiteralArgumentBuilder;)Lcom/mojang/brigadier/tree/LiteralCommandNode;"),
			require = 1, remap = false)
	private static LiteralCommandNode<CommandSourceStack> creativecompat$leaderboard(CommandDispatcher<CommandSourceStack> dispatcher,
			LiteralArgumentBuilder<CommandSourceStack> command) {
		// the ordinal alone would hit another command after an update of the mod
		// asked at each use: the commands register before the world's config is read
		if ("leaderboard".equals(command.getLiteral())) command.requires(command.getRequirement().and(FTBEConfig.LEADERBOARD));
		return dispatcher.register(command);
	}
}
