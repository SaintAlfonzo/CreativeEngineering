// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeelements.mixin;

import com.SaintAlfonzo.creativeelements.compat.SrmHeldLayers;
import com.SaintAlfonzo.creativeelements.compat.SrmLookFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/**
 * The "snowy look off" flag on Snow! Real Magic's render options ({@code SnowBlockEntity.Options}), ruling R19
 * (snow_real_magic.md 4c). The options object is the one SRM hands to its render hook in the block's model data, so the
 * client reads the flag where it draws. Also the held snow layer count of the snow-holding blocks (CS-39,
 * {@code mod-integration #163}). Gated on {@code snowrealmagic}.
 */
@Pseudo
@Mixin(targets = "snownee.snow.block.entity.SnowBlockEntity$Options", remap = false)
public abstract class SrmLookOptionsMixin implements SrmLookFlag, SrmHeldLayers {

	@Unique
	private boolean creativecompat$lookOff;

	@Override
	public boolean creativecompat$lookOff() {
		return creativecompat$lookOff;
	}

	@Override
	public void creativecompat$setLookOff(boolean off) {
		creativecompat$lookOff = off;
	}

	@Unique
	private int creativeelements$heldLayers;

	@Override
	public int creativeelements$heldLayers() {
		return creativeelements$heldLayers;
	}

	@Override
	public void creativeelements$setHeldLayers(int layers) {
		creativeelements$heldLayers = layers;
	}
}
