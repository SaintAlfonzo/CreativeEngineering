// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativecommon.mixin;

import com.SaintAlfonzo.creativecommon.compat.BlockCuts;
import com.mojang.logging.LogUtils;
import io.github.lightman314.lightmanscurrency.integration.IntegrationUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lightman's Currency 2.2.1.3g adds 11 Biomes O' Plenty woods to its wood types and builds 20 blocks for each. The woods are
 * static fields of {@code BOPCustomWoodTypes}, so loading that class is enough to add them; its one use, the
 * {@code SafeRunIfLoaded("biomesoplenty", ...)} call in the mod's constructor, is skipped here before the class loads
 * (no other call names that mod). Acts only while the blocks are listed in {@link BlockCuts} (TODO
 * {@code performance-and-server #53}).
 */
@Mixin(value = IntegrationUtil.class, remap = false)
public abstract class LightmansBopCutMixin {

	@Inject(method = "SafeRunIfLoaded(Ljava/lang/String;Ljava/lang/Runnable;Ljava/lang/String;)V", at = @At("HEAD"),
			cancellable = true, remap = false)
	private static void creativecommon$skipBopWoods(String modid, Runnable runnable, String error, CallbackInfo ci) {
		if (!"biomesoplenty".equals(modid) || !BlockCuts.isLightmansBopCut()) return;
		LogUtils.getLogger().info("[block cuts] Lightman's Currency Biomes O' Plenty woods left out (no blocks or items registered)");
		ci.cancel();
	}
}
