// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.hostiledelight;

import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Dioxide drowns (hostile_delight.md, effect row; HTD-11). Hostile Delight's tick procedure sets the air supply to 2
 * every tick, after the vanilla air step, so under water the air never reaches -20 and no drowning damage comes. This
 * caps the air at 2 instead: on land the bar stays nearly empty and nothing hurts; under water the vanilla step keeps
 * lowering it below 0, so drowning damage starts about a second in; Water Breathing stops the vanilla step, so the
 * air stays at 2.
 */
@Pseudo
@Mixin(targets = "net.mcreator.hostiledelight.procedures.DioxideOnEffectActiveTickProcedure", remap = false)
public abstract class DioxideDrownMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
	private static void creativedelight$capAir(Entity entity, CallbackInfo ci) {
		if (entity != null) entity.setAirSupply(Math.min(entity.getAirSupply(), 2));
		ci.cancel();
	}
}
