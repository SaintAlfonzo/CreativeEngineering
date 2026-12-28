// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.client;

import com.SaintAlfonzo.creativecompat.mixin.KonkreteLastScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Konkrete keeps the screen opened last even after it is closed. When that is a JEI recipe page, it holds JEI's old recipe
 * list, and with it every script object of the load before a /reload. New recipes make Konkrete forget a closed screen.
 */
public final class KonkreteLastScreen {
	private KonkreteLastScreen() {}

	/** Only with Konkrete loaded. */
	public static void register() {
		MinecraftForge.EVENT_BUS.addListener((RecipesUpdatedEvent e) -> {
			if (KonkreteLastScreenAccessor.creativecompat$getLastScreen() != Minecraft.getInstance().screen) {
				KonkreteLastScreenAccessor.creativecompat$setLastScreen(null);
			}
		});
	}
}
