// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.SaintAlfonzo.creativeatmosphere.temperature.client.SoulFireOverlay;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Soul fire overlay (CS-70, row temperature #73): TAIL of {@code ScreenEffectRenderer#renderScreenEffect}
 * ({@code m_110718_}) draws {@link SoulFireOverlay} while the player stands in soul fire. Client only.
 */
@Mixin(value = ScreenEffectRenderer.class, remap = false)
public abstract class SoulFireOverlayMixin {

	@Inject(method = "m_110718_", at = @At("TAIL"), remap = false)
	private static void creativeatmosphere$soulFire(Minecraft mc, PoseStack pose, CallbackInfo ci) {
		try {
			SoulFireOverlay.render(mc, pose);
		} catch (Throwable t) {
			HookFaults.once("SoulFireOverlayMixin", t);
		}
	}
}
