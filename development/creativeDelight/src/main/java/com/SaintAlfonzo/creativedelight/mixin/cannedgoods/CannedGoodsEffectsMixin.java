// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativedelight.mixin.cannedgoods;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Canned Goods' cans get their effects from the pack's can table like every other can (cans/canning #20): food effects in
 * the food properties, the rest in {@link com.SaintAlfonzo.creativedelight.food.CanActs}. Their own code ran on top of it
 * and showed nowhere; the chorus fruit can only played the teleport sound and dropped random blocks.
 */
@Mixin(targets = {
		"net.mcreator.cannedgoods.procedures.CannedChorusFruitsPlayerFinishesUsingItemProcedure",
		"net.mcreator.cannedgoods.procedures.CannedEnchantedApplesOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedGlowBerriesPlayerFinishesUsingItemProcedure",
		"net.mcreator.cannedgoods.procedures.CannedGoldenApplesOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedHoneyBottlesOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedPosionousPotatosOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedPufferfishsOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedRottenFleshOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedSpiderEyesOnPlayerStoppedUsingProcedure",
		"net.mcreator.cannedgoods.procedures.CannedSuspiciousStewOnPlayerStoppedUsingProcedure"
}, remap = false)
public abstract class CannedGoodsEffectsMixin {

	@Inject(method = "execute", at = @At("HEAD"), cancellable = true, remap = false)
	private static void creativedelight$fromTheCanTable(CallbackInfo ci) {
		ci.cancel();
	}
}
