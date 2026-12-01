// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.procedures.BigSCP6106OnInitialEntitySpawnProcedure;
import net.mcreator.fleshthathates.procedures.MobAngerProcedure;
import net.mcreator.fleshthathates.procedures.SmallSCP6106RightClickedOnEntityProcedure;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * No griefing (FTH plan 3.3): Flesh That Hates removes blocks with {@code /fill ... air}. The Herpad, Scuttler and
 * Stretcher cleared glass, leaves, logs, planks, doors, fences and the rest of the wooden set around them when they
 * picked a target; a Big Incubator cleared a 3 x 7 x 3 column on spawn (and when a debug stick grew a small one). Every
 * {@code /fill} these procedures send is dropped; their particle commands still run.
 */
@Mixin(value = {MobAngerProcedure.class, BigSCP6106OnInitialEntitySpawnProcedure.class,
		SmallSCP6106RightClickedOnEntityProcedure.class}, remap = false)
public abstract class FthNoFillMixin {

	// "execute*": MobAngerProcedure has two overloads, the public wrapper first (no /fill) and the private event one (26
	// /fill calls). A name-only selector takes only the first method of that name (Mixin 0.8.5), which crashed the
	// load ("0/1 succeeded"); the wildcard scans both. require = 1 counts per target class.
	@Redirect(method = "execute*", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/commands/Commands;m_230957_(Lnet/minecraft/commands/CommandSourceStack;Ljava/lang/String;)I"))
	private static int creativeflesh$noFill(Commands commands, CommandSourceStack source, String command) {
		String trimmed = command.startsWith("/") ? command.substring(1) : command;
		if (trimmed.startsWith("fill ")) return 0;
		return commands.performPrefixedCommand(source, command);
	}
}
