// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.railwayteam.railways.content.buffer.headstock.CopycatHeadstockBlockEntity;
import net.minecraft.world.item.DyeColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** A Steam 'n' Rails copycat headstock's color, null for none ({@code dyeing.SoapAdapters}). */
@Mixin(value = CopycatHeadstockBlockEntity.class, remap = false)
public interface RailsHeadstockColorAccessor {
	@Accessor(value = "color", remap = false)
	void creativecompat$setColor(DyeColor color);
}
