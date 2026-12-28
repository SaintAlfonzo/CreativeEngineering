// SPDX-License-Identifier: GPL-3.0-only
package net.minecraftforge.network;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.resources.ResourceLocation;

/**
 * Stub for tools/test_compat_rules.sh. Forge's tool tiers register a network channel when they load, and its events
 * only work after the game's class loader has changed them. This channel registers nothing.
 */
public class NetworkInstance {

	private final ResourceLocation name;

	NetworkInstance(ResourceLocation name, Supplier<String> version, Predicate<String> client, Predicate<String> server) {
		this.name = name;
	}

	public ResourceLocation getChannelName() {
		return name;
	}

	public <T extends NetworkEvent> void addListener(Consumer<T> listener) {}

	public void addGatherListener(Consumer<NetworkEvent.GatherLoginPayloadsEvent> listener) {}

	public void registerObject(Object object) {}
}
