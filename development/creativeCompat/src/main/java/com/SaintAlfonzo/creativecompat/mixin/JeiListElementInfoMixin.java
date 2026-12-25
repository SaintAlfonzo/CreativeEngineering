// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.compat.jei.JeiSearchCache;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.gui.ingredients.IListElementInfo;
import mezz.jei.gui.ingredients.ListElementInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/** Tooltip search text and colors from the last join ({@link JeiSearchCache}). A cancel at HEAD skips the RETURN hooks. */
@Mixin(value = ListElementInfo.class, remap = false)
public abstract class JeiListElementInfoMixin {
	@Inject(method = "getTooltipStrings", at = @At("HEAD"), cancellable = true)
	private void creativecompat$storedTooltip(IIngredientFilterConfig config, IIngredientManager manager, CallbackInfoReturnable<Set<String>> cir) {
		Set<String> s = JeiSearchCache.tooltip((IListElementInfo<?>) this, config, manager);
		if (s != null) cir.setReturnValue(s);
	}

	@Inject(method = "getTooltipStrings", at = @At("RETURN"))
	private void creativecompat$tooltipMade(IIngredientFilterConfig config, IIngredientManager manager, CallbackInfoReturnable<Set<String>> cir) {
		JeiSearchCache.tooltipMade((IListElementInfo<?>) this, manager, cir.getReturnValue());
	}

	@Inject(method = "getColors", at = @At("HEAD"), cancellable = true)
	private void creativecompat$storedColors(IIngredientManager manager, CallbackInfoReturnable<Iterable<Integer>> cir) {
		Iterable<Integer> c = JeiSearchCache.colors((IListElementInfo<?>) this, manager);
		if (c != null) cir.setReturnValue(c);
	}

	@Inject(method = "getColors", at = @At("RETURN"))
	private void creativecompat$colorsMade(IIngredientManager manager, CallbackInfoReturnable<Iterable<Integer>> cir) {
		JeiSearchCache.colorsMade((IListElementInfo<?>) this, manager, cir.getReturnValue());
	}
}
