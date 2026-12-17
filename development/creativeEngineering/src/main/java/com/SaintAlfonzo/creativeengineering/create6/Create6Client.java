// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeengineering.create6;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client side of the Create 6 parts. */
final class Create6Client {
	private Create6Client() {
	}

	static void register(IEventBus modBus) {
		modBus.addListener(WrenchMenuKey::register);
		MinecraftForge.EVENT_BUS.addListener(WrenchMenuKey::onTick);
	}
}
