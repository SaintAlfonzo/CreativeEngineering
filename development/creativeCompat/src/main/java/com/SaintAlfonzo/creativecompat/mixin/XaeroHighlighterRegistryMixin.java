// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecompat.mixin;

import com.SaintAlfonzo.creativecompat.claims.FtbClaims;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.highlight.HighlighterRegistry;

/** Xaero's World Map closes its list of highlighters for every world joined: FTB Chunks' claims get in before. */
@Mixin(value = HighlighterRegistry.class, remap = false)
public abstract class XaeroHighlighterRegistryMixin {

	@Inject(method = "end", at = @At("HEAD"), remap = false)
	private void creativecompat$ftbClaims(CallbackInfo ci) {
		((HighlighterRegistry) (Object) this).register(new FtbClaims.Highlighter());
	}
}
