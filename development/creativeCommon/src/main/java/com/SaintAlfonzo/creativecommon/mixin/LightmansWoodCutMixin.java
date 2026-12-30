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
 * Lightman's Currency only in the nine vanilla woods (rulings B92 and B160). Version 2.2.1.3g adds 11 Biomes O' Plenty and 4
 * Quark woods to its wood types and builds 20 blocks for each. The woods are static fields of {@code BOPCustomWoodTypes} and
 * {@code QuarkCustomWoodTypes}, so loading such a class is enough to add them; its one use, a {@code SafeRunIfLoaded(modid,
 * ...)} call in the mod's constructor, is skipped here before the class loads (no other call names those mods). Acts only while
 * the blocks are listed in {@link BlockCuts}. Every Compat's Lightman's blocks go with {@code EveryCompatCutMixin}.
 */
@Mixin(value = IntegrationUtil.class, remap = false)
public abstract class LightmansWoodCutMixin {

	@Inject(method = "SafeRunIfLoaded(Ljava/lang/String;Ljava/lang/Runnable;Ljava/lang/String;)V", at = @At("HEAD"),
			cancellable = true, remap = false)
	private static void creativecommon$skipCutWoods(String modid, Runnable runnable, String error, CallbackInfo ci) {
		if (!BlockCuts.isLightmansModCut(modid)) return;
		LogUtils.getLogger().info("[block cuts] Lightman's Currency {} woods left out (no blocks or items registered)", modid);
		ci.cancel();
	}
}
