// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.compat;

import com.SaintAlfonzo.creativeatmosphere.AtmosphereConfigReload;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;

/**
 * {@code /cdevreload elements} (server, permission 3) and {@code /cdevreloadclient elements} ({@link ElementsReloadClient}): Creative
 * Elements' {@link AtmosphereConfigReload#reload()}, the same reload as {@link CompatReloadCommand} for
 * {@code creativeatmosphere-common.toml}, which holds the surface, pass-through, melting and item physics sections since
 * the split from Creative Compat (creative-split #1). {@code /cdevreload compat} reloads this file too, so older test
 * batches that tune [surface] through it keep working. Loaded only when Creative Atmosphere is (CreativeDevtools checks
 * ModList first): this class links Elements' classes.
 */
public final class ElementsReloadCommand {

	private ElementsReloadCommand() {
	}

	public static void onRegisterCommands(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cdevreload").requires(s -> s.hasPermission(3))
				.then(Commands.literal("elements").executes(c -> run(c.getSource()))));
	}

	static int run(CommandSourceStack src) {
		src.sendSuccess(Component.literal("[cdevreload] elements: " + reload()), true);
		return 1;
	}

	/** One-line result of reloading creativeatmosphere-common.toml. */
	static String reload() {
		try {
			return AtmosphereConfigReload.reload();
		} catch (VirtualMachineError e) {
			throw e;
		} catch (Throwable t) {
			return "reload failed: " + t;
		}
	}
}
