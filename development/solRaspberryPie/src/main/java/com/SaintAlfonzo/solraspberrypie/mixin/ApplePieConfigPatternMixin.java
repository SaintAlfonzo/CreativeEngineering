// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.solraspberrypie.mixin;

import com.SaintAlfonzo.solraspberrypie.logic.PatternMemo;
import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

/**
 * Apple Pie's {@code matchesAnyPattern} answered from logic.PatternMemo (one result per item id and pattern list,
 * cleared on config reload); plan_load_tick_perf.md Phase 2, row P4. Upstream code runs on a miss.
 */
@Mixin(value = SOLSweetPotatoConfig.class, remap = false)
public abstract class ApplePieConfigPatternMixin {

	@Inject(method = "matchesAnyPattern", at = @At("HEAD"), cancellable = true, remap = false)
	private static void solrp$memoHit(String id, Collection<? extends String> patterns, CallbackInfoReturnable<Boolean> cir) {
		Boolean known = PatternMemo.get(id, patterns);
		if (known != null) cir.setReturnValue(known);
	}

	@Inject(method = "matchesAnyPattern", at = @At("RETURN"), remap = false)
	private static void solrp$memoStore(String id, Collection<? extends String> patterns, CallbackInfoReturnable<Boolean> cir) {
		PatternMemo.put(id, patterns, cir.getReturnValueZ());
	}

	@Inject(method = "onConfigReload", at = @At("HEAD"), remap = false)
	private static void solrp$memoClear(ModConfigEvent.Reloading event, CallbackInfo ci) {
		PatternMemo.clear();
	}
}
