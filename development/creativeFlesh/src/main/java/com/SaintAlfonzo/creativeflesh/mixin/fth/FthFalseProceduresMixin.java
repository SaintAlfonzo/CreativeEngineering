// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeflesh.mixin.fth;

import net.mcreator.fleshthathates.procedures.FleshInfectionOverlay1DisplayOverlayIngameProcedure;
import net.mcreator.fleshthathates.procedures.FleshInfectionOverlay2DisplayOverlayIngameProcedure;
import net.mcreator.fleshthathates.procedures.FleshInfectionOverlay3DisplayOverlayIngameProcedure;
import net.mcreator.fleshthathates.procedures.InfectedPillagerNaturalEntitySpawningConditionProcedure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Checks that always answer no: the three Flesh Infection screen overlays (they read the left-out effect every frame)
 * and the Flesh Pillager's natural spawn rule (no natural spawn, FTH plan 3.1; its 9999-block incubator scans, report
 * B2). The biome modifier is hidden as well (FthPackResources).
 */
@Mixin(value = {
		FleshInfectionOverlay1DisplayOverlayIngameProcedure.class, FleshInfectionOverlay2DisplayOverlayIngameProcedure.class,
		FleshInfectionOverlay3DisplayOverlayIngameProcedure.class, InfectedPillagerNaturalEntitySpawningConditionProcedure.class
}, remap = false)
public abstract class FthFalseProceduresMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true)
	private static void creativeflesh$no(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}
}
