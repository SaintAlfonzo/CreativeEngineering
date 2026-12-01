// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import com.SaintAlfonzo.creativeflesh.fth.FthModels;
import net.mcreator.fleshthathates.entity.SCP6101Entity;
import net.mcreator.fleshthathates.procedures.SCP6101OnInitialEntitySpawnProcedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The Flesh Humanoid's four models at 25 % each (FthModels); upstream's chained coin flips are skipped. */
@Mixin(value = SCP6101OnInitialEntitySpawnProcedure.class, remap = false)
public abstract class FthHumanoidSpawnMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, require = 1)
	private static void creativeflesh$uniform(Entity entity, CallbackInfo ci) {
		if (entity instanceof SCP6101Entity humanoid) FthModels.pickHumanoid(humanoid);
		ci.cancel();
	}
}
