// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.railwayteam.railways.content.buffer.DyeableBlockEntity;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A Steam 'n' Rails buffer's color, null for none ({@code dyeing.SoapAdapters}). */
@Mixin(value = DyeableBlockEntity.class, remap = false)
public interface RailsBufferColorAccessor {
	@Accessor(value = "color", remap = false)
	void creativecompat$setColor(DyeColor color);
}
