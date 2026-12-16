// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.client.ScreenDrops;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cold Sweat's water drops on the screen follow the pack's wetness (row temperature #127): how many come is read from it
 * instead of Cold Sweat's own value, and drops and trails are drawn as faint as the player is little wet. Client only,
 * applies only with Cold Sweat.
 */
@Mixin(targets = "com.momosoftworks.coldsweat.client.event.WetnessRenderer", remap = false)
public abstract class ColdSweatDropletsMixin {

	@Redirect(method = "onRenderOverlay", at = @At(value = "INVOKE", target = "Ljava/util/Optional;orElse(Ljava/lang/Object;)Ljava/lang/Object;"),
			remap = false)
	private static Object creativeatmosphere$packWetness(Optional<?> own, Object none) {
		double wet = ScreenDrops.wetness();
		return Double.isNaN(wet) ? ((Optional<Object>) own).orElse(none) : (Object) wet;
	}

	@ModifyArg(method = "onRenderOverlay", at = @At(value = "INVOKE",
			target = "Lcom/momosoftworks/coldsweat/client/event/WetnessRenderer;renderQuadDirect(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/BufferBuilder;IIIIFFFFFII)V"),
			index = 10, remap = false)
	private static float creativeatmosphere$opacity(float alpha) {
		return alpha * ScreenDrops.opacity();
	}
}
