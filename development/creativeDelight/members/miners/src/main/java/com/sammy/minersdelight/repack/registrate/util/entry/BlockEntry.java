// SPDX-License-Identifier: GPL-3.0-only
package com.sammy.minersdelight.repack.registrate.util.entry;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.RegistryObject;

/**
 * The two calls Create: Central Kitchen makes on a block of upstream Miner's Delight (upstream registers with a
 * repacked Registrate; this port does not). Only {@link com.sammy.minersdelight.setup.MDBlocks} uses it. The type
 * parameter has no bound: Central Kitchen links to {@code get()} returning {@code Object}.
 */
public final class BlockEntry<T> {
	private final RegistryObject<? extends T> entry;

	public BlockEntry(RegistryObject<? extends T> entry) {
		this.entry = entry;
	}

	public T get() {
		return entry.get();
	}

	public ResourceLocation getId() {
		return entry.getId();
	}
}
