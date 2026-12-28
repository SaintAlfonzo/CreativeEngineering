// SPDX-License-Identifier: GPL-3.0-only
package com.SaintAlfonzo.creativeatmosphere.mixin;

import com.SaintAlfonzo.creativeatmosphere.temperature.client.BurningHearts;
import com.SaintAlfonzo.creativecompat.compat.HookFaults;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.gui.Gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Burning hearts (row temperature #130, CA-16): HEAD of {@code Gui#renderHeart} ({@code m_168700_}), where a frozen heart is
 * drawn as {@link BurningHearts} while those are on. Client only.
 */
@Mixin(value = Gui.class, remap = false)
public abstract class BurningHeartsMixin {

	@Inject(method = "m_168700_", at = @At("HEAD"), cancellable = true, remap = false)
	private void creativeatmosphere$burning(PoseStack pose, @Coerce Enum<?> type, int x, int y, int v, boolean blink, boolean half,
			CallbackInfo ci) {
		try {
			if (type.name().equals("FROZEN") && BurningHearts.draw(pose, x, y, v, half)) ci.cancel();
		} catch (Throwable t) {
			HookFaults.once("BurningHeartsMixin", t);
		}
	}
}
