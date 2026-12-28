// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.ThermometerBlock;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

import org.spongepowered.asm.mixin.Mixin;

/**
 * Cold Sweat's Thermometer goes on a wall (row temperature #150): it has no {@code useOn} of its own, so this adds one,
 * after the clicked block's own use. Applies only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.common.item.ThermometerItem", remap = false)
public abstract class ColdSweatThermometerMixin extends Item {

	private ColdSweatThermometerMixin(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		return ThermometerBlock.place(context);
	}
}
