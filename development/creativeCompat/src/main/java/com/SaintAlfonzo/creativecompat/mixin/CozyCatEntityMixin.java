// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.cats.CatCare;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A stored favorite that was merged away is read as the vanilla fish ({@link CatCare#favorite}). */
@Mixin(value = ImprovedCatEntity.class, remap = false)
public abstract class CozyCatEntityMixin {

	@Inject(method = "getFavoriteFood", at = @At("RETURN"), cancellable = true, remap = false)
	private void creativecompat$mergedFish(CallbackInfoReturnable<String> cir) {
		cir.setReturnValue(CatCare.favorite(cir.getReturnValue()));
	}
}
