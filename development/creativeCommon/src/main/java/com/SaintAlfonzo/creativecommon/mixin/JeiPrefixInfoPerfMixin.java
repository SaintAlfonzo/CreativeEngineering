// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.perf.PerfLoad;
import mezz.jei.core.search.PrefixInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

/**
 * T5 perf hook (perf.md 3.9): JEI 11's ingredient filter parts. While "Building ingredient filter" runs, each
 * PrefixInfo.getStrings(element) call (names, mod names, tooltips, tags, colors, ids) is counted per prefix and timed
 * (one call in 4 per prefix on a slow clock). Other threads and other times pass with one thread compare.
 */
@Mixin(value = PrefixInfo.class, remap = false)
public abstract class JeiPrefixInfoPerfMixin {
	@Shadow(remap = false)
	@Final
	private char prefix;

	@Inject(method = "getStrings", remap = false, require = 0, at = @At("HEAD"))
	private void creativecommon$perfPartStart(Object element, CallbackInfoReturnable<Collection<String>> cir) {
		PerfLoad.partStart(prefix);
	}

	@Inject(method = "getStrings", remap = false, require = 0, at = @At("RETURN"))
	private void creativecommon$perfPartEnd(Object element, CallbackInfoReturnable<Collection<String>> cir) {
		Collection<String> c = cir.getReturnValue();
		PerfLoad.partEnd(prefix, c == null ? 0 : c.size());
	}
}
