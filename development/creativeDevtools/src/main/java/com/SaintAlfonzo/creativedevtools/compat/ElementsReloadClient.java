// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedevtools.compat;

import net.minecraft.commands.Commands;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;

/** {@code /cdevreloadclient elements}: the client half of {@link ElementsReloadCommand}, in its own class so a dedicated
 * server never links the client event. Registered by CreativeDevtools on a client with Creative Atmosphere only. */
public final class ElementsReloadClient {

	private ElementsReloadClient() {
	}

	public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("cdevreloadclient")
				.then(Commands.literal("elements").executes(c -> ElementsReloadCommand.run(c.getSource()))));
	}
}
