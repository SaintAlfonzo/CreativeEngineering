// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin.client;

import com.SaintAlfonzo.solraspberrypie.client.AlcoholShanks;
import com.SaintAlfonzo.solraspberrypie.client.FoodRow;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * AppleSkin draws a food without saturation as one icon with "x0". Here such a food has no saturation icons at all, and
 * {@code FoodTooltips} drops the whole row of one without hunger (most drinks). AppleSkin 2.4.2 only (RpMixinPlugin).
 */
@Mixin(targets = "squeek.appleskin.client.TooltipOverlayHandler$FoodTooltip", remap = false)
public abstract class AppleSkinTooltipMixin implements FoodRow {
	@Shadow
	private int biggestHunger;
	@Shadow
	private float biggestSaturationIncrement;
	@Shadow
	private int saturationBars;
	@Shadow
	private String saturationBarsText;
	@Shadow
	private ItemStack itemStack;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void solrp$noZeroSaturation(CallbackInfo ci) {
		if (!solrp$noSaturation()) return;
		saturationBars = 0;
		saturationBarsText = null;
	}

	@Override
	public boolean solrp$noHunger() {
		return biggestHunger == 0;
	}

	@Override
	public boolean solrp$noSaturation() {
		return biggestSaturationIncrement == 0;
	}

	@Override
	public boolean solrp$alcohol() {
		return AlcoholShanks.isAlcohol(itemStack);
	}
}
