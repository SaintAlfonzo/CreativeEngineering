// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.SaintAlfonzo.creativecompat.CompatConfig;
import com.SaintAlfonzo.creativecompat.compat.jei.ModShortcuts;

import mezz.jei.gui.search.ElementPrefixParser;

/** A search for exactly {@code @word} of a {@link ModShortcuts} line finds that line's items. */
@Mixin(value = ElementPrefixParser.class, remap = false)
public abstract class JeiPrefixParserMixin {

	@Inject(method = "parseToken", at = @At("RETURN"), cancellable = true, require = 1, remap = false)
	private void creativeengineering$shortcut(String token, CallbackInfoReturnable<Optional<ElementPrefixParser.TokenInfo>> cir) {
		ElementPrefixParser.TokenInfo info = cir.getReturnValue().orElse(null);
		if (info == null || info.prefixInfo().getPrefix() != '@') return;
		String search = ModShortcuts.of(CompatConfig.JEI.modShortcuts.get()).search(info.token());
		if (!search.equals(info.token())) cir.setReturnValue(Optional.of(new ElementPrefixParser.TokenInfo(search, info.prefixInfo())));
	}
}
