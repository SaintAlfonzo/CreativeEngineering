// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.compat.jei.JeiSearchCache;
import com.SaintAlfonzo.creativecompat.compat.jei.ModShortcuts;
import mezz.jei.api.runtime.IIngredientManager;
import mezz.jei.common.config.IIngredientFilterConfig;
import mezz.jei.gui.ingredients.IListElementInfo;
import mezz.jei.gui.ingredients.ListElementInfo;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tooltip search text and colors from the last join ({@link JeiSearchCache}). A cancel at HEAD skips the RETURN hooks.
 * Also the short words of the mod search ({@link ModShortcuts}).
 */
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

	/** The words of {@link ModShortcuts} an ingredient's mod answers to; only the {@code @} search reads these names. */
	@Inject(method = "getModNames", at = @At("RETURN"), cancellable = true, require = 1)
	private void creativeengineering$shortcutNames(CallbackInfoReturnable<List<String>> cir) {
		ResourceLocation id = ((IListElementInfo<?>) this).getResourceLocation();
		ModShortcuts shortcuts = ModShortcuts.of(CompatConfig.JEI.modShortcuts.get());
		List<String> names = new ArrayList<>(shortcuts.names(id.getNamespace(), id.getPath()));
		if (names.isEmpty()) return;
		names.addAll(0, cir.getReturnValue());
		cir.setReturnValue(names);
	}
}
