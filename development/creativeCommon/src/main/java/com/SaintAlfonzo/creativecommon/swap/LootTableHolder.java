// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.swap;

import net.minecraft.resources.ResourceLocation;

/**
 * Added to {@code RandomizableContainerBlockEntity} by {@code mixin/RandomizableContainerLootMixin}: its
 * {@code lootTable}, non-null while the loot is not rolled yet (performance-and-server #19).
 */
public interface LootTableHolder {

	ResourceLocation creativecommon$lootTable();
}
