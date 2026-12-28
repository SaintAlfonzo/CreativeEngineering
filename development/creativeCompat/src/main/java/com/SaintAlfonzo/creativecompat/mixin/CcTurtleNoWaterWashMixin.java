// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import dan200.computercraft.shared.turtle.blocks.TileTurtle;
import dan200.computercraft.shared.turtle.core.TurtleBrain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A water bucket no longer washes a turtle: soap does ({@code dyeing.SoapAdapters}). The click goes on to its screen. */
@Mixin(value = TileTurtle.class, remap = false)
public abstract class CcTurtleNoWaterWashMixin {

	/** Only the water bucket branch of onActivate asks for the color; -1 is "not dyed". */
	@Redirect(method = "onActivate", remap = false, require = 2, at = @At(value = "INVOKE", remap = false,
			target = "Ldan200/computercraft/shared/turtle/core/TurtleBrain;getColour()I"))
	private int creativecompat$noWaterWash(TurtleBrain brain) {
		return -1;
	}
}
