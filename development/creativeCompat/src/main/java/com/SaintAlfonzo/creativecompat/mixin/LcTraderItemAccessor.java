// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import io.github.lightman314.lightmanscurrency.api.traders.TraderData;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The item a trader shows on the terminal: the block it was placed as ({@code dyeing.SwapExtras}). */
@Mixin(value = TraderData.class, remap = false)
public interface LcTraderItemAccessor {
	@Accessor(value = "traderBlock", remap = false)
	void creativecompat$setTraderItem(Item item);
}
