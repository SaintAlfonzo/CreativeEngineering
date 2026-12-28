// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.gravity.EndGravity;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Falls in the End count by its gravity (ruling CA-31, {@link EndGravity#fallen}): the step down that
 * {@code checkFallDamage} ({@code m_7840_}) adds to the fall distance. Here and not at the landing, because horses and
 * modded mobs compute their fall damage without Forge's fall event. The boat has its own copy of the method (its riders
 * take the boat's fall). SRG name, {@code remap = false}.
 */
@Mixin(value = {Entity.class, Boat.class}, remap = false)
public abstract class EndFallMixin {

	@ModifyVariable(method = "m_7840_", at = @At("HEAD"), ordinal = 0, argsOnly = true, remap = false)
	private double creativeatmosphere$endFall(double dy) {
		try {
			return EndGravity.fallen((Entity) (Object) this, dy);
		} catch (Throwable t) {
			HookFaults.once("EndFallMixin", t);
			return dy;
		}
	}
}
