// SPDX-License-Identifier: GPL-3.0-only
package com.sammy.minersdelight.setup;

import com.sammy.minersdelight.repack.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.block.Block;

/**
 * Upstream's class name and field for Create: Central Kitchen's ponder scenes and arm targets (the port's own blocks
 * are in {@link com.sammy.minersdelight.registry.MDBlocks}). Without it Central Kitchen's client setup stops with a
 * NoClassDefFoundError before it registers any of its ponder scenes; Forge swallows the error, so no log line shows it.
 */
public final class MDBlocks {
	public static final BlockEntry<Block> COPPER_POT = new BlockEntry<>(com.sammy.minersdelight.registry.MDBlocks.COPPER_POT);

	private MDBlocks() {}
}
