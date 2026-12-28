// SPDX-License-Identifier: GPL-3.0-only
package net.minecraftforge.fml;

import java.util.function.Supplier;

/** Test stand-in: the real class looks for Forge's own part of itself in the mod loader's layers. */
public class Bindings {

	private static final IBindingsProvider PROVIDER = new net.minecraftforge.internal.ForgeBindings();

	public static Supplier<net.minecraftforge.eventbus.api.IEventBus> getForgeBus() {
		return PROVIDER.getForgeBusSupplier();
	}

	public static Supplier<I18NParser> getMessageParser() {
		return PROVIDER.getMessageParser();
	}

	public static Supplier<net.minecraftforge.fml.config.IConfigEvent.ConfigConfig> getConfigConfiguration() {
		return PROVIDER.getConfigConfiguration();
	}
}
