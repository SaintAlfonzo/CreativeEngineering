// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import net.cozy.cozysimprovedcats.classes.custom.WitchlingHandler;
import net.cozy.cozysimprovedcats.entity.custom.ImprovedCatEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Witchling cats put no items into the owner's inventory; their gifts are morning gifts (cats.CatGifts, G8). */
@Mixin(value = WitchlingHandler.class, remap = false)
public abstract class CozyWitchlingGiftMixin {

	@Inject(method = "tryActivateAbility", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativecompat$noInventoryGift(ImprovedCatEntity cat, CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}
}
