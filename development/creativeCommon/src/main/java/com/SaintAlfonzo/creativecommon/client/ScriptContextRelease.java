// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.client;

import com.SaintAlfonzo.creativecommon.mixin.KubeJSCurrentContextAccessor;
import dev.latvian.mods.kubejs.KubeJS;
import dev.latvian.mods.rhino.Context;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Lets the first server script load of a single-player world go after a /reload. The world opens on the render thread, so
 * KubeJS leaves that load in the render thread's slot; every later one runs on the server thread and never replaces it, and
 * about 430 MB stayed for the session. On join the slot gets the client scripts, whose thread this is. KubeJS reads it only
 * to pick the console a message goes to.
 */
public final class ScriptContextRelease {
	private ScriptContextRelease() {}

	/** Only with KubeJS loaded. */
	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> {
			Context client = KubeJS.getClientScriptManager().context;
			if (client != null) KubeJSCurrentContextAccessor.creativecommon$currentContext().set(client);
		});
	}
}
