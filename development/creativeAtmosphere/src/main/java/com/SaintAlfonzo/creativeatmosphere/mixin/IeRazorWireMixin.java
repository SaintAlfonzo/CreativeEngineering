// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.surface.WebPaths;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Immersive Engineering's razor wire divides the motion of whatever touches it by 5, outside of the pass-through tiers:
 * not for a Steady holder or a mob the web tier never slows ({@link WebPaths#passesRazorWire}). It still hurts them.
 */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.blocks.metal.RazorWireBlockEntity", remap = false)
public abstract class IeRazorWireMixin {

	@Redirect(method = "onEntityCollision", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/entity/Entity;m_20334_(DDD)V", remap = false), remap = false) // setDeltaMovement
	private void creativeatmosphere$noSlow(Entity entity, double x, double y, double z) {
		if (!WebPaths.passesRazorWire(entity)) entity.setDeltaMovement(x, y, z);
	}
}
