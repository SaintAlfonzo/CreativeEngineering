// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.swap.LootTableHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * {@code RandomizableContainerBlockEntity.lootTable} (f_59605_): non-null while the container's loot is not rolled
 * yet. The swap scan ({@code swap/ItemMerges}) skips such containers, since {@code getItem} would roll the loot
 * without an opener (performance-and-server #19).
 */
@Mixin(value = RandomizableContainerBlockEntity.class, remap = false)
public abstract class RandomizableContainerLootMixin implements LootTableHolder {

	@Shadow(remap = false) protected ResourceLocation f_59605_;

	@Override
	public ResourceLocation creativecommon$lootTable() {
		return f_59605_;
	}
}
