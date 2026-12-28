// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.simibubi.create.content.kinetics.belt.BeltBlock;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** A water bucket or bottle no longer takes the dye off a belt for free: soap does ({@code dyeing.SoapAdapters}). */
@Mixin(value = BeltBlock.class, remap = false)
public abstract class CreateBeltNoWaterWashMixin {

	/** {@code m_6227_} is use, {@code m_6212_} Fluid.isSame: the only fluid asked about there is water. */
	@Redirect(method = "m_6227_", remap = false, require = 1, at = @At(value = "INVOKE", remap = false,
			target = "Lnet/minecraft/world/level/material/Fluid;m_6212_(Lnet/minecraft/world/level/material/Fluid;)Z"))
	private boolean creativecompat$noWaterWash(Fluid held, Fluid water) {
		return false;
	}
}
