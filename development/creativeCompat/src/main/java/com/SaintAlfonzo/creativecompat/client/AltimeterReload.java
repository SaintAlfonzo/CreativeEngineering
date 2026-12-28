// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.mixin.AltimeterModelCacheAccessor;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;

/**
 * Drops the Altimeter's cached models after a resource reload (F3+T, another resource pack or language). They keep the
 * place of the dial in the old item atlas, so the icon turned black or showed another item. The mod fills an empty
 * cache itself at the next draw.
 */
public final class AltimeterReload {

	private AltimeterReload() {
	}

	public static void onRegister(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener((ResourceManagerReloadListener) manager -> {
			try {
				AltimeterModelCacheAccessor.creativecompat$models().clear();
			} catch (AssertionError e) {
				// a Supplementaries version outside the range in CompatMixinPlugin: no accessor, nothing to drop
			}
		});
	}
}
